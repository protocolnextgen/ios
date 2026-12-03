package com.example.ui.screens.live

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.LiveClassDto
import com.example.i18n.AppLanguage
import com.example.i18n.SkillFlexStrings
import com.example.ui.LiveUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.formatDuration
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.BrandVioletDeep
import com.example.ui.theme.EmeraldCtaEnd
import com.example.ui.theme.EmeraldCtaStart
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldTintSurface
import com.example.ui.theme.ForestInk
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.RecordRed
import com.example.ui.theme.RecordRedSoft
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private enum class LiveSubTab(val key: String, val tag: String) {
    UPCOMING("live.upcoming", "live_tab_upcoming"),
    MINE("live.mine", "live_tab_mine"),
    RECORDINGS("live.recordings", "live_tab_recordings"),
}

private val LiveSkills = listOf(
    "Confidence",
    "Clarity",
    "Structure",
    "Active Listening",
    "Vocabulary",
    "Body Language",
    "Interview Prep",
    "Group Discussion",
)

@Composable
fun LiveScreen(
    state: LiveUiState,
    language: AppLanguage,
    onLoad: (skillFilter: String?, languageFilter: String?) -> Unit,
    onOpenClass: (classId: String) -> Unit,
) {
    var activeTab by rememberSaveable { mutableStateOf(LiveSubTab.UPCOMING) }
    var selectedSkill by rememberSaveable { mutableStateOf<String?>(null) }
    var onlyMyLang by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(selectedSkill, onlyMyLang, language) {
        onLoad(selectedSkill, if (onlyMyLang) language.code else null)
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "live_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = SkillFlexStrings.t("live.title", language),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = ForestInk,
                    )
                    Text(
                        text = SkillFlexStrings.t("live.subtitle", language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted,
                    )
                }
            }

            item(key = "live_tabs") {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = GlassSurfaceStrong,
                    border = BorderStroke(1.dp, GlassBorder),
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        LiveSubTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            Surface(
                                onClick = { activeTab = tab },
                                shape = RoundedCornerShape(999.dp),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                                    .testTag(tab.tag),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(999.dp))
                                        .then(
                                            if (selected) {
                                                Modifier.background(
                                                    Brush.horizontalGradient(
                                                        listOf(EmeraldCtaStart, EmeraldCtaEnd),
                                                    ),
                                                )
                                            } else {
                                                Modifier
                                            },
                                        )
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = SkillFlexStrings.t(tab.key, language),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color.White else SlateMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (activeTab != LiveSubTab.MINE) {
                item(key = "live_filters") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = selectedSkill == null,
                                onClick = { selectedSkill = null },
                                label = { Text(SkillFlexStrings.t("live.all_skills", language)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldTintSurface,
                                    selectedLabelColor = BrandVioletDeep,
                                ),
                                modifier = Modifier.heightIn(min = 40.dp),
                            )
                            LiveSkills.forEach { skill ->
                                val isSel = selectedSkill == skill
                                FilterChip(
                                    selected = isSel,
                                    onClick = {
                                        selectedSkill = if (isSel) null else skill
                                    },
                                    label = { Text(SkillFlexStrings.skillLabel(skill, language)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldTintSurface,
                                        selectedLabelColor = BrandVioletDeep,
                                    ),
                                    modifier = Modifier.heightIn(min = 40.dp),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = SkillFlexStrings.format(
                                    "live.only_my_lang",
                                    language,
                                    "lang" to language.shortLabel,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateMuted,
                                fontWeight = FontWeight.Medium,
                            )
                            Switch(
                                checked = onlyMyLang,
                                onCheckedChange = { onlyMyLang = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = BrandViolet,
                                ),
                                modifier = Modifier.testTag("live_language_filter_switch"),
                            )
                        }
                    }
                }
            }

            if (state.error != null) {
                item(key = "live_error") {
                    ErrorBanner(
                        message = state.error,
                        onRetry = {
                            onLoad(selectedSkill, if (onlyMyLang) language.code else null)
                        },
                        retryLabel = SkillFlexStrings.t("common.retry", language),
                    )
                }
            }

            if (state.isLoading && state.upcomingClasses.isEmpty() && state.recordings.isEmpty()) {
                item(key = "live_loading") {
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
                                text = SkillFlexStrings.t("live.loading", language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted,
                            )
                        }
                    }
                }
            } else {
                when (activeTab) {
                    LiveSubTab.UPCOMING -> {
                        if (state.upcomingClasses.isEmpty()) {
                            item(key = "upcoming_empty") {
                                EmptyStateCard(
                                    icon = Icons.Filled.Sensors,
                                    title = SkillFlexStrings.t("live.no_classes", language),
                                    body = SkillFlexStrings.t("live.no_classes_sub", language),
                                    actionLabel = SkillFlexStrings.t("live.recordings", language),
                                    onAction = { activeTab = LiveSubTab.RECORDINGS },
                                )
                            }
                        } else {
                            items(state.upcomingClasses, key = { it.id }) { cls ->
                                LiveClassCard(
                                    cls = cls,
                                    isRecordingMode = false,
                                    language = language,
                                    onClick = { onOpenClass(cls.id) },
                                )
                            }
                        }
                    }

                    LiveSubTab.MINE -> {
                        val combinedMine = state.myUpcoming + state.myPast
                        if (combinedMine.isEmpty()) {
                            item(key = "mine_empty") {
                                EmptyStateCard(
                                    icon = Icons.Filled.EventBusy,
                                    title = SkillFlexStrings.t("live.no_mine", language),
                                    body = SkillFlexStrings.t("live.no_mine_sub", language),
                                    actionLabel = SkillFlexStrings.t("live.upcoming", language),
                                    onAction = { activeTab = LiveSubTab.UPCOMING },
                                )
                            }
                        } else {
                            if (state.myUpcoming.isNotEmpty()) {
                                item(key = "mine_upcoming_header") {
                                    Text(
                                        text = SkillFlexStrings.t("live.upcoming", language),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ForestInk,
                                    )
                                }
                                items(state.myUpcoming, key = { "my_up_${it.id}" }) { cls ->
                                    LiveClassCard(
                                        cls = cls,
                                        isRecordingMode = false,
                                        language = language,
                                        onClick = { onOpenClass(cls.id) },
                                    )
                                }
                            }
                            if (state.myPast.isNotEmpty()) {
                                item(key = "mine_past_header") {
                                    Text(
                                        text = SkillFlexStrings.t("live.recordings", language),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ForestInk,
                                        modifier = Modifier.padding(top = 4.dp),
                                    )
                                }
                                items(state.myPast, key = { "my_past_${it.id}" }) { cls ->
                                    LiveClassCard(
                                        cls = cls,
                                        isRecordingMode = cls.hasRecording,
                                        language = language,
                                        onClick = { onOpenClass(cls.id) },
                                    )
                                }
                            }
                        }
                    }

                    LiveSubTab.RECORDINGS -> {
                        if (state.recordings.isEmpty()) {
                            item(key = "recordings_empty") {
                                EmptyStateCard(
                                    icon = Icons.Filled.VideoLibrary,
                                    title = SkillFlexStrings.t("live.no_recordings", language),
                                    body = SkillFlexStrings.t("live.no_recordings_sub", language),
                                )
                            }
                        } else {
                            items(state.recordings, key = { "rec_${it.id}" }) { cls ->
                                LiveClassCard(
                                    cls = cls,
                                    isRecordingMode = true,
                                    language = language,
                                    onClick = { onOpenClass(cls.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveClassCard(
    cls: LiveClassDto,
    isRecordingMode: Boolean,
    language: AppLanguage,
    onClick: () -> Unit,
) {
    val isLiveNow = cls.status == "live"
    GlassCard(
        onClick = onClick,
        modifier = Modifier.testTag("live_class_card_${cls.id}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isLiveNow) {
                Surface(
                    color = RecordRedSoft,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(RecordRed, CircleShape),
                        )
                        Text(
                            text = SkillFlexStrings.t("live.live_now", language),
                            style = MaterialTheme.typography.labelSmall,
                            color = RecordRed,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            } else if (isRecordingMode || cls.hasRecording) {
                Surface(
                    color = EmeraldTintSurface,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayCircle,
                            contentDescription = null,
                            tint = BrandViolet,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = SkillFlexStrings.t("live.recording_badge", language),
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandVioletDeep,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            if (cls.isRegistered) {
                Surface(
                    color = SuccessGreenSoft,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = SuccessGreen,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = SkillFlexStrings.t("live.registered_badge", language),
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessGreen,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            Surface(
                color = GlassSurfaceStrong,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, GlassBorder),
            ) {
                Text(
                    text = AppLanguage.fromCode(cls.language).shortLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = BrandVioletDeep,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = cls.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = ForestInk,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = buildString {
                append(cls.mentor.name)
                if (!cls.skill.isNullOrBlank()) {
                    append(" · ")
                    append(SkillFlexStrings.skillLabel(cls.skill, language))
                }
            },
            style = MaterialTheme.typography.labelMedium,
            color = BrandViolet,
        )
        if (!cls.description.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = cls.description,
                style = MaterialTheme.typography.bodySmall,
                color = SlateMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CalendarToday,
                    contentDescription = null,
                    tint = SlateMuted,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = formatLiveDateTime(cls.scheduledAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateMuted,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = SlateMuted,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (isRecordingMode && cls.recordingDurationSeconds != null) {
                        formatDuration(cls.recordingDurationSeconds)
                    } else {
                        SkillFlexStrings.format(
                            "live.minutes",
                            language,
                            "min" to cls.durationMinutes.toString(),
                        )
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateMuted,
                )
            }
            if (!isRecordingMode && cls.status != "ended") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Groups,
                        contentDescription = null,
                        tint = if (cls.isFull) RecordRed else SlateMuted,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (cls.isFull) {
                            SkillFlexStrings.t("live.full", language)
                        } else {
                            SkillFlexStrings.format(
                                "live.seats_left",
                                language,
                                "count" to cls.seatsLeft.toString(),
                            )
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (cls.isFull) RecordRed else SlateMuted,
                    )
                }
            }
        }
    }
}

internal fun formatLiveDateTime(iso: String): String {
    return try {
        val cleaned = iso.replace("Z", "+0000").replace(Regex("\\.\\d+"), "")
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val date = parser.parse(cleaned)
        if (date != null) {
            SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(date)
        } else {
            iso.take(10)
        }
    } catch (_: Exception) {
        iso.take(10)
    }
}
