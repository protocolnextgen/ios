package com.example.ui.screens.record

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.view.ViewGroup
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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.i18n.AppLanguage
import com.example.i18n.SkillFlexStrings
import com.example.ui.components.formatDuration
import com.example.ui.theme.RecordRed
import java.io.File

class CameraRecorderController {
    internal var videoCapture: VideoCapture<Recorder>? = null
    internal var activeRecording: Recording? = null
    internal var currentOutputFile: File? = null

    @SuppressLint("MissingPermission")
    fun startRecording(
        context: Context,
        language: AppLanguage = AppLanguage.EN,
        onStarted: () -> Unit,
        onFinalized: (file: File?, errorMessage: String?) -> Unit,
    ) {
        val capture = videoCapture
        if (capture == null) {
            onFinalized(null, SkillFlexStrings.t("record.camera_initializing", language))
            return
        }
        activeRecording?.stop()
        activeRecording = null

        val outFile = File(context.cacheDir, "skillflex_take_${System.currentTimeMillis()}.mp4")
        currentOutputFile = outFile
        val outputOptions = FileOutputOptions.Builder(outFile)
            .setFileSizeLimit(100L * 1024L * 1024L)
            .build()

        var pending = capture.output.prepareRecording(context, outputOptions)
        val hasAudio = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED
        if (hasAudio) {
            pending = pending.withAudioEnabled()
        }

        val executor = ContextCompat.getMainExecutor(context)
        activeRecording = pending.start(executor) { event ->
            when (event) {
                is VideoRecordEvent.Start -> {
                    onStarted()
                }
                is VideoRecordEvent.Finalize -> {
                    activeRecording = null
                    val savedFile = currentOutputFile
                    currentOutputFile = null
                    val isOk = !event.hasError() ||
                        event.error == VideoRecordEvent.Finalize.ERROR_DURATION_LIMIT_REACHED ||
                        event.error == VideoRecordEvent.Finalize.ERROR_FILE_SIZE_LIMIT_REACHED
                    if (isOk && savedFile != null && savedFile.exists() && savedFile.length() > 0L) {
                        onFinalized(savedFile, null)
                    } else {
                        runCatching { savedFile?.delete() }
                        val reason = when (event.error) {
                            VideoRecordEvent.Finalize.ERROR_INSUFFICIENT_STORAGE ->
                                SkillFlexStrings.t("record.error_storage", language)
                            VideoRecordEvent.Finalize.ERROR_SOURCE_INACTIVE ->
                                SkillFlexStrings.t("record.error_inactive", language)
                            else ->
                                SkillFlexStrings.t("record.error_generic", language)
                        }
                        onFinalized(null, reason)
                    }
                }
            }
        }
    }

    fun stopRecording() {
        activeRecording?.stop()
    }

    fun release() {
        runCatching { activeRecording?.stop() }
        activeRecording = null
        runCatching { currentOutputFile?.delete() }
        currentOutputFile = null
        videoCapture = null
    }
}

@Composable
fun CameraCapturePane(
    controller: CameraRecorderController,
    useFrontCamera: Boolean,
    isRecording: Boolean,
    elapsedSeconds: Int,
    maxDurationSeconds: Int,
    language: AppLanguage,
    onToggleCamera: () -> Unit,
    onCameraError: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var previewView by remember { mutableStateOf<PreviewView?>(null) }

    LaunchedEffect(previewView, useFrontCamera, lifecycleOwner) {
        val view = previewView ?: return@LaunchedEffect
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val mainExecutor = ContextCompat.getMainExecutor(context)
        providerFuture.addListener(
            {
                try {
                    val cameraProvider = providerFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = view.surfaceProvider
                    }
                    val qualitySelector = QualitySelector.fromOrderedList(
                        listOf(Quality.HD, Quality.SD),
                        FallbackStrategy.lowerQualityOrHigherThan(Quality.SD),
                    )
                    val recorder = Recorder.Builder()
                        .setQualitySelector(qualitySelector)
                        .build()
                    val videoCapture = VideoCapture.withOutput(recorder)

                    val preferredSelector = if (useFrontCamera) {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    } else {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    }
                    val fallbackSelector = if (useFrontCamera) {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    } else {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    }
                    val chosenSelector = when {
                        cameraProvider.hasCamera(preferredSelector) -> preferredSelector
                        cameraProvider.hasCamera(fallbackSelector) -> fallbackSelector
                        else -> null
                    }
                    if (chosenSelector == null) {
                        onCameraError(SkillFlexStrings.t("record.no_camera", language))
                        return@addListener
                    }

                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        chosenSelector,
                        preview,
                        videoCapture,
                    )
                    controller.videoCapture = videoCapture
                } catch (e: Exception) {
                    onCameraError(
                        e.localizedMessage ?: SkillFlexStrings.t("record.camera_start_failed", language),
                    )
                }
            },
            mainExecutor,
        )
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                if (controller.activeRecording != null) {
                    controller.stopRecording()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            controller.release()
            val future = ProcessCameraProvider.getInstance(context)
            future.addListener(
                { runCatching { future.get().unbindAll() } },
                ContextCompat.getMainExecutor(context),
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(3f / 4f)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF141D26)),
    ) {
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    previewView = this
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        // Top overlay: timer & camera flip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.62f),
                shape = RoundedCornerShape(999.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isRecording) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .background(RecordRed, CircleShape),
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = "${SkillFlexStrings.t("record.recording", language)} · ${formatDuration(elapsedSeconds)} / ${formatDuration(maxDurationSeconds)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                        )
                    } else {
                        Text(
                            text = SkillFlexStrings.format(
                                "home.max_duration",
                                language,
                                "duration" to formatDuration(maxDurationSeconds),
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                        )
                    }
                }
            }

            if (!isRecording) {
                Surface(
                    color = Color.Black.copy(alpha = 0.56f),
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
}
