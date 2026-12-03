package com.example.ui.screens.lessons

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.LessonListItemDto
import com.example.data.model.ModuleDto
import com.example.data.model.TrackDto
import com.example.i18n.AppLanguage
import com.example.i18n.SkillFlexStrings
import com.example.ui.LessonsUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.formatDuration
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldTintSurface
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestInk
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.SlateMuted

@Composable
fun LessonsScreen(
    state: LessonsUiState,
    language: AppLanguage,
    onRetry: () -> Unit,
    onOpenLesson: (lessonId: String) -> Unit,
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
            item(key = "lessons_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = SkillFlexStrings.t("lessons.title", language),
                        style = MaterialTheme.typography.headlineMedium,
                        color = ForestInk,
                    )
                    Text(
                        text = SkillFlexStrings.format(
                            "lessons.subtitle",
                            language,
                            "lang" to language.label,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted,
                    )
                }
            }

            if (state.error != null) {
                item(key = "lessons_error") {
                    ErrorBanner(
                        message = state.error,
                        onRetry = onRetry,
                        retryLabel = SkillFlexStrings.t("common.retry", language),
                    )
                }
            }

            if (state.isLoading && state.tracks.isEmpty()) {
                item(key = "lessons_loading") {
                    GlassCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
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
                                text = SkillFlexStrings.t("lessons.loading", language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted,
                            )
                        }
                    }
                }
            } else if (state.tracks.isEmpty()) {
                item(key = "lessons_empty") {
                    EmptyStateCard(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        title = SkillFlexStrings.t("lessons.empty", language),
                        body = SkillFlexStrings.t("home.step1_desc", language),
                        actionLabel = SkillFlexStrings.t("common.refresh", language),
                        onAction = onRetry,
                    )
                }
            } else {
                items(items = state.tracks, key = { it.id }) { track ->
                    TrackSectionCard(
                        track = track,
                        language = language,
                        onOpenLesson = onOpenLesson,
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackSectionCard(
    track: TrackDto,
    language: AppLanguage,
    onOpenLesson: (lessonId: String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(modifier = Modifier.padding(top = 4.dp)) {
            Text(
                text = SkillFlexStrings.translateServerText(track.title, language),
                style = MaterialTheme.typography.titleLarge,
                color = ForestInk,
            )
            if (!track.description.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = track.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted,
                )
            }
        }
        track.modules.forEach { module ->
            ModuleBlock(
                module = module,
                language = language,
                onOpenLesson = onOpenLesson,
            )
        }
    }
}

@Composable
private fun ModuleBlock(
    module: ModuleDto,
    language: AppLanguage,
    onOpenLesson: (lessonId: String) -> Unit,
) {
    GlassCard {
        Text(
            text = SkillFlexStrings.translateServerText(module.title, language),
            style = MaterialTheme.typography.titleMedium,
            color = ForestDeep,
        )
        if (!module.summary.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = module.summary,
                style = MaterialTheme.typography.bodySmall,
                color = SlateMuted,
            )
        }
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            module.lessons.forEach { lesson ->
                LessonRowItem(
                    lesson = lesson,
                    language = language,
                    onClick = { onOpenLesson(lesson.id) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LessonRowItem(
    lesson: LessonListItemDto,
    language: AppLanguage,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = EmeraldTintSurface.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, GlassBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lesson_card_${lesson.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.PlayCircleFilled,
                contentDescription = SkillFlexStrings.t("lessons.open", language),
                tint = EmeraldPrimary,
                modifier = Modifier.size(36.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = SkillFlexStrings.translateServerText(lesson.title, language),
                    style = MaterialTheme.typography.titleSmall,
                    color = ForestInk,
                )
                if (!lesson.summary.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = lesson.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (lesson.durationSeconds != null && lesson.durationSeconds > 0) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = null,
                                    tint = SlateMuted,
                                    modifier = Modifier.size(13.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = formatDuration(lesson.durationSeconds),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateMuted,
                                )
                            }
                        }
                    }
                    lesson.availableLanguages.forEach { code ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text(
                                text = AppLanguage.fromCode(code).shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = ForestDeep,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
