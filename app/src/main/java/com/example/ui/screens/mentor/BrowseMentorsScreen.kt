package com.example.ui.screens.mentor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.MentorPoolItemDto
import com.example.i18n.AppLanguage
import com.example.i18n.SkillFlexStrings
import com.example.ui.MentorPoolUiState
import com.example.ui.components.EmeraldPrimaryButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.GlassCard
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.BrandVioletDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldTintSurface
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestInk
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft

private data class SwitchReasonOption(val code: String, val labelKey: String)

private val SwitchReasons = listOf(
    SwitchReasonOption("language_preference", "mentor.reason.language_mismatch"),
    SwitchReasonOption("teaching_style", "mentor.reason.teaching_style"),
    SwitchReasonOption("schedule_fit", "mentor.reason.scheduling"),
    SwitchReasonOption("fresh_perspective", "mentor.reason.want_different_skill_focus"),
    SwitchReasonOption("other", "mentor.reason.other"),
)

private val MentorSkillFilters = listOf(
    "Confidence",
    "Clarity",
    "Structure",
    "Active Listening",
    "Body Language",
    "Interview Prep",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BrowseMentorsScreen(
    currentMentorId: String?,
    state: MentorPoolUiState,
    language: AppLanguage,
    onLoadMentors: (languageFilter: String?, skillFilter: String?, query: String?) -> Unit,
    onSwitchMentor: (toMentorId: String, reasonCode: String, note: String?, onSuccess: () -> Unit) -> Unit,
    onClearSwitchError: () -> Unit,
    onBack: () -> Unit,
    onSwitchedSuccessfully: () -> Unit,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var langFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var skillFilter by rememberSaveable { mutableStateOf<String?>(null) }

    var pendingMentor by remember { mutableStateOf<MentorPoolItemDto?>(null) }
    var selectedReason by rememberSaveable { mutableStateOf(SwitchReasons.first().code) }
    var switchNote by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(langFilter, skillFilter, searchQuery) {
        if (searchQuery.isNotEmpty()) {
            kotlinx.coroutines.delay(300L)
        }
        onLoadMentors(
            langFilter,
            skillFilter,
            searchQuery.trim().takeIf { it.isNotEmpty() },
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "browse_nav") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = {
                            if (pendingMentor != null) {
                                pendingMentor = null
                                onClearSwitchError()
                            } else {
                                onBack()
                            }
                        },
                        modifier = Modifier.testTag("browse_mentors_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = ForestInk,
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (pendingMentor != null) {
                            SkillFlexStrings.t("mentor.confirm_switch_title", language)
                        } else {
                            SkillFlexStrings.t("home.switch_mentor_btn", language)
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = ForestInk,
                    )
                }
            }

            val chosen = pendingMentor
            if (chosen != null) {
                if (state.switchError != null) {
                    item(key = "switch_error") {
                        ErrorBanner(message = state.switchError)
                    }
                }
                item(key = "confirm_card") {
                    GlassCard {
                        Text(
                            text = SkillFlexStrings.format(
                                "mentor.switching_to",
                                language,
                                "name" to chosen.name,
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            color = ForestInk,
                        )
                        if (!chosen.headline.isNullOrBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = chosen.headline,
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateMuted,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = SuccessGreenSoft,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = SkillFlexStrings.t("mentor.free_keep_history_banner", language),
                                style = MaterialTheme.typography.bodySmall,
                                color = SuccessGreen,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(10.dp),
                            )
                        }

                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = SkillFlexStrings.t("mentor.why_switching", language),
                            style = MaterialTheme.typography.labelLarge,
                            color = ForestInk,
                        )
                        Spacer(Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            SwitchReasons.forEach { reason ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clickable { selectedReason = reason.code }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    RadioButton(
                                        selected = selectedReason == reason.code,
                                        onClick = { selectedReason = reason.code },
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = BrandViolet,
                                        ),
                                    )
                                    Text(
                                        text = SkillFlexStrings.t(reason.labelKey, language),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ForestInk,
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = switchNote,
                            onValueChange = { switchNote = it.take(500) },
                            label = { Text(SkillFlexStrings.t("mentor.optional_note_label", language)) },
                            placeholder = { Text(SkillFlexStrings.t("mentor.optional_note_hint", language)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandViolet,
                                unfocusedBorderColor = GlassBorder,
                            ),
                        )

                        Spacer(Modifier.height(16.dp))
                        EmeraldPrimaryButton(
                            text = SkillFlexStrings.t("mentor.confirm_btn", language),
                            icon = Icons.Filled.Autorenew,
                            busy = state.isSwitching,
                            onClick = {
                                onSwitchMentor(
                                    chosen.id,
                                    selectedReason,
                                    switchNote.trim().takeIf { it.isNotEmpty() },
                                    onSwitchedSuccessfully,
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("confirm_mentor_switch_btn"),
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                pendingMentor = null
                                onClearSwitchError()
                            },
                            enabled = !state.isSwitching,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                        ) {
                            Text(
                                text = SkillFlexStrings.t("common.cancel", language),
                                color = ForestDeep,
                            )
                        }
                    }
                }
            } else {
                item(key = "browse_filters") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it.take(80) },
                            leadingIcon = {
                                Icon(Icons.Filled.Search, contentDescription = null, tint = BrandViolet)
                            },
                            placeholder = { Text(SkillFlexStrings.t("mentor.search_hint", language)) },
                            singleLine = true,
                            shape = RoundedCornerShape(999.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandViolet,
                                unfocusedBorderColor = GlassBorder,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("browse_mentors_search"),
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = langFilter == null,
                                onClick = { langFilter = null },
                                label = { Text(SkillFlexStrings.t("mentor.all_languages", language)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldTintSurface,
                                    selectedLabelColor = BrandVioletDeep,
                                ),
                            )
                            AppLanguage.entries.forEach { opt ->
                                val selected = langFilter == opt.code
                                FilterChip(
                                    selected = selected,
                                    onClick = { langFilter = if (selected) null else opt.code },
                                    label = { Text(opt.shortLabel) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldTintSurface,
                                        selectedLabelColor = BrandVioletDeep,
                                    ),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = skillFilter == null,
                                onClick = { skillFilter = null },
                                label = { Text(SkillFlexStrings.t("mentor.all_skills", language)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldTintSurface,
                                    selectedLabelColor = BrandVioletDeep,
                                ),
                            )
                            MentorSkillFilters.forEach { sk ->
                                val selected = skillFilter == sk
                                FilterChip(
                                    selected = selected,
                                    onClick = { skillFilter = if (selected) null else sk },
                                    label = { Text(SkillFlexStrings.skillLabel(sk, language)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldTintSurface,
                                        selectedLabelColor = BrandVioletDeep,
                                    ),
                                )
                            }
                        }
                    }
                }

                if (state.error != null) {
                    item(key = "browse_error") {
                        ErrorBanner(
                            message = state.error,
                            onRetry = {
                                onLoadMentors(
                                    langFilter,
                                    skillFilter,
                                    searchQuery.trim().takeIf { it.isNotEmpty() },
                                )
                            },
                            retryLabel = SkillFlexStrings.t("common.retry", language),
                        )
                    }
                }

                if (state.isLoading && state.mentors.isEmpty()) {
                    item(key = "browse_loading") {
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
                                Text(SkillFlexStrings.t("mentor.loading", language), color = SlateMuted)
                            }
                        }
                    }
                } else if (state.mentors.isEmpty()) {
                    item(key = "browse_empty") {
                        EmptyStateCard(
                            icon = Icons.Filled.Person,
                            title = SkillFlexStrings.t("mentor.no_matching_title", language),
                            body = SkillFlexStrings.t("mentor.no_matching_body", language),
                        )
                    }
                } else {
                    items(state.mentors, key = { it.id }) { m ->
                        val isCurrent = m.id == currentMentorId
                        GlassCard(
                            modifier = Modifier.testTag("mentor_pool_card_${m.id}"),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(EmeraldTintSurface, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = null,
                                        tint = BrandViolet,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = m.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ForestInk,
                                    )
                                    if (!m.headline.isNullOrBlank()) {
                                        Text(
                                            text = m.headline,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SlateMuted,
                                        )
                                    }
                                }
                                Surface(
                                    color = when {
                                        isCurrent -> EmeraldTintSurface
                                        m.hasCapacity -> SuccessGreenSoft
                                        else -> Color(0xFFEDEAEF)
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                ) {
                                    Text(
                                        text = when {
                                            isCurrent -> SkillFlexStrings.t("mentor.current_badge", language)
                                            m.hasCapacity -> SkillFlexStrings.format(
                                                "mentor.open_seats",
                                                language,
                                                "count" to m.spare.toString(),
                                            )
                                            else -> SkillFlexStrings.t("live.full", language)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = when {
                                            isCurrent -> BrandVioletDeep
                                            m.hasCapacity -> SuccessGreen
                                            else -> SlateMuted
                                        },
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            if (!m.bio.isNullOrBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = m.bio,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateMuted,
                                )
                            }

                            if (m.languages.isNotEmpty() || m.skills.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    m.languages.forEach { code ->
                                        Surface(
                                            color = EmeraldTintSurface,
                                            shape = RoundedCornerShape(999.dp),
                                        ) {
                                            Text(
                                                text = AppLanguage.fromCode(code).shortLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = BrandVioletDeep,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            )
                                        }
                                    }
                                    m.skills.take(4).forEach { sk ->
                                        Surface(
                                            color = Color.White,
                                            shape = RoundedCornerShape(999.dp),
                                            border = BorderStroke(1.dp, GlassBorder),
                                        ) {
                                            Text(
                                                text = SkillFlexStrings.skillLabel(sk, language),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SlateMuted,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            if (!isCurrent && m.hasCapacity) {
                                Spacer(Modifier.height(14.dp))
                                EmeraldPrimaryButton(
                                    text = SkillFlexStrings.format(
                                        "mentor.select_btn",
                                        language,
                                        "name" to m.name.split(" ").first(),
                                    ),
                                    icon = Icons.Filled.Autorenew,
                                    onClick = {
                                        onClearSwitchError()
                                        pendingMentor = m
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("select_mentor_btn_${m.id}"),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
