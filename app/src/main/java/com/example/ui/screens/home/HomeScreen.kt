package com.example.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.queue.PendingSubmissionEntity
import com.example.data.local.queue.PendingSubmissionStatus
import com.example.data.model.MeResponse
import com.example.data.model.MentorSummaryDto
import com.example.data.model.WeekAssignmentDto
import com.example.i18n.AppLanguage
import com.example.i18n.SkillFlexStrings
import com.example.ui.HomeUiState
import com.example.ui.components.EmeraldPrimaryButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.SubmissionStatusPill
import com.example.ui.components.formatDuration
import com.example.ui.theme.BrandAccent
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.BrandVioletDeep
import com.example.ui.theme.EmeraldCtaEnd
import com.example.ui.theme.EmeraldCtaStart
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldTintSurface
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestInk
import com.example.ui.theme.FunOrangeSoft
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.InfoTeal
import com.example.ui.theme.InfoTealSoft
import com.example.ui.theme.LavenderBorder
import com.example.ui.theme.LavenderSurface
import com.example.ui.theme.RecordRed
import com.example.ui.theme.RecordRedSoft
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.WarnAmber
import com.example.ui.theme.WarnAmberSoft
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    me: MeResponse,
    state: HomeUiState,
    language: AppLanguage,
    pendingSubmissions: List<PendingSubmissionEntity> = emptyList(),
    isOnline: Boolean = true,
    onRetry: () -> Unit,
    onRetryPending: (String) -> Unit = {},
    onRetryAllPending: () -> Unit = {},
    onDeletePending: (String) -> Unit = {},
    onOpenRecord: (assignmentId: String) -> Unit,
    onOpenLesson: (lessonId: String) -> Unit,
    onOpenFeedback: () -> Unit,
    onOpenLessonsTab: () -> Unit,
    onOpenPlanTab: () -> Unit,
    onOpenMentorInfo: () -> Unit,
    onSwitchMentor: () -> Unit,
) {
    val firstName = me.name.trim().split(" ").firstOrNull().orEmpty().ifBlank { me.name }
    val unstartedCount = state.assignments.count {
        it.status == "not_started" || it.status == "draft"
    }
    val inReviewCount = state.assignments.count {
        (it.status == "submitted" || it.status == "in_review") && !it.hasFeedback
    }
    val reviewedCount = state.assignments.count { it.hasFeedback || it.status == "reviewed" }

    val statusSubtitle = when {
        unstartedCount == 1 -> SkillFlexStrings.t("home.status_waiting_one", language)
        unstartedCount > 1 -> SkillFlexStrings.format(
            "home.status_waiting_many",
            language,
            "count" to unstartedCount.toString(),
        )
        inReviewCount > 0 -> SkillFlexStrings.t("home.status_in_review", language)
        reviewedCount > 0 -> SkillFlexStrings.t("home.status_feedback_ready", language)
        else -> SkillFlexStrings.t("home.subtitle", language)
    }

    val step2Badge = when {
        inReviewCount > 0 -> SkillFlexStrings.t("home.in_review", language)
        unstartedCount > 0 -> SkillFlexStrings.format(
            "home.pending_count",
            language,
            "count" to unstartedCount.toString(),
        )
        else -> null
    }
    val step3Badge = if (reviewedCount > 0) {
        SkillFlexStrings.format("home.reviewed_count", language, "count" to reviewedCount.toString())
    } else {
        null
    }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Namaste Greeting + Dynamic Subtitle + Violet Accent Bar (matches screenshot)
            item(key = "greeting") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${SkillFlexStrings.format("home.greeting", language, "name" to firstName)} 👋",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = ForestInk,
                    )
                    Text(
                        text = statusSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted,
                    )
                    Spacer(Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .width(46.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(EmeraldCtaStart, EmeraldCtaEnd),
                                ),
                            ),
                    )
                }
            }

            // 2. CORE FEATURE · FREE SWITCHING Mentor Card (matches screenshot)
            item(key = "mentor_card") {
                MentorSwitchHeroCard(
                    mentor = state.mentor,
                    language = language,
                    onSwitchMentor = onSwitchMentor,
                    onOpenMentorInfo = onOpenMentorInfo,
                )
            }

            // 3. Quote Pill Card (matches screenshot)
            item(key = "quote_pill") {
                GlassCard(
                    containerColor = GlassSurfaceStrong,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FormatQuote,
                            contentDescription = null,
                            tint = BrandAccent,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = SkillFlexStrings.t("home.quote", language),
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic,
                            color = SlateMuted,
                        )
                    }
                }
            }

            if (pendingSubmissions.isNotEmpty()) {
                item(key = "pending_upload_queue") {
                    PendingUploadsSection(
                        items = pendingSubmissions,
                        isOnline = isOnline,
                        language = language,
                        onRetryItem = onRetryPending,
                        onRetryAll = onRetryAllPending,
                        onDeleteItem = onDeletePending,
                    )
                }
            }

            if (state.error != null) {
                item(key = "home_error") {
                    ErrorBanner(
                        message = state.error,
                        onRetry = onRetry,
                        retryLabel = SkillFlexStrings.t("common.retry", language),
                    )
                }
            }

            // 4. How to use SkillFlex — 4 Numbered Steps on Vertical Violet Rail
            item(key = "guide_section") {
                Column(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = SkillFlexStrings.t("home.how_it_works", language),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ForestInk,
                    )
                    Text(
                        text = SkillFlexStrings.t("home.how_sub", language),
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted,
                    )
                    Spacer(Modifier.height(2.dp))

                    val steps = listOf(
                        StepSpec(
                            number = "1",
                            icon = Icons.Filled.PlayArrow,
                            iconBg = EmeraldTintSurface,
                            iconTint = ForestInk,
                            title = SkillFlexStrings.t("home.step1_title", language),
                            badge = null,
                            body = SkillFlexStrings.t("home.step1_desc", language),
                            onClick = onOpenLessonsTab,
                            testTag = "home_step_1",
                        ),
                        StepSpec(
                            number = "2",
                            icon = Icons.Filled.Mic,
                            iconBg = FunOrangeSoft,
                            iconTint = SlateMuted,
                            title = SkillFlexStrings.t("home.step2_title", language),
                            badge = step2Badge,
                            body = SkillFlexStrings.t("home.step2_desc", language),
                            onClick = {
                                val nextAssignment = state.assignments.firstOrNull {
                                    it.status == "not_started" || it.status == "draft"
                                }
                                if (nextAssignment != null) {
                                    onOpenRecord(nextAssignment.id)
                                } else {
                                    scope.launch {
                                        listState.animateScrollToItem(index = 4)
                                    }
                                }
                            },
                            testTag = "home_step_2",
                        ),
                        StepSpec(
                            number = "3",
                            icon = Icons.Filled.Edit,
                            iconBg = EmeraldTintSurface,
                            iconTint = ForestInk,
                            title = SkillFlexStrings.t("home.step3_title", language),
                            badge = step3Badge,
                            body = SkillFlexStrings.t("home.step3_desc", language),
                            onClick = onOpenFeedback,
                            testTag = "home_step_3",
                        ),
                        StepSpec(
                            number = "4",
                            icon = Icons.Filled.TrackChanges,
                            iconBg = InfoTealSoft,
                            iconTint = ForestInk,
                            title = SkillFlexStrings.t("home.step4_title", language),
                            badge = null,
                            body = SkillFlexStrings.t("home.step4_desc", language),
                            onClick = onOpenPlanTab,
                            testTag = "home_step_4",
                        ),
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        steps.forEachIndexed { idx, spec ->
                            JourneyStepRailRow(
                                spec = spec,
                                showTopConnector = idx > 0,
                                showBottomConnector = idx < steps.lastIndex,
                            )
                        }
                    }
                }
            }

            // 5. This week's assignments
            item(key = "week_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = SkillFlexStrings.t("home.this_week", language),
                        style = MaterialTheme.typography.titleLarge,
                        color = ForestInk,
                        modifier = Modifier.weight(1f),
                    )
                    if (state.assignments.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (unstartedCount + inReviewCount > 0) {
                                CountPill(
                                    label = SkillFlexStrings.format(
                                        "home.pending_count",
                                        language,
                                        "count" to (unstartedCount + inReviewCount).toString(),
                                    ),
                                    bg = WarnAmberSoft,
                                    fg = WarnAmber,
                                )
                            }
                            CountPill(
                                label = SkillFlexStrings.format(
                                    "home.reviewed_count",
                                    language,
                                    "count" to reviewedCount.toString(),
                                ),
                                bg = EmeraldTintSurface,
                                fg = ForestDeep,
                            )
                        }
                    }
                }
            }

            if (state.isLoading && state.assignments.isEmpty()) {
                item(key = "home_loading") {
                    GlassCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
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
                                text = SkillFlexStrings.t("home.loading_tasks", language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted,
                            )
                        }
                    }
                }
            } else if (state.assignments.isEmpty()) {
                item(key = "home_empty") {
                    EmptyStateCard(
                        icon = Icons.AutoMirrored.Filled.Assignment,
                        title = SkillFlexStrings.t("home.no_assignments", language),
                        body = SkillFlexStrings.t("home.step1_desc", language),
                        actionLabel = SkillFlexStrings.t("nav.lessons", language),
                        onAction = onOpenLessonsTab,
                    )
                }
            } else {
                items(items = state.assignments, key = { it.id }) { assignment ->
                    WeekAssignmentCard(
                        assignment = assignment,
                        language = language,
                        onRecord = { onOpenRecord(assignment.id) },
                        onOpenLesson = { onOpenLesson(assignment.lesson.id) },
                        onOpenFeedback = onOpenFeedback,
                    )
                }
            }

            // 6. Small steps. Big progress. closing card (matches bottom of screenshot 1)
            item(key = "closing_motivation") {
                GlassCard(
                    contentPadding = PaddingValues(18.dp),
                    onClick = onOpenPlanTab,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(InfoTealSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = BrandViolet,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = SkillFlexStrings.t("home.close_title", language),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = ForestInk,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = SkillFlexStrings.t("home.close_sub", language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted,
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class StepSpec(
    val number: String,
    val icon: ImageVector,
    val iconBg: Color,
    val iconTint: Color,
    val title: String,
    val badge: String?,
    val body: String,
    val onClick: () -> Unit,
    val testTag: String,
)

@Composable
private fun MentorSwitchHeroCard(
    mentor: MentorSummaryDto?,
    language: AppLanguage,
    onSwitchMentor: () -> Unit,
    onOpenMentorInfo: () -> Unit,
) {
    GlassCard(
        containerColor = LavenderSurface,
        borderColor = LavenderBorder,
        contentPadding = PaddingValues(18.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Autorenew,
                contentDescription = null,
                tint = BrandViolet,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = SkillFlexStrings.t("home.switch_mentor_badge", language),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = BrandViolet,
            )
        }

        Spacer(Modifier.height(10.dp))

        Surface(
            color = GlassSurfaceStrong,
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, GlassBorder),
        ) {
            Text(
                text = SkillFlexStrings.t("home.switch_mentor_guarantee", language),
                style = MaterialTheme.typography.labelSmall,
                color = BrandVioletDeep,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(EmeraldTintSurface),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    tint = BrandViolet,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = mentor?.name ?: SkillFlexStrings.t("home.mentor_pending", language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestInk,
            )
        }

        Spacer(Modifier.height(4.dp))
        Text(
            text = SkillFlexStrings.t("home.switch_mentor_desc", language),
            style = MaterialTheme.typography.bodyMedium,
            color = SlateMuted,
        )

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            EmeraldPrimaryButton(
                text = if (mentor != null) {
                    "${SkillFlexStrings.t("home.switch_mentor_btn", language)} →"
                } else {
                    "${SkillFlexStrings.t("home.switch_mentor_choose", language)} →"
                },
                onClick = onSwitchMentor,
                icon = Icons.Filled.Autorenew,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_switch_mentor_btn"),
            )

            Surface(
                onClick = onOpenMentorInfo,
                shape = CircleShape,
                color = GlassSurfaceStrong,
                border = BorderStroke(1.dp, GlassBorder),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("home_mentor_info_btn"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = SkillFlexStrings.t("home.your_mentor", language),
                        tint = BrandViolet,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun JourneyStepRailRow(
    spec: StepSpec,
    showTopConnector: Boolean,
    showBottomConnector: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Left vertical rail with numbered 3D orb
        Box(
            modifier = Modifier
                .width(44.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .background(if (showTopConnector) BrandViolet.copy(alpha = 0.22f) else Color.Transparent),
                )
                Spacer(Modifier.height(38.dp))
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .background(if (showBottomConnector) BrandViolet.copy(alpha = 0.22f) else Color.Transparent),
                )
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .shadow(
                        elevation = 6.dp,
                        shape = CircleShape,
                        ambientColor = BrandViolet.copy(alpha = 0.35f),
                        spotColor = BrandViolet.copy(alpha = 0.35f),
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(EmeraldCtaStart, EmeraldCtaEnd),
                        ),
                    )
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = spec.number,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        // Step Card
        GlassCard(
            onClick = spec.onClick,
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier
                .weight(1f)
                .testTag(spec.testTag),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(spec.iconBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = spec.icon,
                        contentDescription = null,
                        tint = spec.iconTint,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = spec.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ForestInk,
                        )
                        if (spec.badge != null) {
                            Surface(
                                color = WarnAmberSoft,
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = spec.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarnAmber,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = spec.body,
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted,
                    )
                }
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = BrandViolet,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun WeekAssignmentCard(
    assignment: WeekAssignmentDto,
    language: AppLanguage,
    onRecord: () -> Unit,
    onOpenLesson: () -> Unit,
    onOpenFeedback: () -> Unit,
) {
    val reviewed = assignment.hasFeedback || assignment.status == "reviewed"
    val submittedOrReview = assignment.status == "submitted" || assignment.status == "in_review"

    GlassCard(
        modifier = Modifier.testTag("week_assignment_card_${assignment.id}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = SkillFlexStrings.translateServerText(assignment.track, language),
                style = MaterialTheme.typography.labelSmall,
                color = ForestDeep,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            SubmissionStatusPill(
                status = assignment.status,
                hasFeedback = assignment.hasFeedback,
                language = language,
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = SkillFlexStrings.translateServerText(assignment.title, language),
            style = MaterialTheme.typography.titleMedium,
            color = ForestInk,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = assignment.brief,
            style = MaterialTheme.typography.bodyMedium,
            color = SlateMuted,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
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
            Text(
                text = "· ${SkillFlexStrings.translateServerText(assignment.lesson.title, language)}",
                style = MaterialTheme.typography.labelSmall,
                color = SlateMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.height(14.dp))
        if (reviewed) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                EmeraldPrimaryButton(
                    text = SkillFlexStrings.t("home.see_feedback", language),
                    onClick = onOpenFeedback,
                    icon = Icons.Filled.CheckCircle,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("see_feedback_btn_${assignment.id}"),
                )
                OutlinedButton(
                    onClick = onRecord,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .heightIn(min = 50.dp)
                        .testTag("record_again_btn_${assignment.id}"),
                ) {
                    Text(
                        text = SkillFlexStrings.t("home.record_again", language),
                        color = ForestDeep,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                EmeraldPrimaryButton(
                    text = if (submittedOrReview) {
                        SkillFlexStrings.t("home.record_again", language)
                    } else {
                        SkillFlexStrings.t("home.record_answer", language)
                    },
                    onClick = onRecord,
                    icon = Icons.Filled.Videocam,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("record_assignment_btn_${assignment.id}"),
                )
                OutlinedButton(
                    onClick = onOpenLesson,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .heightIn(min = 50.dp)
                        .testTag("open_lesson_btn_${assignment.lesson.id}"),
                ) {
                    Text(
                        text = SkillFlexStrings.t("lessons.open", language),
                        color = ForestDeep,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun PendingUploadsSection(
    items: List<PendingSubmissionEntity>,
    isOnline: Boolean,
    language: AppLanguage,
    onRetryItem: (String) -> Unit,
    onRetryAll: () -> Unit,
    onDeleteItem: (String) -> Unit,
) {
    GlassCard(
        containerColor = InfoTealSoft,
        borderColor = InfoTeal.copy(alpha = 0.28f),
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.testTag("pending_uploads_section"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Filled.CloudUpload,
                    contentDescription = null,
                    tint = InfoTeal,
                    modifier = Modifier.size(20.dp),
                )
                Column {
                    Text(
                        text = SkillFlexStrings.t("queue.section_title", language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForestInk,
                    )
                    Text(
                        text = SkillFlexStrings.t("queue.subtitle", language),
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted,
                    )
                }
            }
            if (isOnline && items.any { it.status != PendingSubmissionStatus.UPLOADING }) {
                TextButton(
                    onClick = onRetryAll,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("retry_all_pending_btn"),
                ) {
                    Text(
                        text = SkillFlexStrings.t("queue.retry_all", language),
                        color = InfoTeal,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        if (!isOnline) {
            Spacer(Modifier.height(10.dp))
            Surface(
                color = WarnAmberSoft,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.WifiOff,
                        contentDescription = null,
                        tint = WarnAmber,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = SkillFlexStrings.t("queue.waiting_network", language),
                        style = MaterialTheme.typography.labelMedium,
                        color = WarnAmber,
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items.forEach { item ->
                val isUploading = item.status == PendingSubmissionStatus.UPLOADING
                val isFailed = item.status == PendingSubmissionStatus.FAILED
                val pillBg = when {
                    isUploading -> InfoTealSoft
                    isFailed -> RecordRedSoft
                    else -> WarnAmberSoft
                }
                val pillFg = when {
                    isUploading -> InfoTeal
                    isFailed -> RecordRed
                    else -> WarnAmber
                }
                val statusText = when {
                    isUploading -> SkillFlexStrings.t("queue.status_uploading", language)
                    isFailed -> SkillFlexStrings.t("queue.status_failed", language)
                    else -> SkillFlexStrings.t("queue.status_queued", language)
                }

                Surface(
                    color = GlassSurfaceStrong,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pending_item_${item.id}"),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = SkillFlexStrings.translateServerText(item.assignmentTitle, language),
                                style = MaterialTheme.typography.titleSmall,
                                color = ForestInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            CountPill(label = statusText, bg = pillBg, fg = pillFg)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = formatDuration(item.durationSeconds),
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateMuted,
                            )
                            if (item.attemptCount > 0) {
                                Text(
                                    text = "· ${SkillFlexStrings.format("queue.attempts_count", language, "count" to item.attemptCount.toString())}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateMuted,
                                )
                            }
                        }

                        if (!item.lastError.isNullOrBlank()) {
                            Text(
                                text = item.lastError,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isFailed) RecordRed else SlateMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = { onRetryItem(item.id) },
                                enabled = !isUploading && isOnline,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, InfoTeal.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("retry_pending_${item.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    tint = InfoTeal,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = SkillFlexStrings.t("queue.retry_now", language),
                                    color = InfoTeal,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }

                            OutlinedButton(
                                onClick = { onDeleteItem(item.id) },
                                enabled = !isUploading,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, RecordRed.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("delete_pending_${item.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = SkillFlexStrings.t("queue.remove", language),
                                    tint = RecordRed,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = SkillFlexStrings.t("queue.remove", language),
                                    color = RecordRed,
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

@Composable
private fun CountPill(
    label: String,
    bg: Color,
    fg: Color,
) {
    Surface(color = bg, shape = RoundedCornerShape(999.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
