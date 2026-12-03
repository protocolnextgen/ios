package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.AppLanguage
import com.example.i18n.SkillFlexStrings
import com.example.ui.theme.BrandAccent
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.BrandVioletDeep
import com.example.ui.theme.EmeraldTintSurface
import com.example.ui.theme.ForestInk
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.LavenderSurface
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SuccessGreen
import kotlin.math.roundToInt

@Composable
fun StudyBuddyOverlay(
    currentRoute: String?,
    isSignedIn: Boolean,
    language: AppLanguage,
    owlPosition: Pair<Float, Float>,
    onMoveOwl: (Float, Float) -> Unit,
    onOpenFunTime: (() -> Unit)? = null,
    onOpenAiSupport: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var open by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }
    var tipIndex by remember(currentRoute) { mutableIntStateOf(0) }
    var hopTrigger by remember { mutableIntStateOf(0) }
    var popoverHeightPx by remember { mutableIntStateOf(0) }

    var fractionX by remember { mutableFloatStateOf(owlPosition.first) }
    var fractionY by remember { mutableFloatStateOf(owlPosition.second) }

    LaunchedEffect(owlPosition) {
        if (!isDragging) {
            fractionX = owlPosition.first
            fractionY = owlPosition.second
        }
    }

    val tips = remember(currentRoute, isSignedIn, language) {
        when {
            !isSignedIn -> listOf(
                SkillFlexStrings.t("mascot.signed_out", language),
                SkillFlexStrings.t("mascot.signed_out_tip3", language),
            )
            currentRoute == "lessons" -> listOf(
                SkillFlexStrings.t("mascot.lessons_line", language),
                SkillFlexStrings.t("mascot.lessons_tip2", language),
                SkillFlexStrings.t("mascot.lessons_tip3", language),
            )
            currentRoute == "live" -> listOf(
                SkillFlexStrings.t("mascot.live_line", language),
                SkillFlexStrings.t("mascot.live_tip2", language),
                SkillFlexStrings.t("mascot.live_tip3", language),
            )
            currentRoute == "feedback" -> listOf(
                SkillFlexStrings.t("mascot.feedback_line", language),
                SkillFlexStrings.t("mascot.feedback_tip2", language),
                SkillFlexStrings.t("mascot.feedback_tip3", language),
            )
            currentRoute == "plan" -> listOf(
                SkillFlexStrings.t("mascot.plan_line", language),
                SkillFlexStrings.t("mascot.plan_tip2", language),
                SkillFlexStrings.t("mascot.plan_tip3", language),
            )
            else -> listOf(
                SkillFlexStrings.t("mascot.home_line", language),
                SkillFlexStrings.t("mascot.home_tip2", language),
                SkillFlexStrings.t("mascot.home_tip3", language),
            )
        }
    }
    val currentTip = tips[tipIndex % tips.size]

    val infiniteTransition = rememberInfiniteTransition(label = "owl_idle")
    val bobDp by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "owl_bob",
    )

    val scale by animateFloatAsState(
        targetValue = when {
            isDragging -> 1.12f
            hopTrigger % 2 == 1 -> 1.07f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "owl_scale",
    )

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
    ) {
        val density = LocalDensity.current
        val orbSize = 66.dp
        val marginH = 14.dp
        val marginV = 12.dp

        val maxWidthPx = with(density) { maxWidth.toPx() }
        val maxHeightPx = with(density) { maxHeight.toPx() }
        val orbSizePx = with(density) { orbSize.toPx() }
        val marginHPx = with(density) { marginH.toPx() }
        val marginVPx = with(density) { marginV.toPx() }

        val minX = marginHPx
        val maxX = (maxWidthPx - orbSizePx - marginHPx).coerceAtLeast(minX)
        val minY = marginVPx
        val maxY = (maxHeightPx - orbSizePx - marginVPx).coerceAtLeast(minY)

        val orbX = minX + (maxX - minX) * fractionX.coerceIn(0f, 1f)
        val orbY = minY + (maxY - minY) * fractionY.coerceIn(0f, 1f)

        val cardMaxWidth = 314.dp
        val effectiveCardWidth = minOf(cardMaxWidth, maxWidth - marginH * 2)
        val cardWidthPx = with(density) { effectiveCardWidth.toPx() }
        val gapPx = with(density) { 10.dp.toPx() }

        val showBelow = fractionY < 0.42f
        val popoverX = (orbX + orbSizePx - cardWidthPx).coerceIn(
            marginHPx,
            (maxWidthPx - cardWidthPx - marginHPx).coerceAtLeast(marginHPx),
        )
        val estimatedPopoverH = if (popoverHeightPx > 0) popoverHeightPx.toFloat() else with(density) { 270.dp.toPx() }
        val popoverY = if (showBelow) {
            (orbY + orbSizePx + gapPx).coerceAtMost((maxHeightPx - estimatedPopoverH - marginVPx).coerceAtLeast(minY))
        } else {
            (orbY - estimatedPopoverH - gapPx).coerceAtLeast(minY)
        }

        val originX = ((orbX + orbSizePx / 2f - popoverX) / cardWidthPx.coerceAtLeast(1f)).coerceIn(0.1f, 0.9f)
        val originY = if (showBelow) 0f else 1f

        AnimatedVisibility(
            visible = open,
            enter = fadeIn() + scaleIn(
                initialScale = 0.88f,
                transformOrigin = TransformOrigin(originX, originY),
            ),
            exit = fadeOut() + scaleOut(
                targetScale = 0.88f,
                transformOrigin = TransformOrigin(originX, originY),
            ),
            modifier = Modifier.offset {
                IntOffset(popoverX.roundToInt(), popoverY.roundToInt())
            },
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = GlassSurfaceStrong,
                border = BorderStroke(1.2.dp, Color.White),
                modifier = Modifier
                    .width(effectiveCardWidth)
                    .onSizeChanged { popoverHeightPx = it.height }
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(26.dp),
                        ambientColor = BrandViolet.copy(alpha = 0.25f),
                        spotColor = BrandViolet.copy(alpha = 0.25f),
                    )
                    .testTag("study_buddy_popover"),
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.White, LavenderSurface),
                            ),
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = EmeraldTintSurface,
                                border = BorderStroke(1.dp, GlassBorder),
                            ) {
                                Text(
                                    text = SkillFlexStrings.t("mascot.study_buddy", language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandVioletDeep,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(SuccessGreen, CircleShape),
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = SkillFlexStrings.t("mascot.online", language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandViolet,
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (fractionX < 0.96f || fractionY < 0.96f) {
                                Surface(
                                    shape = CircleShape,
                                    color = EmeraldTintSurface,
                                    modifier = Modifier.size(30.dp),
                                ) {
                                    IconButton(
                                        onClick = {
                                            fractionX = 1f
                                            fractionY = 1f
                                            onMoveOwl(1f, 1f)
                                        },
                                        modifier = Modifier.testTag("study_buddy_reset_pos_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.RestartAlt,
                                            contentDescription = SkillFlexStrings.t("mascot.reset_pos", language),
                                            tint = BrandViolet,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = EmeraldTintSurface,
                                modifier = Modifier.size(30.dp),
                            ) {
                                IconButton(
                                    onClick = { open = false },
                                    modifier = Modifier.testTag("study_buddy_close_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = SkillFlexStrings.t("mascot.close", language),
                                        tint = SlateMuted,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Interactive Owl speech bubble — tap to cycle tips
                    Surface(
                        onClick = {
                            tipIndex = (tipIndex + 1) % tips.size
                            hopTrigger += 1
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = EmeraldTintSurface.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("study_buddy_tip_bubble"),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Image(
                                    painter = painterResource(R.drawable.ic_study_buddy_owl),
                                    contentDescription = null,
                                    modifier = Modifier.size(34.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = currentTip,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ForestInk,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.OpenWith,
                                        contentDescription = null,
                                        tint = SlateMuted,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = SkillFlexStrings.t("mascot.drag_hint", language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SlateMuted,
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = BrandViolet,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = SkillFlexStrings.format(
                                            "mascot.next_tip",
                                            language,
                                            "current" to ((tipIndex % tips.size) + 1).toString(),
                                            "total" to tips.size.toString(),
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandVioletDeep,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }

                    if (isSignedIn) {
                        if (onOpenFunTime != null) {
                            BuddyMenuRow(
                                icon = Icons.Filled.SportsEsports,
                                title = SkillFlexStrings.t("mascot.fun_time", language),
                                subtitle = SkillFlexStrings.t("mascot.fun_time_desc", language),
                                onClick = {
                                    open = false
                                    onOpenFunTime()
                                },
                                modifier = Modifier.testTag("study_buddy_fun_time"),
                            )
                        }

                        if (onOpenAiSupport != null) {
                            BuddyMenuRow(
                                icon = Icons.Filled.SupportAgent,
                                title = SkillFlexStrings.t("mascot.ai_support", language),
                                subtitle = SkillFlexStrings.t("mascot.ai_support_desc", language),
                                onClick = {
                                    open = false
                                    onOpenAiSupport()
                                },
                                modifier = Modifier.testTag("study_buddy_ai_support"),
                            )
                        }
                    }
                }
            }
        }

        // Moveable & Interactive Owl Mascot Orb
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        orbX.roundToInt(),
                        (orbY + if (isDragging) 0f else with(density) { bobDp.dp.toPx() }).roundToInt(),
                    )
                }
                .size(orbSize)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .pointerInput(maxX, maxY, minX, minY) {
                    detectDragGestures(
                        onDragStart = {
                            isDragging = true
                        },
                        onDragEnd = {
                            isDragging = false
                            onMoveOwl(fractionX, fractionY)
                        },
                        onDragCancel = {
                            isDragging = false
                            onMoveOwl(fractionX, fractionY)
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val spanX = (maxX - minX).coerceAtLeast(1f)
                            val spanY = (maxY - minY).coerceAtLeast(1f)
                            val nextX = (minX + spanX * fractionX + dragAmount.x).coerceIn(minX, maxX)
                            val nextY = (minY + spanY * fractionY + dragAmount.y).coerceIn(minY, maxY)
                            fractionX = (nextX - minX) / spanX
                            fractionY = (nextY - minY) / spanY
                        },
                    )
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = {
                            hopTrigger += 1
                            open = !open
                        },
                    )
                }
                .testTag("study_buddy_owl_fab"),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = CircleShape,
                color = GlassSurfaceStrong,
                border = BorderStroke(
                    width = if (isDragging) 2.5.dp else 2.dp,
                    color = if (isDragging) BrandAccent else Color.White,
                ),
                modifier = Modifier
                    .size(62.dp)
                    .shadow(
                        elevation = if (isDragging) 16.dp else 10.dp,
                        shape = CircleShape,
                        ambientColor = BrandViolet.copy(alpha = 0.35f),
                        spotColor = BrandViolet.copy(alpha = 0.35f),
                    ),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color.White, EmeraldTintSurface),
                            ),
                        )
                        .padding(6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_study_buddy_owl),
                        contentDescription = SkillFlexStrings.t("mascot.study_buddy", language),
                        modifier = Modifier.size(48.dp),
                    )
                }
            }
            // Online status indicator on bottom-right rim of the owl orb
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 3.dp, bottom = 3.dp)
                    .size(13.dp)
                    .background(if (isDragging) SuccessGreen else BrandAccent, CircleShape)
                    .border(2.dp, Color.White, CircleShape),
            )
        }
    }
}

@Composable
private fun BuddyMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, GlassBorder),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(EmeraldTintSurface),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = BrandViolet,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = ForestInk,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = BrandViolet,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
