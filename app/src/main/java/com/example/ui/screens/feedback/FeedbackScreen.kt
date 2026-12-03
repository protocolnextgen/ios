package com.example.ui.screens.feedback

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.FeedbackItemDto
import com.example.i18n.AppLanguage
import com.example.i18n.SkillFlexStrings
import com.example.security.SafeUrl
import com.example.ui.FeedbackUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.VideoPlayerBox
import com.example.ui.components.formatIsoDateShort
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldTintSurface
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestInk
import com.example.ui.theme.LavenderBorder
import com.example.ui.theme.LavenderDeep
import com.example.ui.theme.LavenderSurface
import com.example.ui.theme.SlateMuted

@Composable
fun FeedbackScreen(
    state: FeedbackUiState,
    language: AppLanguage,
    onRetry: () -> Unit,
    onOpenLesson: (lessonId: String) -> Unit,
    onOpenRecord: (assignmentId: String) -> Unit,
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
            item(key = "feedback_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = SkillFlexStrings.t("feedback.title", language),
                        style = MaterialTheme.typography.headlineMedium,
                        color = ForestInk,
                    )
                    Text(
                        text = SkillFlexStrings.t("feedback.subtitle", language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted,
                    )
                }
            }

            if (state.error != null) {
                item(key = "feedback_error") {
                    ErrorBanner(
                        message = state.error,
                        onRetry = onRetry,
                        retryLabel = SkillFlexStrings.t("common.retry", language),
                    )
                }
            }

            if (state.isLoading && state.items.isEmpty()) {
                item(key = "feedback_loading") {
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
                                text = SkillFlexStrings.t("feedback.loading", language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted,
                            )
                        }
                    }
                }
            } else if (state.items.isEmpty()) {
                item(key = "feedback_empty") {
                    EmptyStateCard(
                        icon = Icons.Filled.ChatBubbleOutline,
                        title = SkillFlexStrings.t("feedback.empty_title", language),
                        body = SkillFlexStrings.t("feedback.empty_body", language),
                        actionLabel = SkillFlexStrings.t("record.back_home", language),
                        onAction = onGoHome,
                    )
                }
            } else {
                items(items = state.items, key = { it.id }) { item ->
                    FeedbackCard(
                        item = item,
                        language = language,
                        onOpenLesson = { onOpenLesson(item.lesson.id) },
                        onOpenRecord = { onOpenRecord(item.assignmentId) },
                    )
                }

                item(key = "feedback_encouragement") {
                    GlassCard(
                        containerColor = EmeraldTintSurface,
                        borderColor = EmeraldPrimary.copy(alpha = 0.25f),
                    ) {
                        Text(
                            text = SkillFlexStrings.t("feedback.keep_going_title", language),
                            style = MaterialTheme.typography.titleMedium,
                            color = ForestDeep,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = SkillFlexStrings.t("feedback.keep_going_body", language),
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
private fun FeedbackCard(
    item: FeedbackItemDto,
    language: AppLanguage,
    onOpenLesson: () -> Unit,
    onOpenRecord: () -> Unit,
) {
    GlassCard(modifier = Modifier.testTag("feedback_card_${item.id}")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = SkillFlexStrings.translateServerText(item.assignment, language),
                    style = MaterialTheme.typography.titleMedium,
                    color = ForestInk,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${item.mentor} · ${formatIsoDateShort(item.at)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ForestDeep,
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        VideoPlayerBox(
            mediaUri = SafeUrl.parseSafeMediaUri(item.playbackUrl),
            missingTitle = SkillFlexStrings.t("feedback.submitted_recording", language),
            missingBody = SkillFlexStrings.t("feedback.recording_missing", language),
        )

        if (item.rubric.isNotEmpty() && item.rubricScores.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item.rubric.forEach { criterion ->
                    val rawScore = item.rubricScores[criterion.key]
                    if (rawScore != null) {
                        val maxVal = criterion.max.coerceAtLeast(1)
                        val fraction = (rawScore.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                        val scoreDisplay = if (rawScore % 1.0 == 0.0) {
                            rawScore.toInt().toString()
                        } else {
                            String.format("%.1f", rawScore)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = SkillFlexStrings.skillLabel(criterion.label, language),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ForestInk,
                                )
                                Text(
                                    text = "$scoreDisplay / $maxVal",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ForestDeep,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { fraction },
                                color = EmeraldPrimary,
                                trackColor = EmeraldTintSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                            )
                        }
                    }
                }
            }
        }

        // Mentor written feedback block (lavender surface matching web)
        Spacer(Modifier.height(14.dp))
        Surface(
            color = LavenderSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, LavenderBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = SkillFlexStrings.format(
                        "feedback.wrote",
                        language,
                        "mentor" to item.mentor,
                    ).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = LavenderDeep,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = item.freeform,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ForestInk,
                )
            }
        }

        if (!item.strengths.isNullOrBlank()) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF3FBF7), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = SkillFlexStrings.t("feedback.strengths", language),
                        style = MaterialTheme.typography.labelMedium,
                        color = ForestDeep,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = item.strengths,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ForestInk,
                    )
                }
            }
        }

        if (!item.nextStep.isNullOrBlank()) {
            Spacer(Modifier.height(10.dp))
            Surface(
                color = EmeraldTintSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = ForestDeep,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = SkillFlexStrings.t("feedback.next_step", language).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ForestDeep,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.nextStep,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ForestInk,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onOpenLesson,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f)),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayCircleOutline,
                    contentDescription = null,
                    tint = ForestDeep,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = SkillFlexStrings.t("lessons.open", language),
                    color = ForestDeep,
                )
            }
            OutlinedButton(
                onClick = onOpenRecord,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f)),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Videocam,
                    contentDescription = null,
                    tint = ForestDeep,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = SkillFlexStrings.t("feedback.open_assignment", language),
                    color = ForestDeep,
                )
            }
        }
    }
}
