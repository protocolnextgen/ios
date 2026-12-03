package com.example.data.local.queue

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.local.SessionStore
import com.example.data.remote.ApiClientProvider
import com.example.data.remote.ApiException
import com.example.data.repository.SkillFlexRepository
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.io.File

class SubmissionUploadWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val db = SkillFlexDatabase.getInstance(applicationContext)
        val dao = db.pendingSubmissionDao()
        val sessionStore = SessionStore(applicationContext)
        val clientProvider = ApiClientProvider()
        val repository = SkillFlexRepository(sessionStore, clientProvider)

        val stored = repository.initializeFromStore()
        if (stored.token.isNullOrBlank()) {
            // User is currently signed out; keep local recordings intact until next sign-in.
            return Result.success()
        }

        dao.resetInProgressToQueued(System.currentTimeMillis())
        val pending = dao.getPendingForUpload()
        if (pending.isEmpty()) {
            return Result.success()
        }

        var shouldRetry = false

        for (item in pending) {
            if (!NetworkMonitor.isOnline(applicationContext)) {
                shouldRetry = true
                break
            }

            val videoFile = File(item.videoFilePath)
            if (!videoFile.exists() || videoFile.length() <= 0L) {
                dao.deleteById(item.id)
                continue
            }

            val now = System.currentTimeMillis()
            dao.updateState(
                id = item.id,
                status = PendingSubmissionStatus.UPLOADING,
                attemptCount = item.attemptCount,
                lastError = null,
                updatedAtMs = now,
            )

            val uploadResult = coroutineScope {
                val workerScope = this
                repository.uploadAndSubmitRecording(
                    assignmentId = item.assignmentId,
                    videoFile = videoFile,
                    durationSeconds = item.durationSeconds,
                    note = item.note,
                    alreadyReadyMediaId = item.readyMediaId,
                    onStageChanged = {},
                    onUploadProgress = {},
                    onMediaReady = { readyId ->
                        workerScope.launch {
                            dao.updateMediaReady(
                                id = item.id,
                                readyMediaId = readyId,
                                updatedAtMs = System.currentTimeMillis(),
                            )
                        }
                    },
                )
            }

            uploadResult.fold(
                onSuccess = {
                    runCatching { videoFile.delete() }
                    dao.deleteById(item.id)
                    SubmissionSyncEvents.emitCompleted(item.assignmentId)
                },
                onFailure = { err ->
                    val apiErr = err as? ApiException
                    val status = apiErr?.statusCode ?: -1
                    val errCode = apiErr?.code
                    val nextAttempt = item.attemptCount + 1
                    val isStoragePresignedRetryable = errCode == "STORAGE_UPLOAD_FAILED" && status in listOf(400, 403, 408, 429)
                    val isStaleReadyMedia = item.readyMediaId != null && status in listOf(404, 410)
                    val isAuthError = status == 401 && errCode != "STORAGE_UPLOAD_FAILED"
                    val isPermanentClientError = !isStoragePresignedRetryable &&
                        !isStaleReadyMedia &&
                        status in listOf(400, 403, 404, 413, 422)

                    if (isStaleReadyMedia) {
                        dao.updateMediaReady(
                            id = item.id,
                            readyMediaId = null,
                            updatedAtMs = System.currentTimeMillis(),
                        )
                    }

                    when {
                        isAuthError -> {
                            dao.updateState(
                                id = item.id,
                                status = PendingSubmissionStatus.FAILED,
                                attemptCount = nextAttempt,
                                lastError = apiErr?.message ?: "Session expired. Please sign in to retry.",
                                updatedAtMs = System.currentTimeMillis(),
                            )
                        }

                        isPermanentClientError || nextAttempt >= MAX_AUTO_ATTEMPTS -> {
                            dao.updateState(
                                id = item.id,
                                status = PendingSubmissionStatus.FAILED,
                                attemptCount = nextAttempt,
                                lastError = apiErr?.message ?: "Upload could not complete.",
                                updatedAtMs = System.currentTimeMillis(),
                            )
                        }

                        else -> {
                            dao.updateState(
                                id = item.id,
                                status = PendingSubmissionStatus.QUEUED,
                                attemptCount = nextAttempt,
                                lastError = apiErr?.message,
                                updatedAtMs = System.currentTimeMillis(),
                            )
                            shouldRetry = true
                        }
                    }
                },
            )
        }

        return if (shouldRetry) Result.retry() else Result.success()
    }

    companion object {
        private const val MAX_AUTO_ATTEMPTS = 8
    }
}
