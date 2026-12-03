package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.activity.ActivityTrackerStatus
import com.example.activity.ActivityTrackerUiState
import com.example.i18n.AppLanguage
import com.example.i18n.SkillFlexStrings
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.BrandVioletDeep
import com.example.ui.theme.EmeraldTintSurface
import com.example.ui.theme.ForestInk
import com.example.ui.theme.InfoTeal
import com.example.ui.theme.InfoTealSoft
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft
import com.example.ui.theme.WarnAmber
import com.example.ui.theme.WarnAmberSoft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActivityTrackerCard(
    state: ActivityTrackerUiState,
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    if (!state.isVisible || state.isGatedOff) return

    val (pillBg, pillFg, statusKey) = when (state.status) {
        ActivityTrackerStatus.READY -> Triple(EmeraldTintSurface, BrandVioletDeep, "activity.status_ready")
        ActivityTrackerStatus.RECORDING -> Triple(SuccessGreenSoft, SuccessGreen, "activity.status_recording")
        ActivityTrackerStatus.RETRYING -> Triple(WarnAmberSoft, WarnAmber, "activity.status_retrying")
        ActivityTrackerStatus.FINALIZING -> Triple(InfoTealSoft, InfoTeal, "activity.status_finalizing")
        ActivityTrackerStatus.COMPLETED -> Triple(SuccessGreenSoft, SuccessGreen, "activity.status_completed")
        ActivityTrackerStatus.INSUFFICIENT_OBSERVATION -> Triple(
            WarnAmberSoft,
            WarnAmber,
            "activity.status_insufficient",
        )
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("activity_tracker_card"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Timeline,
                        contentDescription = null,
                        tint = BrandViolet,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = SkillFlexStrings.t("activity.title", language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ForestInk,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    color = pillBg,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, pillFg.copy(alpha = 0.24f)),
                    modifier = Modifier.testTag("activity_tracker_status_pill"),
                ) {
                    Text(
                        text = SkillFlexStrings.t(statusKey, language),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = pillFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = SkillFlexStrings.t("activity.notice", language),
                style = MaterialTheme.typography.bodySmall,
                color = SlateMuted,
                modifier = Modifier.testTag("activity_tracker_notice"),
            )

            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ActivityMetricChip(
                    label = SkillFlexStrings.format(
                        "activity.observed",
                        language,
                        "count" to state.observedCount.toString(),
                    ),
                    bg = SuccessGreenSoft,
                    fg = SuccessGreen,
                    tag = "activity_metric_observed",
                )
                ActivityMetricChip(
                    label = SkillFlexStrings.format(
                        "activity.delivered",
                        language,
                        "count" to state.deliveredCount.toString(),
                    ),
                    bg = InfoTealSoft,
                    fg = InfoTeal,
                    tag = "activity_metric_delivered",
                )
                ActivityMetricChip(
                    label = SkillFlexStrings.format(
                        "activity.expected",
                        language,
                        "count" to state.expectedCount.toString(),
                    ),
                    bg = EmeraldTintSurface,
                    fg = BrandVioletDeep,
                    tag = "activity_metric_expected",
                )
                ActivityMetricChip(
                    label = SkillFlexStrings.format(
                        "activity.unconfirmed",
                        language,
                        "count" to state.unconfirmedCount.toString(),
                    ),
                    bg = if (state.unconfirmedCount > 0) WarnAmberSoft else EmeraldTintSurface,
                    fg = if (state.unconfirmedCount > 0) WarnAmber else SlateMuted,
                    tag = "activity_metric_unconfirmed",
                )
            }
        }
    }
}

@Composable
private fun ActivityMetricChip(
    label: String,
    bg: Color,
    fg: Color,
    tag: String,
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.2f)),
        modifier = Modifier.testTag(tag),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}
