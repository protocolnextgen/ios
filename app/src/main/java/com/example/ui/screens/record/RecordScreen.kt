package com.example.ui.screens.record

import android.Manifest
import android.annotation.SuppressLint
import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.local.queue.SubmissionQueueManager
import com.example.data.model.AssignmentDetailResponse
import com.example.data.repository.SkillFlexRepository
import com.example.data.repository.UploadStage
import com.example.i18n.AppLanguage
import com.example.i18n.SkillFlexStrings
import com.example.ui.components.EmeraldPrimaryButton
import com.example.ui.components.ErrorBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.SubmissionStatusPill
import com.example.ui.components.VideoPlayerBox
import com.example.ui.components.formatDuration
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldTintSurface
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestInk
import com.example.ui.theme.InfoTeal
import com.example.ui.theme.InfoTealSoft
import com.example.ui.theme.RecordRed
import com.example.ui.theme.RecordRedSoft
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.WarnAmber
import com.example.ui.theme.WarnAmberSoft
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecordScreen(
    assignmentId: String,
    repository: SkillFlexRepository,
    queueManager: SubmissionQueueManager,
    language: AppLanguage,
    onBack: () -> Unit,
    onOpenLesson: (lessonId: String) -> Unit,
    onSubmissionConfirmed: () -> Unit,
    onGoHome: () -> Unit,
    onGoFeedback: () -> Unit,
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val viewModel: RecordViewModel = viewModel(
        key = "record_$assignmentId",
        factory = RecordViewModel.Factory(assignmentId, repository, application, queueManager),
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    fun hasCameraAndMic(): Boolean {
        val cam = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        val mic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        return cam && mic
    }

    LaunchedEffect(Unit) {
        if (state.phase == RecorderPhase.IDLE && hasCameraAndMic()) {
            viewModel.onPermissionsGranted()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        val cameraOk = results[Manifest.permission.CAMERA] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        val micOk = results[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (cameraOk && micOk) {
            viewModel.onPermissionsGranted()
        } else {
            viewModel.onPermissionsDenied()
        }
    }

    var activeRecording by remember { mutableStateOf<Recording?>(null) }

    BackHandler(enabled = state.isUploading || state.phase == RecorderPhase.RECORDING) {
        if (state.phase == RecorderPhase.RECORDING) {
            runCatching { activeRecording?.stop() }
        }
        // While uploading, prevent accidental exit so upload finishes or errors cleanly
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { activeRecording?.stop() }
            activeRecording = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        if (!state.isUploading) {
                            runCatching { activeRecording?.stop() }
                            onBack()
                        }
                    },
                    enabled = !state.isUploading,
                    modifier = Modifier.testTag("record_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = ForestInk,
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = SkillFlexStrings.t("record.title", language),
                    style = MaterialTheme.typography.titleLarge,
                    color = ForestInk,
                )
            }

            if (state.isLoadingAssignment && state.assignment == null) {
                GlassCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = EmeraldPrimary,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = SkillFlexStrings.t("record.loading_assignment", language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted,
                        )
                    }
                }
                return@Column
            }

            if (state.assignmentError != null && state.assignment == null) {
                ErrorBanner(
                    message = state.assignmentError!!,
                    onRetry = viewModel::loadAssignment,
                    retryLabel = SkillFlexStrings.t("common.retry", language),
                )
                return@Column
            }

            val assignment = state.assignment ?: return@Column

            AssignmentBriefHeaderCard(
                assignment = assignment,
                language = language,
                onOpenLesson = { onOpenLesson(assignment.lesson.id) },
            )

            if (state.cameraError != null) {
                ErrorBanner(message = state.cameraError!!)
            }

            if (state.queuedCountForAssignment > 0 && state.phase != RecorderPhase.QUEUED_OFFLINE) {
                Surface(
                    color = InfoTealSoft,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("record_queued_banner"),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudQueue,
                            contentDescription = null,
                            tint = InfoTeal,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = SkillFlexStrings.t("record.queued_banner", language),
                            style = MaterialTheme.typography.bodySmall,
                            color = InfoTeal,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            when (state.phase) {
                RecorderPhase.IDLE -> {
                    GlassCard {
                        Text(
                            text = SkillFlexStrings.t("record.before_start", language),
                            style = MaterialTheme.typography.titleMedium,
                            color = ForestInk,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = SkillFlexStrings.format(
                                "record.instructions",
                                language,
                                "duration" to formatDuration(assignment.maxDurationSeconds),
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted,
                        )
                        Spacer(Modifier.height(16.dp))
                        EmeraldPrimaryButton(
                            text = SkillFlexStrings.t("record.turn_on_camera", language),
                            icon = Icons.Filled.Videocam,
                            onClick = {
                                if (hasCameraAndMic()) {
                                    viewModel.onPermissionsGranted()
                                } else {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.CAMERA,
                                            Manifest.permission.RECORD_AUDIO,
                                        ),
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("turn_on_camera_button"),
                        )
                    }
                }

                RecorderPhase.PERMISSION_DENIED -> {
                    GlassCard(
                        containerColor = RecordRedSoft,
                        borderColor = RecordRed.copy(alpha = 0.3f),
                    ) {
                        Text(
                            text = SkillFlexStrings.t("record.permission_denied", language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = RecordRed,
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            EmeraldPrimaryButton(
                                text = SkillFlexStrings.t("record.try_again", language),
                                onClick = {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.CAMERA,
                                            Manifest.permission.RECORD_AUDIO,
                                        ),
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("grant_permissions_retry_button"),
                            )
                            OutlinedButton(
                                onClick = {
                                    val intent = Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.fromParts("package", context.packageName, null),
                                    )
                                    context.startActivity(intent)
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .heightIn(min = 50.dp)
                                    .testTag("open_app_settings_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(SkillFlexStrings.t("record.open_settings", language))
                            }
                        }
                    }
                }

                RecorderPhase.CAMERA_READY, RecorderPhase.RECORDING -> {
                    CameraRecorderCard(
                        isRecording = state.phase == RecorderPhase.RECORDING,
                        useFrontCamera = state.useFrontCamera,
                        elapsedSeconds = state.elapsedSeconds,
                        maxDurationSeconds = assignment.maxDurationSeconds.coerceAtLeast(10),
                        language = language,
                        activeRecording = activeRecording,
                        onActiveRecordingChanged = { activeRecording = it },
                        onToggleCamera = viewModel::toggleCameraFacing,
                        onRecordingStarted = { autoStopCallback ->
                            viewModel.onRecordingStarted(autoStopCallback)
                        },
                        onRecordingFinished = viewModel::onRecordingFinished,
                        onCameraError = viewModel::onCameraError,
                    )
                }

                RecorderPhase.PREVIEW -> {
                    PreviewAndSubmitCard(
                        state = state,
                        language = language,
                        onNoteChanged = viewModel::onNoteChanged,
                        onRetake = viewModel::retake,
                        onSubmit = {
                            viewModel.submitRecording(onConfirmedSuccess = onSubmissionConfirmed)
                        },
                        onSaveOffline = viewModel::saveForOfflineRetry,
                    )
                }

                RecorderPhase.SUBMITTED -> {
                    GlassCard(
                        containerColor = EmeraldTintSurface,
                        borderColor = EmeraldPrimary.copy(alpha = 0.35f),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .background(EmeraldPrimary, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = SkillFlexStrings.t("record.success_title", language),
                                style = MaterialTheme.typography.headlineSmall,
                                color = ForestDeep,
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = SkillFlexStrings.t("record.success_body", language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = ForestInk,
                            )
                            state.confirmedSubmission?.let { sub ->
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    color = Color.White.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(999.dp),
                                ) {
                                    Text(
                                        text = "ID: ${sub.id.take(8)} · ${sub.status}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ForestDeep,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(18.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                EmeraldPrimaryButton(
                                    text = SkillFlexStrings.t("record.back_home", language),
                                    onClick = onGoHome,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("submitted_back_home_button"),
                                )
                                OutlinedButton(
                                    onClick = onGoFeedback,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 50.dp)
                                        .testTag("submitted_go_feedback_button"),
                                ) {
                                    Text(
                                        text = SkillFlexStrings.t("record.view_feedback", language),
                                        color = ForestDeep,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                }

                RecorderPhase.QUEUED_OFFLINE -> {
                    GlassCard(
                        containerColor = InfoTealSoft,
                        borderColor = InfoTeal.copy(alpha = 0.35f),
                        modifier = Modifier.testTag("record_queued_offline_card"),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .background(InfoTeal, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudQueue,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = SkillFlexStrings.t("record.offline_saved_title", language),
                                style = MaterialTheme.typography.headlineSmall,
                                color = ForestDeep,
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = SkillFlexStrings.t("record.offline_saved_body", language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = ForestInk,
                            )
                            Spacer(Modifier.height(18.dp))
                            EmeraldPrimaryButton(
                                text = SkillFlexStrings.t("record.back_home", language),
                                onClick = onGoHome,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("queued_back_home_button"),
                            )
                        }
                    }
                }
            }

            // Rubric criteria & human-only guarantee
            if (assignment.rubric.isNotEmpty()) {
                GlassCard(contentPadding = PaddingValues(16.dp)) {
                    Text(
                        text = SkillFlexStrings.t("record.rubric_title", language),
                        style = MaterialTheme.typography.titleSmall,
                        color = ForestInk,
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        assignment.rubric.forEach { criterion ->
                            Surface(
                                color = EmeraldTintSurface,
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = "${SkillFlexStrings.skillLabel(criterion.label, language)} (/${criterion.max})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForestDeep,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            tint = ForestDeep,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = SkillFlexStrings.t("record.rubric_note", language),
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AssignmentBriefHeaderCard(
    assignment: AssignmentDetailResponse,
    language: AppLanguage,
    onOpenLesson: () -> Unit,
) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = SkillFlexStrings.translateServerText(assignment.lesson.title, language),
                style = MaterialTheme.typography.labelMedium,
                color = ForestDeep,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            SubmissionStatusPill(
                status = assignment.mySubmission?.status ?: "not_started",
                hasFeedback = assignment.mySubmission?.hasFeedback == true,
                language = language,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = SkillFlexStrings.translateServerText(assignment.title, language),
            style = MaterialTheme.typography.headlineSmall,
            color = ForestInk,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = assignment.brief,
            style = MaterialTheme.typography.bodyMedium,
            color = SlateMuted,
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = SlateMuted,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = SkillFlexStrings.format(
                        "home.max_duration",
                        language,
                        "duration" to formatDuration(assignment.maxDurationSeconds),
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = SlateMuted,
                )
            }
            OutlinedButton(
                onClick = onOpenLesson,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f)),
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayCircleOutline,
                    contentDescription = null,
                    tint = ForestDeep,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = SkillFlexStrings.t("record.watch_lesson", language),
                    color = ForestDeep,
                )
            }
        }
        if (assignment.mySubmission?.hasFeedback == true) {
            Spacer(Modifier.height(10.dp))
            Surface(
                color = WarnAmberSoft,
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(
                    text = SkillFlexStrings.t("record.already_reviewed", language),
                    style = MaterialTheme.typography.bodySmall,
                    color = WarnAmber,
                    modifier = Modifier.padding(10.dp),
                )
            }
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
private fun CameraRecorderCard(
    isRecording: Boolean,
    useFrontCamera: Boolean,
    elapsedSeconds: Int,
    maxDurationSeconds: Int,
    language: AppLanguage,
    activeRecording: Recording?,
    onActiveRecordingChanged: (Recording?) -> Unit,
    onToggleCamera: () -> Unit,
    onRecordingStarted: (onAutoStopReached: () -> Unit) -> Unit,
    onRecordingFinished: (File?, String?) -> Unit,
    onCameraError: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }

    LaunchedEffect(useFrontCamera) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener(
            {
                try {
                    val cameraProvider = providerFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    val qualitySelector = QualitySelector.fromOrderedList(
                        listOf(Quality.HD, Quality.SD),
                        FallbackStrategy.lowerQualityOrHigherThan(Quality.SD),
                    )
                    val recorder = Recorder.Builder()
                        .setQualitySelector(qualitySelector)
                        .build()
                    val capture = VideoCapture.withOutput(recorder)

                    val preferredSelector = if (useFrontCamera) {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    } else {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    }
                    val selector = when {
                        cameraProvider.hasCamera(preferredSelector) -> preferredSelector
                        cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                        cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                        else -> {
                            onCameraError(SkillFlexStrings.t("record.no_camera", language))
                            return@addListener
                        }
                    }

                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        selector,
                        preview,
                        capture,
                    )
                    videoCapture = capture
                } catch (t: Throwable) {
                    onCameraError(t.localizedMessage ?: SkillFlexStrings.t("record.camera_start_failed", language))
                }
            },
            ContextCompat.getMainExecutor(context),
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                ProcessCameraProvider.getInstance(context).get().unbindAll()
            }
        }
    }

    GlassCard(contentPadding = PaddingValues(14.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF101820)),
        ) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize(),
            )

            // Top overlay: recording timer badge + flip camera button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = if (isRecording) RecordRed else Color.Black.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FiberManualRecord,
                            contentDescription = null,
                            tint = if (isRecording) Color.White else EmeraldPrimary,
                            modifier = Modifier.size(12.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isRecording) {
                                "${SkillFlexStrings.t("record.recording", language)} · ${formatDuration(elapsedSeconds)} / ${formatDuration(maxDurationSeconds)}"
                            } else {
                                SkillFlexStrings.format(
                                    "home.max_duration",
                                    language,
                                    "duration" to formatDuration(maxDurationSeconds),
                                )
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                        )
                    }
                }

                if (!isRecording) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.55f),
                        shape = CircleShape,
                    ) {
                        IconButton(
                            onClick = onToggleCamera,
                            modifier = Modifier.testTag("flip_camera_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Cameraswitch,
                                contentDescription = stringResource(R.string.cd_flip_camera),
                                tint = Color.White,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (isRecording) {
            Button(
                onClick = {
                    runCatching { activeRecording?.stop() }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RecordRed,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("stop_recording_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Stop,
                    contentDescription = stringResource(R.string.cd_stop_recording),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = SkillFlexStrings.t("record.stop", language),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        } else {
            EmeraldPrimaryButton(
                text = SkillFlexStrings.t("record.start", language),
                icon = Icons.Filled.FiberManualRecord,
                enabled = videoCapture != null,
                onClick = {
                    val capture = videoCapture ?: return@EmeraldPrimaryButton
                    val outputFile = File(context.cacheDir, "skillflex_take_${System.currentTimeMillis()}.mp4")
                    val outputOptions = FileOutputOptions.Builder(outputFile).build()
                    val hasAudio = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO,
                    ) == PackageManager.PERMISSION_GRANTED

                    var pending = capture.output.prepareRecording(context, outputOptions)
                    if (hasAudio) {
                        pending = pending.withAudioEnabled()
                    }
                    val recording = pending.start(ContextCompat.getMainExecutor(context)) { event ->
                        when (event) {
                            is VideoRecordEvent.Start -> {
                                onRecordingStarted {
                                    runCatching { activeRecording?.stop() }
                                }
                            }

                            is VideoRecordEvent.Finalize -> {
                                onActiveRecordingChanged(null)
                                if (event.hasError()) {
                                    onRecordingFinished(
                                        null,
                                        SkillFlexStrings.t("record.interrupted", language),
                                    )
                                } else {
                                    onRecordingFinished(outputFile, null)
                                }
                            }
                        }
                    }
                    onActiveRecordingChanged(recording)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("start_recording_button"),
            )
        }
    }
}

@Composable
private fun PreviewAndSubmitCard(
    state: RecordUiState,
    language: AppLanguage,
    onNoteChanged: (String) -> Unit,
    onRetake: () -> Unit,
    onSubmit: () -> Unit,
    onSaveOffline: () -> Unit,
) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = SkillFlexStrings.t("record.preview_title", language),
                style = MaterialTheme.typography.titleMedium,
                color = ForestInk,
            )
            Surface(
                color = EmeraldTintSurface,
                shape = RoundedCornerShape(999.dp),
            ) {
                Text(
                    text = formatDuration(state.recordedDurationSeconds),
                    style = MaterialTheme.typography.labelMedium,
                    color = ForestDeep,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        VideoPlayerBox(
            mediaUri = state.recordedFile?.let { Uri.fromFile(it) },
            aspectRatio = 3f / 4f,
            missingTitle = SkillFlexStrings.t("record.preview_unavailable", language),
            missingBody = SkillFlexStrings.t("record.preview_unavailable_body", language),
        )

        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = state.note,
            onValueChange = onNoteChanged,
            enabled = !state.isUploading,
            label = { Text(SkillFlexStrings.t("record.note_label", language)) },
            placeholder = { Text(SkillFlexStrings.t("record.note_hint", language)) },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("submission_note_input"),
        )

        if (state.isUploading) {
            Spacer(Modifier.height(14.dp))
            Surface(
                color = InfoTealSoft,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val stageText = when (state.uploadStage) {
                        UploadStage.RESERVING -> SkillFlexStrings.t("record.uploading_step_ticket", language)
                        UploadStage.UPLOADING_BYTES -> SkillFlexStrings.format(
                            "record.uploading_step_put",
                            language,
                            "pct" to state.uploadProgressPct.toString(),
                        )
                        UploadStage.COMPLETING_MEDIA -> SkillFlexStrings.t("record.uploading_step_complete", language)
                        UploadStage.CREATING_SUBMISSION -> SkillFlexStrings.t("record.uploading_step_submit", language)
                        null -> SkillFlexStrings.t("record.uploading", language)
                    }
                    Text(
                        text = stageText,
                        style = MaterialTheme.typography.labelLarge,
                        color = InfoTeal,
                    )
                    if (state.uploadStage == UploadStage.UPLOADING_BYTES) {
                        LinearProgressIndicator(
                            progress = { (state.uploadProgressPct / 100f).coerceIn(0f, 1f) },
                            color = EmeraldPrimary,
                            trackColor = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp)),
                        )
                    } else {
                        LinearProgressIndicator(
                            color = EmeraldPrimary,
                            trackColor = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp)),
                        )
                    }
                    Text(
                        text = SkillFlexStrings.t("record.keep_open", language),
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted,
                    )
                }
            }
        }

        if (state.uploadError != null) {
            Spacer(Modifier.height(12.dp))
            ErrorBanner(message = state.uploadError)
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onRetake,
                enabled = !state.isUploading,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .heightIn(min = 50.dp)
                    .testTag("retake_recording_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    tint = ForestDeep,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = SkillFlexStrings.t("record.retake", language),
                    color = ForestDeep,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            EmeraldPrimaryButton(
                text = if (state.uploadError != null) {
                    SkillFlexStrings.t("record.retry_upload", language)
                } else {
                    SkillFlexStrings.t("record.submit", language)
                },
                icon = Icons.AutoMirrored.Filled.Send,
                busy = state.isUploading,
                onClick = onSubmit,
                modifier = Modifier
                    .weight(1f)
                    .testTag("submit_recording_button"),
            )
        }
        if (state.uploadError != null && !state.isUploading) {
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onSaveOffline,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, InfoTeal.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("save_offline_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.CloudQueue,
                    contentDescription = null,
                    tint = InfoTeal,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = SkillFlexStrings.t("record.save_offline_btn", language),
                    color = InfoTeal,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
