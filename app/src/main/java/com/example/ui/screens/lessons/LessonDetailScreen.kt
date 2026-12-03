package com.example.ui.screens.lessons

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.activity.ActivityTrackerStatus
import com.example.activity.ActivityTrackerUiState
import com.example.data.model.LessonAssignmentDto
import com.example.i18n.AppLanguage
import com.example.i18n.SkillFlexStrings
import com.example.security.SafeUrl
import com.example.ui.LessonDetailUiState
import com.example.ui.components.ActivityTrackerCard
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
import com.example.ui.theme.SlateMuted

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonDetailScreen(
    lessonId: String,
    state: LessonDetailUiState,
    activityState: ActivityTrackerUiState,
    language: AppLanguage,
    onLoad: (String) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    onOpenRecord: (assignmentId: String) -> Unit,
    onOpenFeedback: () -> Unit,
    onStartActivityTracking: (String) -> Unit,
    onActivityForegroundChanged: (Boolean) -> Unit,
    onPlaybackProgressed: () -> Unit,
    onLearningInteraction: () -> Unit,
    onFinishActivitySession: () -> Unit,
    onStopActivityTracking: () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestStartTracking by rememberUpdatedState(onStartActivityTracking)
    val latestForegroundChanged by rememberUpdatedState(onActivityForegroundChanged)
    val latestStopTracking by rememberUpdatedState(onStopActivityTracking)

    LaunchedEffect(lessonId, language) {
        onLoad(lessonId)
    }

    // Start session once per lessonId when lesson loads; do NOT restart when language changes.
    val hasLoadedLesson = state.lesson != null && state.lesson.id == lessonId
    LaunchedEffect(lessonId, hasLoadedLesson) {
        if (hasLoadedLesson) {
            latestStartTracking(lessonId)
        }
    }

    DisposableEffect(lifecycleOwner, lessonId) {
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            latestForegroundChanged(true)
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> latestForegroundChanged(true)
                Lifecycle.Event.ON_PAUSE -> latestForegroundChanged(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            latestForegroundChanged(false)
            latestStopTracking()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "detail_nav") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("lesson_detail_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = ForestInk,
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = state.lesson?.track?.title?.let {
                            SkillFlexStrings.translateServerText(it, language)
                        } ?: SkillFlexStrings.t("lessons.title", language),
                        style = MaterialTheme.typography.titleMedium,
                        color = SlateMuted,
                    )
                }
            }

            if (state.isLoading && state.lesson == null) {
                item(key = "detail_loading") {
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
                                text = SkillFlexStrings.t("lessons.detail_loading", language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted,
                            )
                        }
                    }
                }
            }

            if (state.error != null) {
                item(key = "detail_error") {
                    ErrorBanner(
                        message = state.error,
                        onRetry = { onLoad(lessonId) },
                        retryLabel = SkillFlexStrings.t("common.retry", language),
                    )
                }
            }

            val lesson = state.lesson
            if (lesson != null) {
                item(key = "lesson_player") {
                    GlassCard {
                        Text(
                            text = SkillFlexStrings.translateServerText(lesson.module.title, language),
                            style = MaterialTheme.typography.labelMedium,
                            color = ForestDeep,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = SkillFlexStrings.translateServerText(lesson.title, language),
                            style = MaterialTheme.typography.headlineSmall,
                            color = ForestInk,
                        )
                        if (!lesson.summary.isNullOrBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = lesson.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted,
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        VideoPlayerBox(
                            mediaUri = SafeUrl.parseSafeMediaUri(lesson.playbackUrl),
                            missingTitle = SkillFlexStrings.t("lessons.no_video", language),
                            missingBody = SkillFlexStrings.t("lessons.no_video_body", language),
                            onPlaybackProgressed = onPlaybackProgressed,
                        )
                        if (lesson.availableLanguages.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = SkillFlexStrings.t("lessons.available_in", language),
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateMuted,
                            )
                            Spacer(Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                lesson.availableLanguages.forEach { code ->
                                    val opt = AppLanguage.fromCode(code)
                                    val selected = opt == language
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            onLearningInteraction()
                                            onSelectLanguage(opt)
                                        },
                                        label = { Text(opt.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = EmeraldTintSurface,
                                            selectedLabelColor = ForestDeep,
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("lesson_lang_chip_${opt.code}"),
                                    )
                                }
                            }
                        }
                    }
                }

                if (activityState.isVisible && !activityState.isGatedOff) {
                    item(key = "lesson_activity_tracker") {
                        ActivityTrackerCard(
                            state = activityState,
                            language = language,
                        )
                    }

                    val terminal = activityState.status == ActivityTrackerStatus.COMPLETED ||
                        activityState.status == ActivityTrackerStatus.INSUFFICIENT_OBSERVATION ||
                        activityState.status == ActivityTrackerStatus.FINALIZING
                    if (!terminal && !activityState.sessionId.isNullOrBlank()) {
                        item(key = "lesson_finish_session") {
                            OutlinedButton(
                                onClick = onFinishActivitySession,
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("lesson_finish_session_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.TaskAlt,
                                    contentDescription = null,
                                    tint = ForestDeep,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = SkillFlexStrings.t("lesson.finish_session", language),
                                    color = ForestDeep,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }

                if (lesson.assignments.isNotEmpty()) {
                    item(key = "assignments_title") {
                        Text(
                            text = SkillFlexStrings.t("lessons.assignments_title", language),
                            style = MaterialTheme.typography.titleLarge,
                            color = ForestInk,
                        )
                    }
                    items(items = lesson.assignments, key = { it.id }) { assignment ->
                        LessonAssignmentCard(
                            assignment = assignment,
                            language = language,
                            onRecord = {
                                onLearningInteraction()
                                onOpenRecord(assignment.id)
                            },
                            onSeeFeedback = {
                                onLearningInteraction()
                                onOpenFeedback()
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonAssignmentCard(
    assignment: LessonAssignmentDto,
    language: AppLanguage,
    onRecord: () -> Unit,
    onSeeFeedback: () -> Unit,
) {
    val sub = assignment.mySubmission
    val status = sub?.status ?: "not_started"
    val hasFeedback = sub?.hasFeedback == true

    GlassCard(modifier = Modifier.testTag("lesson_assignment_card_${assignment.id}")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = SkillFlexStrings.translateServerText(assignment.title, language),
                style = MaterialTheme.typography.titleMedium,
                color = ForestInk,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            SubmissionStatusPill(
                status = status,
                hasFeedback = hasFeedback,
                language = language,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = assignment.brief,
            style = MaterialTheme.typography.bodyMedium,
            color = SlateMuted,
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                tint = SlateMuted,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = SkillFlexStrings.format(
                    "home.max_duration",
                    language,
                    "duration" to formatDuration(assignment.maxDurationSeconds),
                ),
                style = MaterialTheme.typography.labelSmall,
                color = SlateMuted,
            )
        }
        Spacer(Modifier.height(14.dp))
        if (hasFeedback) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                EmeraldPrimaryButton(
                    text = SkillFlexStrings.t("home.see_feedback", language),
                    onClick = onSeeFeedback,
                    icon = Icons.Filled.CheckCircle,
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(
                    onClick = onRecord,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                    modifier = Modifier.heightIn(min = 50.dp),
                ) {
                    Text(
                        text = SkillFlexStrings.t("home.record_again", language),
                        color = ForestDeep,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        } else {
            EmeraldPrimaryButton(
                text = if (sub != null) {
                    SkillFlexStrings.t("home.record_again", language)
                } else {
                    SkillFlexStrings.t("home.record_answer", language)
                },
                onClick = onRecord,
                icon = Icons.Filled.Videocam,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lesson_record_button_${assignment.id}"),
            )
        }
    }
}
