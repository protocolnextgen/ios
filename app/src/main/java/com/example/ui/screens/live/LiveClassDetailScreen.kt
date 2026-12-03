package com.example.ui.screens.live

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.ThumbUp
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.activity.ActivityTrackerUiState
import com.example.data.model.LiveClassDto
import com.example.i18n.AppLanguage
import com.example.i18n.SkillFlexStrings
import com.example.security.SafeUrl
import com.example.ui.LiveDetailUiState
import com.example.ui.LiveRoomNote
import com.example.ui.components.ActivityTrackerCard
import com.example.ui.components.EmeraldPrimaryButton
import com.example.ui.components.ErrorBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.VideoPlayerBox
import com.example.ui.components.formatDuration
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.BrandVioletDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldTintSurface
import com.example.ui.theme.ForestInk
import com.example.ui.theme.InfoTeal
import com.example.ui.theme.InfoTealSoft
import com.example.ui.theme.LavenderSurface
import com.example.ui.theme.RecordRed
import com.example.ui.theme.RecordRedSoft
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiveClassDetailScreen(
    classId: String,
    state: LiveDetailUiState,
    activityState: ActivityTrackerUiState,
    language: AppLanguage,
    onLoad: (String) -> Unit,
    onBack: () -> Unit,
    onRegister: (String) -> Unit,
    onUnregister: (String) -> Unit,
    onJoin: (String, (String) -> Unit) -> Unit,
    onLeaveInAppRoom: () -> Unit,
    onAddLiveNote: (String) -> Unit,
    onMarkUnderstood: () -> Unit,
    onReportProgress: (String, Int) -> Unit,
    onActivityForegroundChanged: (Boolean) -> Unit,
    onPlaybackProgressed: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var launchError by remember { mutableStateOf<String?>(null) }
    var noteDraft by rememberSaveable(classId) { mutableStateOf("") }

    val latestForegroundChanged by rememberUpdatedState(onActivityForegroundChanged)
    val latestLeaveInAppRoom by rememberUpdatedState(onLeaveInAppRoom)

    LaunchedEffect(classId) {
        onLoad(classId)
    }

    // Only run foreground lifecycle observation for the 4-minute tracker while inside the in-app lecture room.
    DisposableEffect(lifecycleOwner, classId, state.joinedInApp) {
        if (state.joinedInApp) {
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
            }
        } else {
            onDispose { }
        }
    }

    DisposableEffect(classId) {
        onDispose {
            latestLeaveInAppRoom()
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "live_detail_nav") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = {
                            if (state.joinedInApp) {
                                onLeaveInAppRoom()
                            }
                            onBack()
                        },
                        modifier = Modifier.testTag("live_detail_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = ForestInk,
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = SkillFlexStrings.t("live.title", language),
                        style = MaterialTheme.typography.titleMedium,
                        color = SlateMuted,
                    )
                }
            }

            if (state.isLoading && state.liveClass == null) {
                item(key = "live_detail_loading") {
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
                                text = SkillFlexStrings.t("live.detail_loading", language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted,
                            )
                        }
                    }
                }
            }

            val combinedError = state.error ?: state.actionError ?: launchError
            if (combinedError != null) {
                item(key = "live_detail_error") {
                    ErrorBanner(
                        message = combinedError,
                        onRetry = {
                            launchError = null
                            onLoad(classId)
                        },
                        retryLabel = SkillFlexStrings.t("common.retry", language),
                    )
                }
            }

            val cls = state.liveClass
            if (cls != null) {
                if (state.joinedInApp && (cls.isInApp || cls.joinUrl == null)) {
                    item(key = "live_in_app_room") {
                        InAppLectureRoomCard(
                            cls = cls,
                            notes = state.liveNotes,
                            noteDraft = noteDraft,
                            onNoteDraftChange = { noteDraft = it },
                            onSendNote = {
                                onAddLiveNote(noteDraft)
                                noteDraft = ""
                            },
                            understoodCount = state.understoodCount,
                            markedUnderstood = state.markedUnderstood,
                            onMarkUnderstood = onMarkUnderstood,
                            onLeaveRoom = onLeaveInAppRoom,
                            language = language,
                        )
                    }

                    item(key = "live_activity_tracker") {
                        ActivityTrackerCard(
                            state = activityState,
                            language = language,
                        )
                    }
                } else {
                    if (cls.hasRecording && !cls.recordingPlaybackUrl.isNullOrBlank()) {
                        item(key = "live_recording_player") {
                            GlassCard {
                                Text(
                                    text = SkillFlexStrings.t("live.recorded_lecture", language),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BrandViolet,
                                )
                                Spacer(Modifier.height(10.dp))
                                VideoPlayerBox(
                                    mediaUri = SafeUrl.parseSafeMediaUri(cls.recordingPlaybackUrl),
                                    missingTitle = SkillFlexStrings.t("live.recording_unavailable", language),
                                    missingBody = SkillFlexStrings.t("live.recording_unavailable_body", language),
                                    onProgressSeconds = { secs ->
                                        onReportProgress(cls.id, secs)
                                    },
                                    onPlaybackProgressed = onPlaybackProgressed,
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = SkillFlexStrings.format(
                                            "live.watched",
                                            language,
                                            "time" to formatDuration(cls.watchedSeconds),
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SlateMuted,
                                    )
                                    if (cls.recordingDurationSeconds != null) {
                                        Text(
                                            text = SkillFlexStrings.format(
                                                "live.length",
                                                language,
                                                "time" to formatDuration(cls.recordingDurationSeconds),
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SlateMuted,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "live_overview") {
                        GlassCard {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Surface(
                                    color = if (cls.status == "live") RecordRedSoft else EmeraldTintSurface,
                                    shape = RoundedCornerShape(999.dp),
                                ) {
                                    Text(
                                        text = when (cls.status) {
                                            "live" -> SkillFlexStrings.t("live.live_now", language)
                                            "ended" -> SkillFlexStrings.t("live.status_ended", language)
                                            "cancelled" -> SkillFlexStrings.t("live.status_cancelled", language)
                                            else -> SkillFlexStrings.t("live.status_scheduled", language)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (cls.status == "live") RecordRed else BrandVioletDeep,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                if (!cls.skill.isNullOrBlank()) {
                                    Surface(
                                        color = EmeraldTintSurface,
                                        shape = RoundedCornerShape(999.dp),
                                    ) {
                                        Text(
                                            text = SkillFlexStrings.skillLabel(cls.skill, language),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrandVioletDeep,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                                Surface(
                                    color = EmeraldTintSurface,
                                    shape = RoundedCornerShape(999.dp),
                                ) {
                                    Text(
                                        text = AppLanguage.fromCode(cls.language).shortLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandVioletDeep,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = cls.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = ForestInk,
                            )
                            if (!cls.description.isNullOrBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = cls.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateMuted,
                                )
                            }

                            Spacer(Modifier.height(14.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(EmeraldTintSurface, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = null,
                                        tint = BrandViolet,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = cls.mentor.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ForestInk,
                                    )
                                    if (!cls.mentor.headline.isNullOrBlank()) {
                                        Text(
                                            text = cls.mentor.headline,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SlateMuted,
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.CalendarToday,
                                        contentDescription = null,
                                        tint = SlateMuted,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = formatLiveDateTime(cls.scheduledAt),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateMuted,
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Schedule,
                                        contentDescription = null,
                                        tint = SlateMuted,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = SkillFlexStrings.format(
                                            "live.minutes",
                                            language,
                                            "min" to cls.durationMinutes.toString(),
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateMuted,
                                    )
                                }
                            }

                            if (cls.status != "ended" && cls.capacity > 0) {
                                Spacer(Modifier.height(12.dp))
                                val ratio = (cls.seatsTaken.toFloat() / cls.capacity.toFloat()).coerceIn(0f, 1f)
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    color = BrandViolet,
                                    trackColor = EmeraldTintSurface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = SkillFlexStrings.format(
                                        "live.seats_taken_summary",
                                        language,
                                        "taken" to cls.seatsTaken.toString(),
                                        "capacity" to cls.capacity.toString(),
                                        "left" to cls.seatsLeft.toString(),
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateMuted,
                                )
                            }

                            if (cls.status == "scheduled" || cls.status == "live") {
                                Spacer(Modifier.height(16.dp))

                                if (state.externalLinkOpened) {
                                    Surface(
                                        color = InfoTealSoft,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, InfoTeal.copy(alpha = 0.25f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("live_external_link_notice"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Info,
                                                contentDescription = null,
                                                tint = InfoTeal,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = SkillFlexStrings.t("live.external_opened_notice", language),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = InfoTeal,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                }

                                if (cls.isRegistered) {
                                    Surface(
                                        color = SuccessGreenSoft,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = SuccessGreen,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = cls.joinBlockedReason
                                                    ?: SkillFlexStrings.t("live.seat_reserved_info", language),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SuccessGreen,
                                                fontWeight = FontWeight.Medium,
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                }

                                when {
                                    !cls.isRegistered -> {
                                        EmeraldPrimaryButton(
                                            text = if (cls.isFull) {
                                                SkillFlexStrings.t("live.class_full", language)
                                            } else {
                                                SkillFlexStrings.t("live.register_to_join", language)
                                            },
                                            icon = Icons.Filled.EventAvailable,
                                            enabled = !cls.isFull,
                                            busy = state.isBusyAction,
                                            onClick = { onRegister(cls.id) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("live_register_btn"),
                                        )
                                    }

                                    cls.canJoin -> {
                                        val isInAppTarget = cls.isInApp || cls.joinUrl == null
                                        EmeraldPrimaryButton(
                                            text = if (isInAppTarget) {
                                                SkillFlexStrings.t("live.join_skillflex", language)
                                            } else {
                                                SkillFlexStrings.t("live.join_room", language)
                                            },
                                            icon = if (isInAppTarget) {
                                                Icons.Filled.Sensors
                                            } else {
                                                Icons.Filled.OpenInBrowser
                                            },
                                            busy = state.isBusyAction,
                                            onClick = {
                                                onJoin(cls.id) { url ->
                                                    val launched = SafeUrl.openSafeExternalUrl(context, url)
                                                    if (!launched) {
                                                        launchError = SkillFlexStrings.t("live.join_link_error", language)
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("live_join_room_btn"),
                                        )
                                    }

                                    else -> {
                                        // Registered but cannot join yet — show blocked reason cleanly (no unverified auto-join)
                                        if (!cls.joinBlockedReason.isNullOrBlank()) {
                                            Surface(
                                                color = EmeraldTintSurface,
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("live_join_blocked_banner"),
                                            ) {
                                                Text(
                                                    text = cls.joinBlockedReason,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = BrandVioletDeep,
                                                    fontWeight = FontWeight.Medium,
                                                    modifier = Modifier.padding(12.dp),
                                                )
                                            }
                                        }
                                    }
                                }

                                if (cls.isRegistered && cls.status == "scheduled") {
                                    Spacer(Modifier.height(10.dp))
                                    OutlinedButton(
                                        onClick = { onUnregister(cls.id) },
                                        enabled = !state.isBusyAction,
                                        shape = RoundedCornerShape(999.dp),
                                        border = BorderStroke(1.dp, BrandViolet.copy(alpha = 0.4f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("live_unregister_btn"),
                                    ) {
                                        Text(
                                            text = SkillFlexStrings.t("live.give_up_seat", language),
                                            color = BrandVioletDeep,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InAppLectureRoomCard(
    cls: LiveClassDto,
    notes: List<LiveRoomNote>,
    noteDraft: String,
    onNoteDraftChange: (String) -> Unit,
    onSendNote: () -> Unit,
    understoodCount: Int,
    markedUnderstood: Boolean,
    onMarkUnderstood: () -> Unit,
    onLeaveRoom: () -> Unit,
    language: AppLanguage,
) {
    GlassCard(modifier = Modifier.testTag("live_in_app_room_card")) {
        Column(modifier = Modifier.fillMaxWidth()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    color = RecordRedSoft,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = SkillFlexStrings.t("live.live_now", language),
                        style = MaterialTheme.typography.labelSmall,
                        color = RecordRed,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Surface(
                    color = EmeraldTintSurface,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = SkillFlexStrings.t("live.room_badge", language),
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandVioletDeep,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = cls.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = ForestInk,
            )
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = BrandViolet,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = cls.mentor.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = ForestInk,
                        fontWeight = FontWeight.Medium,
                    )
                }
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
                            "live.minutes",
                            language,
                            "min" to cls.durationMinutes.toString(),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Groups,
                        contentDescription = null,
                        tint = SlateMuted,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = SkillFlexStrings.format(
                            "live.registered_count",
                            language,
                            "taken" to cls.seatsTaken.toString(),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Surface(
                color = LavenderSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BrandViolet.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Sensors,
                            contentDescription = null,
                            tint = BrandViolet,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = SkillFlexStrings.t("live.live_stage_title", language),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = BrandVioletDeep,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = SkillFlexStrings.t("live.live_stage_sub", language),
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            EmeraldPrimaryButton(
                text = if (markedUnderstood && understoodCount > 0) {
                    SkillFlexStrings.format(
                        "live.understood_marked",
                        language,
                        "count" to understoodCount.toString(),
                    )
                } else {
                    SkillFlexStrings.t("live.mark_understood", language)
                },
                icon = Icons.Filled.ThumbUp,
                onClick = onMarkUnderstood,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("live_mark_understood_btn"),
            )

            Spacer(Modifier.height(16.dp))
            Text(
                text = SkillFlexStrings.t("live.qa_notes_title", language),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = ForestInk,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = onNoteDraftChange,
                    placeholder = {
                        Text(
                            text = SkillFlexStrings.t("live.qa_notes_hint", language),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("live_qa_note_input"),
                )
                OutlinedButton(
                    onClick = onSendNote,
                    enabled = noteDraft.trim().isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BrandViolet.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("live_qa_note_send_btn"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = SkillFlexStrings.t("live.qa_notes_send", language),
                        tint = BrandViolet,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            if (notes.isEmpty()) {
                Text(
                    text = SkillFlexStrings.t("live.qa_notes_empty", language),
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    notes.forEach { note ->
                        Surface(
                            color = EmeraldTintSurface.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = note.author,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandVioletDeep,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = note.text,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForestInk,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                onClick = onLeaveRoom,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, BrandViolet.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("live_leave_room_btn"),
            ) {
                Text(
                    text = SkillFlexStrings.t("live.leave_room", language),
                    color = BrandVioletDeep,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
