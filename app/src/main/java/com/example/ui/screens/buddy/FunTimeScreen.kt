package com.example.ui.screens.buddy

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.AppLanguage
import com.example.i18n.FunTimeContent
import com.example.i18n.LocalizedDrillQuestion
import com.example.i18n.SkillFlexStrings
import com.example.ui.BattleSummaryUiState
import com.example.ui.components.EmeraldPrimaryButton
import com.example.ui.components.GlassCard
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.BrandVioletDeep
import com.example.ui.theme.EmeraldTintSurface
import com.example.ui.theme.ForestInk
import com.example.ui.theme.FunOrange
import com.example.ui.theme.FunOrangeSoft
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.InfoTeal
import com.example.ui.theme.InfoTealSoft
import com.example.ui.theme.RecordRed
import com.example.ui.theme.RecordRedSoft
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft

private enum class DrillMode(
    val apiMode: String,
    val titleKey: String,
    val subtitleKey: String,
    val icon: ImageVector,
    val tint: Color,
    val bg: Color,
) {
    SPELLING(
        apiMode = "spelling",
        titleKey = "fun.mode_spelling_title",
        subtitleKey = "fun.mode_spelling_sub",
        icon = Icons.Filled.Spellcheck,
        tint = BrandViolet,
        bg = EmeraldTintSurface,
    ),
    SENTENCE(
        apiMode = "sentence",
        titleKey = "fun.mode_sentence_title",
        subtitleKey = "fun.mode_sentence_sub",
        icon = Icons.AutoMirrored.Filled.Chat,
        tint = InfoTeal,
        bg = InfoTealSoft,
    ),
    QUIZ(
        apiMode = "quiz",
        titleKey = "fun.mode_quiz_title",
        subtitleKey = "fun.mode_quiz_sub",
        icon = Icons.Filled.Psychology,
        tint = FunOrange,
        bg = FunOrangeSoft,
    ),
}

@Composable
fun FunTimeScreen(
    state: BattleSummaryUiState,
    language: AppLanguage,
    onLoadSummary: () -> Unit,
    onRecordAttempt: (mode: String, score: Int, total: Int, durationSeconds: Int) -> Unit,
    onBack: () -> Unit,
) {
    var activeMode by remember { mutableStateOf<DrillMode?>(null) }
    var questions by remember { mutableStateOf<List<LocalizedDrillQuestion>>(emptyList()) }
    var questionIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var startMillis by remember { mutableLongStateOf(0L) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onLoadSummary()
    }

    BackHandler(enabled = activeMode != null) {
        activeMode = null
    }

    fun startRound(mode: DrillMode) {
        val bank = when (mode) {
            DrillMode.SPELLING -> FunTimeContent.spellingBank
            DrillMode.SENTENCE -> FunTimeContent.sentenceBank
            DrillMode.QUIZ -> FunTimeContent.softSkillsBank
        }
        questions = bank.shuffled().take(6)
        questionIndex = 0
        selectedOption = null
        score = 0
        finished = false
        startMillis = System.currentTimeMillis()
        activeMode = mode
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
            item(key = "fun_nav") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = {
                            if (activeMode != null) activeMode = null else onBack()
                        },
                        modifier = Modifier.testTag("fun_time_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = ForestInk,
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = activeMode?.let { SkillFlexStrings.t(it.titleKey, language) }
                            ?: SkillFlexStrings.t("fun.title", language),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = ForestInk,
                    )
                }
            }

            val mode = activeMode
            if (mode == null) {
                item(key = "fun_intro") {
                    GlassCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(EmeraldTintSurface, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SportsEsports,
                                    contentDescription = null,
                                    tint = BrandViolet,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = SkillFlexStrings.t("fun.intro_title", language),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ForestInk,
                                )
                                Text(
                                    text = SkillFlexStrings.t("fun.intro_sub", language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateMuted,
                                )
                            }
                        }

                        val summary = state.summary
                        if (summary != null) {
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                StatChip(
                                    label = SkillFlexStrings.t("fun.stat_rounds", language),
                                    value = summary.rounds.toString(),
                                    modifier = Modifier.weight(1f),
                                )
                                StatChip(
                                    label = SkillFlexStrings.t("fun.stat_strong", language),
                                    value = summary.wins.toString(),
                                    modifier = Modifier.weight(1f),
                                )
                                StatChip(
                                    label = SkillFlexStrings.t("fun.stat_best", language),
                                    value = summary.best.toString(),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                DrillMode.entries.forEach { entry ->
                    item(key = "mode_${entry.apiMode}") {
                        GlassCard(
                            onClick = { startRound(entry) },
                            modifier = Modifier.testTag("fun_mode_${entry.apiMode}"),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(entry.bg),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = entry.icon,
                                        contentDescription = null,
                                        tint = entry.tint,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = SkillFlexStrings.t(entry.titleKey, language),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ForestInk,
                                    )
                                    Text(
                                        text = SkillFlexStrings.t(entry.subtitleKey, language),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateMuted,
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    color = EmeraldTintSurface,
                                    shape = RoundedCornerShape(999.dp),
                                ) {
                                    Text(
                                        text = SkillFlexStrings.t("fun.play_btn", language),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BrandVioletDeep,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (finished) {
                item(key = "fun_results") {
                    GlassCard {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .background(EmeraldTintSurface, RoundedCornerShape(20.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = null,
                                    tint = BrandViolet,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = SkillFlexStrings.t("fun.round_complete", language),
                                style = MaterialTheme.typography.headlineSmall,
                                color = ForestInk,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = SkillFlexStrings.format(
                                    "fun.you_scored",
                                    language,
                                    "score" to score.toString(),
                                    "total" to questions.size.toString(),
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = BrandViolet,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(18.dp))
                            EmeraldPrimaryButton(
                                text = SkillFlexStrings.t("fun.play_again", language),
                                onClick = { startRound(mode) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("fun_play_again_btn"),
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { activeMode = null },
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, GlassBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),
                            ) {
                                Text(
                                    text = SkillFlexStrings.t("fun.all_drills", language),
                                    color = BrandVioletDeep,
                                )
                            }
                        }
                    }
                }
            } else {
                val q = questions[questionIndex]
                val localizedOptions = q.options(language)
                item(key = "fun_question_$questionIndex") {
                    GlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = SkillFlexStrings.format(
                                    "fun.question_progress",
                                    language,
                                    "current" to (questionIndex + 1).toString(),
                                    "total" to questions.size.toString(),
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = BrandViolet,
                            )
                            Text(
                                text = SkillFlexStrings.format(
                                    "fun.score_label",
                                    language,
                                    "score" to score.toString(),
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = ForestInk,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (questionIndex + 1).toFloat() / questions.size.toFloat() },
                            color = BrandViolet,
                            trackColor = EmeraldTintSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp)),
                        )

                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = q.prompt.get(language),
                            style = MaterialTheme.typography.titleMedium,
                            color = ForestInk,
                        )

                        Spacer(Modifier.height(14.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            localizedOptions.forEachIndexed { idx, opt ->
                                val answered = selectedOption != null
                                val isChosen = selectedOption == idx
                                val isCorrect = idx == q.correctIndex

                                val bg = when {
                                    !answered -> Color.White
                                    isCorrect -> SuccessGreenSoft
                                    isChosen -> RecordRedSoft
                                    else -> Color.White.copy(alpha = 0.7f)
                                }
                                val border = when {
                                    !answered -> GlassBorder
                                    isCorrect -> SuccessGreen
                                    isChosen -> RecordRed
                                    else -> GlassBorder
                                }

                                Surface(
                                    onClick = {
                                        if (selectedOption == null) {
                                            selectedOption = idx
                                            if (idx == q.correctIndex) {
                                                score += 1
                                            }
                                        }
                                    },
                                    enabled = !answered,
                                    shape = RoundedCornerShape(16.dp),
                                    color = bg,
                                    border = BorderStroke(1.2.dp, border),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .testTag("fun_option_$idx"),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ForestInk,
                                            fontWeight = if (isChosen || (answered && isCorrect)) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Normal
                                            },
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (answered && isCorrect) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = SkillFlexStrings.t("fun.correct", language),
                                                tint = SuccessGreen,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        } else if (answered && isChosen) {
                                            Icon(
                                                imageVector = Icons.Filled.Cancel,
                                                contentDescription = SkillFlexStrings.t("fun.incorrect", language),
                                                tint = RecordRed,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (selectedOption != null) {
                            Spacer(Modifier.height(14.dp))
                            Surface(
                                color = EmeraldTintSurface,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = q.tip.get(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandVioletDeep,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            EmeraldPrimaryButton(
                                text = if (questionIndex + 1 < questions.size) {
                                    SkillFlexStrings.t("fun.next_btn", language)
                                } else {
                                    SkillFlexStrings.t("fun.see_score_btn", language)
                                },
                                onClick = {
                                    if (questionIndex + 1 < questions.size) {
                                        questionIndex += 1
                                        selectedOption = null
                                    } else {
                                        val durationSecs = ((System.currentTimeMillis() - startMillis) / 1000L)
                                            .toInt()
                                            .coerceAtLeast(1)
                                        finished = true
                                        onRecordAttempt(mode.apiMode, score, questions.size, durationSecs)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("fun_next_btn"),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = EmeraldTintSurface,
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = BrandVioletDeep,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SlateMuted,
            )
        }
    }
}
