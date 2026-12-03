package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.i18n.AppLanguage
import com.example.i18n.SkillFlexStrings
import com.example.ui.AuthUiState
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LiquidGlowViolet
import com.example.ui.theme.SlateMuted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SplashSkyTop = Color(0xFFE5D2FB)
private val SplashSkyBottom = Color(0xFFECDEFD)
private val WaveSheetTop = Color(0xFFF6F1FE)
private val WaveSheetBottom = Color(0xFFEDE2FC)
private val SplashHeadlinePlum = Color(0xFF2B0D48)

@Composable
fun BrandLaunchSplashScreen(
    authState: AuthUiState,
    language: AppLanguage,
    onGetStarted: () -> Unit,
    onAutoContinueSignedIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var minAnimDone by remember { mutableStateOf(false) }
    var showWordmark by remember { mutableStateOf(false) }
    var showWaveContent by remember { mutableStateOf(false) }

    val owlScale = remember { Animatable(0.72f) }
    val owlOffsetY = remember { Animatable(24f) }
    val owlAlpha = remember { Animatable(0f) }
    val glowEnter = remember { Animatable(0.45f) }
    val waveSlide = remember { Animatable(32f) }
    val waveAlpha = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "launch_idle")
    val idleBobDp by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "owl_idle_bob",
    )
    val glowBreath by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow_breath",
    )

    LaunchedEffect(Unit) {
        launch {
            owlAlpha.animateTo(1f, animationSpec = tween(durationMillis = 360))
        }
        launch {
            owlScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow,
                ),
            )
        }
        launch {
            owlOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow,
                ),
            )
        }
        launch {
            glowEnter.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            )
        }
        launch {
            delay(160L)
            launch { waveAlpha.animateTo(1f, tween(durationMillis = 420)) }
            launch {
                waveSlide.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
                )
            }
            showWaveContent = true
        }
        delay(220L)
        showWordmark = true
        delay(1220L)
        minAnimDone = true
    }

    LaunchedEffect(minAnimDone, authState) {
        if (minAnimDone && authState is AuthUiState.SignedIn) {
            delay(220L)
            onAutoContinueSignedIn()
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SplashSkyTop, SplashSkyBottom),
                ),
            )
            .testTag("brand_launch_splash"),
    ) {
        val compactHeight = maxHeight < 640.dp
        val owlSize = when {
            compactHeight -> 128.dp
            maxWidth >= 600.dp -> 210.dp
            else -> 178.dp
        }
        val wordmarkWidth = when {
            compactHeight -> 210.dp
            maxWidth >= 600.dp -> 300.dp
            else -> 260.dp
        }
        val topSectionWeight = if (compactHeight) 0.50f else 0.57f
        val bottomSectionWeight = 1f - topSectionWeight

        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            // Top lavender sky with animated owl, soft glow, and 3D wordmark
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(topSectionWeight)
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    val effectiveFloatDp = owlOffsetY.value + if (minAnimDone) idleBobDp else 0f
                    val shadowScale = (1f - (effectiveFloatDp.coerceIn(-12f, 24f) / 80f)).coerceIn(0.75f, 1.08f)

                    Box(
                        modifier = Modifier
                            .size(owlSize)
                            .drawBehind {
                                val radius = size.minDimension * 0.68f * glowEnter.value * glowBreath
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.72f * glowEnter.value),
                                            LiquidGlowViolet.copy(alpha = 0.28f * glowEnter.value),
                                            Color.Transparent,
                                        ),
                                        center = center,
                                        radius = radius.coerceAtLeast(1f),
                                    ),
                                    center = center,
                                    radius = radius.coerceAtLeast(1f),
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        // Subtle ground shadow beneath the floating owl
                        Canvas(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .offset(y = (-6).dp)
                                .size(width = owlSize * 0.56f * shadowScale, height = 14.dp)
                                .alpha(owlAlpha.value * 0.24f),
                        ) {
                            drawOval(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF53279E),
                                        Color.Transparent,
                                    ),
                                    center = center,
                                    radius = size.width * 0.52f,
                                ),
                            )
                        }

                        Image(
                            painter = painterResource(id = R.drawable.brand_logo_owl),
                            contentDescription = stringResource(id = R.string.cd_owl_mascot),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = owlScale.value
                                    scaleY = owlScale.value
                                    translationY = effectiveFloatDp.dp.toPx()
                                    alpha = owlAlpha.value
                                },
                        )
                    }

                    Spacer(modifier = Modifier.height(if (compactHeight) 6.dp else 10.dp))

                    AnimatedVisibility(
                        visible = showWordmark,
                        enter = fadeIn(animationSpec = tween(durationMillis = 420)) +
                            slideInVertically(
                                initialOffsetY = { it / 3 },
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow,
                                ),
                            ),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.brand_logo_wordmark),
                            contentDescription = stringResource(id = R.string.cd_brand_logo),
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier
                                .width(wordmarkWidth)
                                .testTag("launch_wordmark_image"),
                        )
                    }
                }
            }

            // Bottom organic curved wave welcome sheet
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(bottomSectionWeight)
                    .graphicsLayer {
                        translationY = waveSlide.value.dp.toPx()
                        alpha = waveAlpha.value
                    },
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val waveAmp = (h * 0.115f).coerceIn(24f, 68f)

                    val wavePath = Path().apply {
                        moveTo(0f, waveAmp * 1.15f)
                        cubicTo(
                            w * 0.18f, waveAmp * 0.15f,
                            w * 0.34f, waveAmp * 1.05f,
                            w * 0.54f, waveAmp * 0.62f,
                        )
                        cubicTo(
                            w * 0.72f, waveAmp * 0.20f,
                            w * 0.86f, 0f,
                            w, waveAmp * 0.68f,
                        )
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }

                    drawPath(
                        path = wavePath,
                        brush = Brush.verticalGradient(
                            colors = listOf(WaveSheetTop, WaveSheetBottom),
                            startY = 0f,
                            endY = h,
                        ),
                    )

                    val crestStrokePath = Path().apply {
                        moveTo(0f, waveAmp * 1.15f)
                        cubicTo(
                            w * 0.18f, waveAmp * 0.15f,
                            w * 0.34f, waveAmp * 1.05f,
                            w * 0.54f, waveAmp * 0.62f,
                        )
                        cubicTo(
                            w * 0.72f, waveAmp * 0.20f,
                            w * 0.86f, 0f,
                            w, waveAmp * 0.68f,
                        )
                    }
                    drawPath(
                        path = crestStrokePath,
                        color = Color.White.copy(alpha = 0.72f),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .padding(
                            start = 28.dp,
                            end = 28.dp,
                            top = if (compactHeight) 36.dp else 54.dp,
                            bottom = if (compactHeight) 18.dp else 28.dp,
                        ),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        AnimatedVisibility(
                            visible = showWaveContent,
                            enter = fadeIn(animationSpec = tween(durationMillis = 420)) +
                                slideInVertically(
                                    initialOffsetY = { it / 5 },
                                    animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
                                ),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(if (compactHeight) 8.dp else 12.dp),
                            ) {
                                Text(
                                    text = SkillFlexStrings.t("home.close_title", language),
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = if (compactHeight) 28.sp else 35.sp,
                                    lineHeight = if (compactHeight) 33.sp else 41.sp,
                                    letterSpacing = (-0.9).sp,
                                    color = SplashHeadlinePlum,
                                )
                                Text(
                                    text = SkillFlexStrings.t("launch.subtitle", language),
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = if (compactHeight) 15.sp else 17.sp,
                                        lineHeight = if (compactHeight) 21.sp else 24.sp,
                                        fontWeight = FontWeight.Medium,
                                    ),
                                    color = SlateMuted,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            val showGetStartedCta = minAnimDone && authState is AuthUiState.SignedOut
                            AnimatedContent(
                                targetState = showGetStartedCta,
                                transitionSpec = {
                                    (fadeIn(animationSpec = tween(durationMillis = 320)) +
                                        slideInVertically(
                                            initialOffsetY = { it / 4 },
                                            animationSpec = tween(durationMillis = 320),
                                        )) togetherWith fadeOut(
                                        animationSpec = tween(durationMillis = 200),
                                    )
                                },
                                label = "launch_cta_transition",
                            ) { readyForCta ->
                                if (readyForCta) {
                                    EmeraldPrimaryButton(
                                        text = SkillFlexStrings.t("launch.get_started", language),
                                        onClick = onGetStarted,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("launch_get_started_button"),
                                    )
                                } else {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                    ) {
                                        LinearProgressIndicator(
                                            color = BrandViolet,
                                            trackColor = BrandViolet.copy(alpha = 0.16f),
                                            modifier = Modifier
                                                .width(128.dp)
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(999.dp)),
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = SkillFlexStrings.t("launch.opening_workspace", language),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SlateMuted,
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
    }
}
