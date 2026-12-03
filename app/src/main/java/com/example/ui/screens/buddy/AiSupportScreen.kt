package com.example.ui.screens.buddy

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.SupportMessageDto
import com.example.i18n.AppLanguage
import com.example.i18n.SkillFlexStrings
import com.example.ui.SupportChatUiState
import com.example.ui.components.ErrorBanner
import com.example.ui.components.GlassCard
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.BrandVioletDeep
import com.example.ui.theme.EmeraldCtaEnd
import com.example.ui.theme.EmeraldCtaStart
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldTintSurface
import com.example.ui.theme.ForestInk
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.LavenderSurface
import com.example.ui.theme.SlateMuted

private val StarterPromptKeys = listOf(
    "support.prompt1",
    "support.prompt2",
    "support.prompt3",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiSupportPopup(
    visible: Boolean,
    state: SupportChatUiState,
    language: AppLanguage,
    onLoadHistory: () -> Unit,
    onSendMessage: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler(enabled = visible, onBack = onDismiss)

    var draft by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(visible) {
        if (visible) {
            onLoadHistory()
        }
    }

    LaunchedEffect(visible, state.messages.size, state.pendingUserMessage) {
        if (visible) {
            val count = state.messages.size + if (state.pendingUserMessage != null) 1 else 0
            if (count > 0) {
                listState.animateScrollToItem(count)
            }
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(durationMillis = 180)),
        exit = fadeOut(tween(durationMillis = 150)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF140D26).copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 16.dp)
                .testTag("ai_support_popup"),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(durationMillis = 180)) + scaleIn(
                    initialScale = 0.93f,
                    animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f),
                ),
                exit = fadeOut(tween(durationMillis = 140)) + scaleOut(
                    targetScale = 0.93f,
                    animationSpec = tween(durationMillis = 140),
                ),
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = GlassSurfaceStrong,
                    border = BorderStroke(1.2.dp, Color.White),
                    shadowElevation = 24.dp,
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .fillMaxHeight(0.86f)
                        .heightIn(max = 680.dp)
                        .shadow(
                            elevation = 24.dp,
                            shape = RoundedCornerShape(28.dp),
                            ambientColor = BrandViolet.copy(alpha = 0.25f),
                            spotColor = BrandViolet.copy(alpha = 0.25f),
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.White, LavenderSurface.copy(alpha = 0.72f)),
                                ),
                            ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldTintSurface)
                                    .border(1.dp, GlassBorder, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_study_buddy_owl),
                                    contentDescription = null,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = SkillFlexStrings.t("mascot.ai_support", language),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ForestInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = SkillFlexStrings.t("support.subtitle", language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("ai_support_close_button"),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldTintSurface)
                                        .border(1.dp, GlassBorder, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = SkillFlexStrings.t("mascot.close", language),
                                        tint = ForestInk,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = GlassBorder)

                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            item(key = "support_welcome") {
                                GlassCard(contentPadding = PaddingValues(14.dp)) {
                                    Text(
                                        text = SkillFlexStrings.t("support.welcome", language),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateMuted,
                                    )
                                    if (state.messages.isEmpty()) {
                                        Spacer(Modifier.height(10.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            StarterPromptKeys.forEach { key ->
                                                val prompt = SkillFlexStrings.t(key, language)
                                                Surface(
                                                    shape = RoundedCornerShape(999.dp),
                                                    color = EmeraldTintSurface,
                                                    border = BorderStroke(1.dp, GlassBorder),
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(999.dp))
                                                        .clickable(enabled = !state.isSending) {
                                                            onSendMessage(prompt)
                                                        },
                                                ) {
                                                    Text(
                                                        text = prompt,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = BrandVioletDeep,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (state.isLoading && state.messages.isEmpty()) {
                                item(key = "support_loading") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 16.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp,
                                            color = EmeraldPrimary,
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(SkillFlexStrings.t("support.loading", language), color = SlateMuted)
                                    }
                                }
                            }

                            items(state.messages, key = { it.id }) { msg ->
                                ChatBubble(msg = msg)
                            }

                            if (state.pendingUserMessage != null) {
                                item(key = "pending_user_msg") {
                                    ChatBubble(
                                        msg = SupportMessageDto(
                                            id = "pending",
                                            sender = "user",
                                            body = state.pendingUserMessage,
                                            at = "",
                                        ),
                                    )
                                }
                                item(key = "typing_indicator") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Start,
                                    ) {
                                        Surface(
                                            color = GlassSurfaceStrong,
                                            shape = RoundedCornerShape(18.dp),
                                            border = BorderStroke(1.dp, GlassBorder),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(14.dp),
                                                    strokeWidth = 2.dp,
                                                    color = BrandViolet,
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    text = SkillFlexStrings.t("support.thinking", language),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = SlateMuted,
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (state.error != null) {
                                item(key = "support_error") {
                                    ErrorBanner(message = state.error)
                                }
                            }
                        }

                        HorizontalDivider(color = GlassBorder)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(alpha = 0.85f))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = draft,
                                onValueChange = { draft = it.take(2000) },
                                placeholder = { Text(SkillFlexStrings.t("support.input_hint", language)) },
                                singleLine = false,
                                maxLines = 3,
                                shape = RoundedCornerShape(22.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BrandViolet,
                                    unfocusedBorderColor = GlassBorder,
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ai_support_input"),
                            )

                            val canSend = draft.trim().isNotEmpty() && !state.isSending
                            Surface(
                                onClick = {
                                    val toSend = draft.trim()
                                    if (toSend.isNotEmpty()) {
                                        draft = ""
                                        onSendMessage(toSend)
                                    }
                                },
                                enabled = canSend,
                                shape = CircleShape,
                                color = Color.Transparent,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("ai_support_send_btn"),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(
                                            Brush.verticalGradient(
                                                if (canSend) {
                                                    listOf(EmeraldCtaStart, EmeraldCtaEnd)
                                                } else {
                                                    listOf(
                                                        EmeraldCtaStart.copy(alpha = 0.4f),
                                                        EmeraldCtaEnd.copy(alpha = 0.4f),
                                                    )
                                                },
                                            ),
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = SkillFlexStrings.t("support.send", language),
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp),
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

@Composable
private fun ChatBubble(msg: SupportMessageDto) {
    val isUser = msg.sender == "user" || msg.sender == "student"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp,
            ),
            color = if (isUser) BrandViolet else Color.White,
            border = if (isUser) null else BorderStroke(1.dp, GlassBorder),
            shadowElevation = 2.dp,
            modifier = Modifier.widthIn(max = 290.dp),
        ) {
            Text(
                text = msg.body,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isUser) Color.White else ForestInk,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }
    }
}
