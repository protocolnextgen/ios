package com.example.ui.screens.mentor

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.MentorSummaryDto
import com.example.data.model.SwitchEventDto
import com.example.i18n.AppLanguage
import com.example.i18n.SkillFlexStrings
import com.example.ui.components.EmeraldPrimaryButton
import com.example.ui.components.GlassCard
import com.example.ui.components.formatIsoDateShort
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.BrandVioletDeep
import com.example.ui.theme.EmeraldTintSurface
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestInk
import com.example.ui.theme.LavenderBorder
import com.example.ui.theme.LavenderSurface
import com.example.ui.theme.SlateMuted

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MentorScreen(
    mentor: MentorSummaryDto?,
    switchHistory: List<SwitchEventDto>,
    language: AppLanguage,
    onLoadHistory: () -> Unit,
    onBack: () -> Unit,
    onBrowseMentors: () -> Unit,
) {
    LaunchedEffect(Unit) {
        onLoadHistory()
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
            item(key = "mentor_nav") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("mentor_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = ForestInk,
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = SkillFlexStrings.t("home.your_mentor", language),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = ForestInk,
                    )
                }
            }

            item(key = "current_mentor_card") {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(EmeraldTintSurface, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = BrandViolet,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = SkillFlexStrings.t("home.your_mentor", language).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandViolet,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = mentor?.name ?: SkillFlexStrings.t("home.mentor_pending", language),
                                style = MaterialTheme.typography.titleLarge,
                                color = ForestInk,
                            )
                            if (!mentor?.headline.isNullOrBlank()) {
                                Text(
                                    text = mentor!!.headline!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateMuted,
                                )
                            }
                        }
                    }

                    if (!mentor?.bio.isNullOrBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = mentor!!.bio!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted,
                        )
                    }

                    if (mentor != null && (mentor.languages.isNotEmpty() || mentor.skills.isNotEmpty())) {
                        Spacer(Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            mentor.languages.forEach { code ->
                                Surface(
                                    color = EmeraldTintSurface,
                                    shape = RoundedCornerShape(999.dp),
                                ) {
                                    Text(
                                        text = AppLanguage.fromCode(code).shortLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandVioletDeep,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            mentor.skills.forEach { skill ->
                                Surface(
                                    color = Color.White,
                                    shape = RoundedCornerShape(999.dp),
                                ) {
                                    Text(
                                        text = SkillFlexStrings.skillLabel(skill, language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SlateMuted,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "switch_promise_card") {
                GlassCard(
                    containerColor = LavenderSurface,
                    borderColor = LavenderBorder,
                ) {
                    Text(
                        text = SkillFlexStrings.t("home.switch_mentor_badge", language),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandViolet,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = SkillFlexStrings.t("mentor.switch_anytime_title", language),
                        style = MaterialTheme.typography.titleLarge,
                        color = ForestInk,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = SkillFlexStrings.t("home.switch_mentor_desc", language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted,
                    )
                    Spacer(Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PillarTile(
                                icon = Icons.Filled.CurrencyRupee,
                                title = SkillFlexStrings.t("mentor.pillar_free_title", language),
                                subtitle = SkillFlexStrings.t("mentor.pillar_free_sub", language),
                                modifier = Modifier.weight(1f),
                            )
                            PillarTile(
                                icon = Icons.Filled.History,
                                title = SkillFlexStrings.t("mentor.pillar_history_title", language),
                                subtitle = SkillFlexStrings.t("mentor.pillar_history_sub", language),
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PillarTile(
                                icon = Icons.Filled.VerifiedUser,
                                title = SkillFlexStrings.t("mentor.pillar_disruption_title", language),
                                subtitle = SkillFlexStrings.t("mentor.pillar_disruption_sub", language),
                                modifier = Modifier.weight(1f),
                            )
                            PillarTile(
                                icon = Icons.Filled.Groups,
                                title = SkillFlexStrings.t("mentor.pillar_pool_title", language),
                                subtitle = SkillFlexStrings.t("mentor.pillar_pool_sub", language),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    EmeraldPrimaryButton(
                        text = SkillFlexStrings.t("mentor.browse_cta", language),
                        icon = Icons.Filled.Autorenew,
                        onClick = onBrowseMentors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mentor_browse_btn"),
                    )
                }
            }

            if (switchHistory.isNotEmpty()) {
                item(key = "history_header") {
                    Text(
                        text = SkillFlexStrings.t("mentor.history_title", language),
                        style = MaterialTheme.typography.titleMedium,
                        color = ForestInk,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                items(switchHistory, key = { it.id }) { ev ->
                    GlassCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = if (!ev.from.isNullOrBlank()) "${ev.from} → ${ev.to}" else ev.to,
                                style = MaterialTheme.typography.titleSmall,
                                color = ForestInk,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = formatIsoDateShort(ev.at),
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateMuted,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = SkillFlexStrings.switchReasonLabel(ev.reasonLabel, language),
                            style = MaterialTheme.typography.bodySmall,
                            color = ForestDeep,
                        )
                        if (!ev.note.isNullOrBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = ev.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateMuted,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PillarTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = BrandViolet,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = ForestInk,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = SlateMuted,
            )
        }
    }
}
