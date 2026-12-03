package com.example.ui.screens.record

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.queue.NetworkMonitor
import com.example.data.local.queue.SubmissionQueueManager
import com.example.data.model.AssignmentDetailResponse
import com.example.data.model.CreateSubmissionResponse
import com.example.data.remote.ApiException
import com.example.data.repository.SkillFlexRepository
import com.example.data.repository.UploadStage
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException

enum class RecorderPhase {
    IDLE,
    PERMISSION_DENIED,
    CAMERA_READY,
    RECORDING,
    PREVIEW,
    SUBMITTED,
    QUEUED_OFFLINE,
}

data class RecordUiState(
    val isLoadingAssignment: Boolean = true,
    val assignment: AssignmentDetailResponse? = null,
    val assignmentError: String? = null,
    val phase: RecorderPhase = RecorderPhase.IDLE,
    val useFrontCamera: Boolean = true,
    val elapsedSeconds: Int = 0,
    val recordedFile: File? = null,
    val recordedDurationSeconds: Int = 0,
    val cameraError: String? = null,
    val note: String = "",
    val isUploading: Boolean = false,
    val uploadStage: UploadStage? = null,
    val uploadProgressPct: Int = 0,
    val uploadError: String? = null,
    val readyMediaIdForCurrentFile: String? = null,
    val confirmedSubmission: CreateSubmissionResponse? = null,
    val queuedCountForAssignment: Int = 0,
)

class RecordViewModel(
    private val assignmentId: String,
    private val repository: SkillFlexRepository,
    private val application: Application,
    private val queueManager: SubmissionQueueManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecordUiState())
    val uiState: StateFlow<RecordUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        loadAssignment()
        viewModelScope.launch {
            queueManager.observeForAssignment(assignmentId).collect { queued ->
                _uiState.update { it.copy(queuedCountForAssignment = queued.size) }
            }
        }
    }

    fun loadAssignment() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAssignment = true, assignmentError = null) }
            repository.fetchAssignmentDetail(assignmentId).fold(
                onSuccess = { detail ->
                    _uiState.update {
                        it.copy(
                            isLoadingAssignment = false,
                            assignment = detail,
                            assignmentError = null,
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingAssignment = false,
                            assignmentError = err.message ?: "Could not load assignment.",
                        )
                    }
                },
            )
        }
    }

    fun onPermissionsGranted() {
        _uiState.update {
            it.copy(
                phase = RecorderPhase.CAMERA_READY,
                cameraError = null,
            )
        }
    }

    fun onPermissionsDenied() {
        _uiState.update {
            it.copy(
                phase = RecorderPhase.PERMISSION_DENIED,
                cameraError = null,
            )
        }
    }

    fun toggleCameraFacing() {
        _uiState.update { it.copy(useFrontCamera = !it.useFrontCamera) }
    }

    fun onCameraError(message: String) {
        stopTimer()
        _uiState.update {
            it.copy(
                cameraError = message,
                phase = if (it.recordedFile != null) RecorderPhase.PREVIEW else RecorderPhase.CAMERA_READY,
            )
        }
    }

    fun onRecordingStarted(onAutoStopReached: () -> Unit) {
        val maxSeconds = (_uiState.value.assignment?.maxDurationSeconds ?: 120).coerceAtLeast(10)
        _uiState.update {
            it.copy(
                phase = RecorderPhase.RECORDING,
                elapsedSeconds = 0,
                cameraError = null,
                uploadError = null,
            )
        }
        stopTimer()
        timerJob = viewModelScope.launch {
            var secs = 0
            while (secs < maxSeconds) {
                delay(1000L)
                secs += 1
                _uiState.update { it.copy(elapsedSeconds = secs) }
                if (secs >= maxSeconds) {
                    onAutoStopReached()
                    break
                }
            }
        }
    }

    fun onRecordingFinished(file: File?, errorMessage: String?) {
        stopTimer()
        if (errorMessage != null || file == null || !file.exists() || file.length() <= 0L) {
            runCatching { file?.delete() }
            _uiState.update {
                it.copy(
                    phase = RecorderPhase.CAMERA_READY,
                    cameraError = errorMessage ?: "Recording was interrupted. Please try again.",
                )
            }
            return
        }
        val finalDuration = _uiState.value.elapsedSeconds.coerceAtLeast(1)
        _uiState.update {
            it.copy(
                phase = RecorderPhase.PREVIEW,
                recordedFile = file,
                recordedDurationSeconds = finalDuration,
                cameraError = null,
                uploadError = null,
                readyMediaIdForCurrentFile = null,
            )
        }
    }

    fun onNoteChanged(newNote: String) {
        _uiState.update { it.copy(note = newNote.take(500)) }
    }

    fun retake() {
        stopTimer()
        val oldFile = _uiState.value.recordedFile
        if (oldFile != null && !queueManager.isQueuedStorageFile(oldFile)) {
            runCatching { oldFile.delete() }
        }
        _uiState.update {
            it.copy(
                phase = RecorderPhase.CAMERA_READY,
                elapsedSeconds = 0,
                recordedFile = null,
                recordedDurationSeconds = 0,
                cameraError = null,
                uploadError = null,
                uploadStage = null,
                uploadProgressPct = 0,
                readyMediaIdForCurrentFile = null,
            )
        }
    }

    fun submitRecording(onConfirmedSuccess: () -> Unit) {
        val state = _uiState.value
        val file = state.recordedFile ?: return
        if (state.isUploading) return

        viewModelScope.launch {
            if (!NetworkMonitor.isOnline(application)) {
                enqueueCurrentRecording(
                    file = file,
                    state = state,
                    lastError = null,
                )
                return@launch
            }

            _uiState.update {
                it.copy(
                    isUploading = true,
                    uploadError = null,
                    uploadStage = UploadStage.RESERVING,
                    uploadProgressPct = 0,
                )
            }
            val result = repository.uploadAndSubmitRecording(
                assignmentId = assignmentId,
                videoFile = file,
                durationSeconds = state.recordedDurationSeconds.coerceAtLeast(1),
                note = state.note,
                alreadyReadyMediaId = state.readyMediaIdForCurrentFile,
                onStageChanged = { stage ->
                    _uiState.update { it.copy(uploadStage = stage) }
                },
                onUploadProgress = { pct ->
                    _uiState.update { it.copy(uploadProgressPct = pct) }
                },
                onMediaReady = { readyId ->
                    _uiState.update { it.copy(readyMediaIdForCurrentFile = readyId) }
                },
            )
            result.fold(
                onSuccess = { submission ->
                    // Delete local temp file only after server confirms submission
                    runCatching { file.delete() }
                    _uiState.update {
                        it.copy(
                            isUploading = false,
                            phase = RecorderPhase.SUBMITTED,
                            recordedFile = null,
                            confirmedSubmission = submission,
                            uploadError = null,
                        )
                    }
                    onConfirmedSuccess()
                },
                onFailure = { err ->
                    val latestState = _uiState.value
                    val isTransientNetworkFailure = !NetworkMonitor.isOnline(application) ||
                        err is IOException ||
                        (err as? ApiException)?.let { it.statusCode == 0 || it.statusCode >= 500 } == true

                    if (isTransientNetworkFailure) {
                        enqueueCurrentRecording(
                            file = file,
                            state = latestState,
                            lastError = err.message,
                        )
                    } else {
                        // Preserve recordedFile so the student can retry or queue offline
                        _uiState.update {
                            it.copy(
                                isUploading = false,
                                uploadError = err.message
                                    ?: "Upload failed. Your recording is preserved — tap Retry upload.",
                            )
                        }
                    }
                },
            )
        }
    }

    fun saveForOfflineRetry() {
        val state = _uiState.value
        val file = state.recordedFile ?: return
        if (state.isUploading) return
        viewModelScope.launch {
            enqueueCurrentRecording(
                file = file,
                state = state,
                lastError = state.uploadError,
            )
        }
    }

    private suspend fun enqueueCurrentRecording(
        file: File,
        state: RecordUiState,
        lastError: String?,
    ) {
        val title = state.assignment?.title?.takeIf { it.isNotBlank() } ?: assignmentId
        runCatching {
            queueManager.enqueueRecording(
                assignmentId = assignmentId,
                assignmentTitle = title,
                sourceVideoFile = file,
                durationSeconds = state.recordedDurationSeconds.coerceAtLeast(1),
                note = state.note,
                readyMediaId = state.readyMediaIdForCurrentFile,
                lastError = lastError,
            )
        }.onSuccess {
            _uiState.update {
                it.copy(
                    isUploading = false,
                    phase = RecorderPhase.QUEUED_OFFLINE,
                    recordedFile = null,
                    uploadError = null,
                    uploadStage = null,
                    uploadProgressPct = 0,
                )
            }
        }.onFailure { err ->
            _uiState.update {
                it.copy(
                    isUploading = false,
                    uploadError = err.message ?: "Could not save recording locally.",
                )
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    override fun onCleared() {
        stopTimer()
        val leftover = _uiState.value.recordedFile
        if (leftover != null && !queueManager.isQueuedStorageFile(leftover)) {
            runCatching { leftover.delete() }
        }
        super.onCleared()
    }

    class Factory(
        private val assignmentId: String,
        private val repository: SkillFlexRepository,
        private val application: Application,
        private val queueManager: SubmissionQueueManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RecordViewModel(assignmentId, repository, application, queueManager) as T
        }
    }
}
