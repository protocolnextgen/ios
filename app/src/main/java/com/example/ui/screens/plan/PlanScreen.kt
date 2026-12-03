package com.example.ui.screens.plan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.model.PlanItemDto
import com.example.i18n.AppLanguage
import com.example.i18n.SkillFlexStrings
import com.example.ui.PlanUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.GlassCard
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldTintSurface
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestInk
import com.example.ui.theme.LavenderBorder
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderSurface
import com.example.ui.theme.SlateMuted

@Composable
fun PlanScreen(
    state: PlanUiState,
    language: AppLanguage,
    onRetry: () -> Unit,
    onToggleItem: (planId: String, index: Int, done: Boolean) -> Unit,
    onGoHome: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "plan_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = SkillFlexStrings.t("plan.title", language),
                        style = MaterialTheme.typography.headlineMedium,
                        color = ForestInk,
                    )
                    Text(
                        text = SkillFlexStrings.t("plan.subtitle", language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted,
                    )
                }
            }

            if (state.error != null) {
                item(key = "plan_error") {
                    ErrorBanner(
                        message = state.error,
                        onRetry = onRetry,
                        retryLabel = SkillFlexStrings.t("common.retry", language),
                    )
                }
            }

            if (state.isLoading && state.plan == null) {
                item(key = "plan_loading") {
                    GlassCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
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
                                text = SkillFlexStrings.t("plan.loading", language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted,
                            )
                        }
                    }
                }
            } else if (state.plan == null) {
                item(key = "plan_empty") {
                    EmptyStateCard(
                        icon = Icons.Filled.Checklist,
                        title = SkillFlexStrings.t("plan.no_plan_title", language),
                        body = state.emptyMessage?.takeIf { it.isNotBlank() }
                            ?: SkillFlexStrings.t("plan.no_plan_body", language),
                        actionLabel = SkillFlexStrings.t("record.back_home", language),
                        onAction = onGoHome,
                    )
                }
            } else {
                val plan = state.plan
                val doneCount = plan.items.count { it.done }
                val totalCount = plan.items.size
                val fraction = if (totalCount > 0) doneCount.toFloat() / totalCount.toFloat() else 0f

                item(key = "plan_provenance") {
                    GlassCard(
                        containerColor = LavenderSurface,
                        borderColor = LavenderBorder,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = LavenderDeep,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = SkillFlexStrings.t("plan.provenance_title", language),
                                style = MaterialTheme.typography.titleSmall,
                                color = LavenderDeep,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = SkillFlexStrings.format(
                                "plan.provenance_body",
                                language,
                                "count" to plan.sourceFeedbackIds.size.coerceAtLeast(1).toString(),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = ForestInk,
                        )
                    }
                }

                item(key = "plan_progress") {
                    GlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = SkillFlexStrings.format(
                                    "plan.week_of",
                                    language,
                                    "date" to plan.weekOf.take(10),
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                color = ForestInk,
                            )
                            Surface(
                                color = EmeraldTintSurface,
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = SkillFlexStrings.format(
                                        "plan.done_count",
                                        language,
                                        "done" to doneCount.toString(),
                                        "total" to totalCount.toString(),
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ForestDeep,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { fraction },
                            color = EmeraldPrimary,
                            trackColor = EmeraldTintSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(999.dp)),
                        )
                    }
                }

                itemsIndexed(items = plan.items, key = { idx, item -> "${plan.id}_$idx" }) { idx, item ->
                    PlanChecklistCard(
                        item = item,
                        index = idx,
                        busy = state.togglingIndex == idx,
                        language = language,
                        onToggle = { onToggleItem(plan.id, idx, !item.done) },
                    )
                }

                item(key = "plan_motivation") {
                    GlassCard(
                        containerColor = EmeraldTintSurface,
                        borderColor = EmeraldPrimary.copy(alpha = 0.25f),
                    ) {
                        Text(
                            text = SkillFlexStrings.t("plan.motivation_title", language),
                            style = MaterialTheme.typography.titleMedium,
                            color = ForestDeep,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = SkillFlexStrings.t("plan.motivation_body", language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = ForestInk,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanChecklistCard(
    item: PlanItemDto,
    index: Int,
    busy: Boolean,
    language: AppLanguage,
    onToggle: () -> Unit,
) {
    val localizedTitle = SkillFlexStrings.translatePlanTitle(item.title, language)
    val localizedWhy = SkillFlexStrings.translatePlanWhy(item.why, language)

    GlassCard(
        containerColor = if (item.done) EmeraldTintSurface.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface,
        borderColor = if (item.done) EmeraldPrimary.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier
            .testTag("plan_item_card_$index")
            .clickable(enabled = !busy, onClick = onToggle),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            if (busy) {
                Box(
                    modifier = Modifier
                        .size(48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = EmeraldPrimary,
                    )
                }
            } else {
                Checkbox(
                    checked = item.done,
                    onCheckedChange = { onToggle() },
                    colors = CheckboxDefaults.colors(
                        checkedColor = EmeraldPrimary,
                        uncheckedColor = SlateMuted,
                    ),
                    modifier = Modifier.testTag("plan_item_checkbox_$index"),
                )
            }
            Spacer(Modifier.width(4.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 10.dp),
            ) {
                Text(
                    text = localizedTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (item.done) SlateMuted else ForestInk,
                    textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = localizedWhy,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted,
                )
            }
        }
    }
}
