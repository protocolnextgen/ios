package com.example.ui.components

import android.graphics.BlurMaskFilter
import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BrandAccent
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.BrandVioletDeep
import com.example.ui.theme.EmeraldCtaEnd
import com.example.ui.theme.EmeraldCtaStart
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceClayBottom
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.SlateMuted
import kotlin.math.roundToInt

/**
 * Reusable Skeuomorphic Liquid-Display Card.
 * Combines a translucent frosted/blurred ambient glass backdrop with directional
 * specular bevels and soft inner shadows to mimic a precision hardware liquid display.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    containerColor: Color = GlassSurface,
    accentGlowColor: Color = BrandViolet,
    borderColor: Color = Color.White.copy(alpha = 0.88f),
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val rimBrush = remember(borderColor, accentGlowColor) {
        Brush.linearGradient(
            colors = listOf(
                Color.White,
                borderColor,
                accentGlowColor.copy(alpha = 0.22f),
            ),
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = accentGlowColor.copy(alpha = 0.16f),
                spotColor = accentGlowColor.copy(alpha = 0.20f),
            )
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                },
            ),
        shape = shape,
        color = containerColor.copy(alpha = 0.78f),
        border = BorderStroke(1.2.dp, rimBrush),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape),
        ) {
            // Layer 1: Blurred hardware liquid-crystal color diffusion backdrop
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .then(
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Modifier.blur(
                                radius = 22.dp,
                                edgeTreatment = BlurredEdgeTreatment.Rectangle,
                            )
                        } else {
                            Modifier
                        },
                    )
                    .drawBehind {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    containerColor.copy(alpha = 0.92f),
                                    GlassSurfaceClayBottom.copy(alpha = 0.62f),
                                ),
                            ),
                        )
                        // Top-left luminous specular bloom
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.85f),
                                    Color.White.copy(alpha = 0f),
                                ),
                                center = Offset(size.width * 0.18f, size.height * 0.12f),
                                radius = size.maxDimension * 0.65f,
                            ),
                            radius = size.maxDimension * 0.65f,
                            center = Offset(size.width * 0.18f, size.height * 0.12f),
                        )
                        // Bottom-right liquid-glass chromatic diffusion
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    accentGlowColor.copy(alpha = 0.14f),
                                    accentGlowColor.copy(alpha = 0f),
                                ),
                                center = Offset(size.width * 0.88f, size.height * 0.92f),
                                radius = size.maxDimension * 0.58f,
                            ),
                            radius = size.maxDimension * 0.58f,
                            center = Offset(size.width * 0.88f, size.height * 0.92f),
                        )
                    },
            )

            // Layer 2: Foreground content + soft hardware inner shadows & top specular glass rim
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawWithContent {
                        drawContent()

                        val radiusPx = cornerRadius.toPx()
                        val cardPath = Path().apply {
                            addRoundRect(
                                RoundRect(
                                    rect = Rect(Offset.Zero, size),
                                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                                ),
                            )
                        }

                        clipPath(cardPath) {
                            // Soft top-edge glass highlight (liquid surface reflection)
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.52f),
                                        Color.White.copy(alpha = 0f),
                                    ),
                                    startY = 0f,
                                    endY = 14.dp.toPx().coerceAtMost(size.height * 0.35f),
                                ),
                            )

                            // Soft bottom-edge inner depth shadow
                            val bottomShadowHeight = 14.dp.toPx().coerceAtMost(size.height * 0.35f)
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        BrandVioletDeep.copy(alpha = 0.08f),
                                    ),
                                    startY = size.height - bottomShadowHeight,
                                    endY = size.height,
                                ),
                            )

                            // Perimeter recessed inner shadow (hardware bezel cavity)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                drawIntoCanvas { canvas ->
                                    val nativePaint = android.graphics.Paint().apply {
                                        isAntiAlias = true
                                        style = android.graphics.Paint.Style.STROKE
                                        strokeWidth = 8.dp.toPx()
                                        color = accentGlowColor.copy(alpha = 0.16f).toArgb()
                                        maskFilter = BlurMaskFilter(
                                            8.dp.toPx(),
                                            BlurMaskFilter.Blur.NORMAL,
                                        )
                                    }
                                    val insetOffset = 2.dp.toPx()
                                    val shadowPath = Path().apply {
                                        addRoundRect(
                                            RoundRect(
                                                rect = Rect(
                                                    left = -insetOffset,
                                                    top = insetOffset,
                                                    right = size.width + insetOffset,
                                                    bottom = size.height + insetOffset * 2f,
                                                ),
                                                cornerRadius = CornerRadius(radiusPx, radiusPx),
                                            ),
                                        )
                                    }
                                    canvas.nativeCanvas.drawPath(shadowPath.asAndroidPath(), nativePaint)

                                    // Crisp inner top-left white highlight ring
                                    val highlightPaint = android.graphics.Paint().apply {
                                        isAntiAlias = true
                                        style = android.graphics.Paint.Style.STROKE
                                        strokeWidth = 2.5.dp.toPx()
                                        color = Color.White.copy(alpha = 0.68f).toArgb()
                                        maskFilter = BlurMaskFilter(
                                            2.5.dp.toPx(),
                                            BlurMaskFilter.Blur.NORMAL,
                                        )
                                    }
                                    val highlightPath = Path().apply {
                                        addRoundRect(
                                            RoundRect(
                                                rect = Rect(
                                                    left = 0.5.dp.toPx(),
                                                    top = 0.5.dp.toPx(),
                                                    right = size.width + 2.dp.toPx(),
                                                    bottom = size.height + 2.dp.toPx(),
                                                ),
                                                cornerRadius = CornerRadius(radiusPx, radiusPx),
                                            ),
                                        )
                                    }
                                    canvas.nativeCanvas.drawPath(highlightPath.asAndroidPath(), highlightPaint)
                                }
                            } else {
                                // Clean API < 28 inner rim gradient shadow fallback
                                val sideFade = 10.dp.toPx().coerceAtMost(size.width * 0.12f)
                                drawRect(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            accentGlowColor.copy(alpha = 0.06f),
                                            Color.Transparent,
                                        ),
                                        startX = 0f,
                                        endX = sideFade,
                                    ),
                                )
                                drawRect(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            accentGlowColor.copy(alpha = 0.06f),
                                        ),
                                        startX = size.width - sideFade,
                                        endX = size.width,
                                    ),
                                )
                            }
                        }
                    }
                    .padding(contentPadding),
                content = content,
            )
        }
    }
}

data class LiquidNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val testTag: String,
)

/**
 * Custom Liquid-Flow Bottom Navigation Bar.
 * Uses asymmetric spring physics on leading vs trailing edges of the selection pill
 * so the indicator smoothly stretches, glides, and settles like a droplet across glass.
 */
@Composable
fun LiquidFlowBottomNavBar(
    tabs: List<LiquidNavTab>,
    selectedIndex: Int,
    onSelectTab: (LiquidNavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (tabs.isEmpty()) return
    val clampedIndex = selectedIndex.coerceIn(0, tabs.lastIndex)

    var lastIndex by remember { mutableIntStateOf(clampedIndex) }
    var movingRight by remember { mutableStateOf(true) }

    if (clampedIndex != lastIndex) {
        movingRight = clampedIndex > lastIndex
        lastIndex = clampedIndex
    }

    val fastSpec = remember {
        spring<Float>(dampingRatio = 0.72f, stiffness = 500f)
    }
    val slowSpec = remember {
        spring<Float>(dampingRatio = 0.78f, stiffness = 210f)
    }

    val leftEdge by animateFloatAsState(
        targetValue = clampedIndex.toFloat(),
        animationSpec = if (movingRight) slowSpec else fastSpec,
        label = "liquid_nav_left_edge",
    )
    val rightEdge by animateFloatAsState(
        targetValue = (clampedIndex + 1).toFloat(),
        animationSpec = if (movingRight) fastSpec else slowSpec,
        label = "liquid_nav_right_edge",
    )

    val dockShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    val density = LocalDensity.current

    Surface(
        color = GlassSurfaceStrong.copy(alpha = 0.92f),
        shape = dockShape,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(Color.White, BrandViolet.copy(alpha = 0.18f)),
            ),
        ),
        shadowElevation = 14.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.95f),
                            GlassSurfaceClayBottom.copy(alpha = 0.72f),
                        ),
                    ),
                )
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            ) {
                val totalWidthPx = with(density) { maxWidth.toPx() }
                val totalHeightPx = with(density) { maxHeight.toPx() }
                val tabWidthPx = totalWidthPx / tabs.size.toFloat()

                val safeLeft = minOf(leftEdge, rightEdge - 0.55f)
                val safeRight = maxOf(rightEdge, leftEdge + 0.55f)
                val stretchRatio = ((safeRight - safeLeft) - 1f).coerceIn(0f, 1.5f) / 1.5f

                // Conservation of liquid volume: pill narrows slightly vertically as it stretches
                val verticalMarginPx = with(density) { 2.dp.toPx() + (3.dp.toPx() * stretchRatio) }
                val horizontalPadPx = with(density) { 2.dp.toPx() }

                val pillLeftPx = safeLeft * tabWidthPx + horizontalPadPx
                val pillRightPx = safeRight * tabWidthPx - horizontalPadPx
                val pillWidthPx = (pillRightPx - pillLeftPx).coerceAtLeast(tabWidthPx * 0.65f)
                val pillHeightPx = (totalHeightPx - verticalMarginPx * 2f).coerceAtLeast(1f)

                val pillWidthDp = with(density) { pillWidthPx.toDp() }
                val pillHeightDp = with(density) { pillHeightPx.toDp() }
                val pillCornerDp = 18.dp

                // Flowing Liquid Indicator Pill
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = pillLeftPx.roundToInt(),
                                y = verticalMarginPx.roundToInt(),
                            )
                        }
                        .width(pillWidthDp)
                        .height(pillHeightDp)
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(pillCornerDp),
                            ambientColor = BrandViolet.copy(alpha = 0.40f),
                            spotColor = BrandViolet.copy(alpha = 0.42f),
                        )
                        .clip(RoundedCornerShape(pillCornerDp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(EmeraldCtaStart, BrandViolet, EmeraldCtaEnd),
                            ),
                        )
                        .drawBehind {
                            // Top-edge specular gloss inside the liquid droplet
                            val glossRadius = pillCornerDp.toPx()
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.44f),
                                        Color.White.copy(alpha = 0.0f),
                                    ),
                                    startY = 0f,
                                    endY = size.height * 0.52f,
                                ),
                                cornerRadius = CornerRadius(glossRadius, glossRadius),
                            )
                            // Subtle bright outer highlight rim along the liquid pill
                            drawRoundRect(
                                color = BrandAccent.copy(alpha = 0.45f),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
                                size = Size(size.width, size.height),
                                cornerRadius = CornerRadius(glossRadius, glossRadius),
                            )
                        },
                )

                // Foreground Tab Items
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    tabs.forEachIndexed { idx, tab ->
                        val selected = idx == clampedIndex
                        val iconScale by animateFloatAsState(
                            targetValue = if (selected) 1.12f else 1f,
                            animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
                            label = "tab_icon_scale_$idx",
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { onSelectTab(tab) },
                                )
                                .testTag(tab.testTag),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(horizontal = 4.dp),
                            ) {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.icon,
                                    contentDescription = tab.label,
                                    tint = if (selected) Color.White else SlateMuted,
                                    modifier = Modifier
                                        .size(21.dp)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        },
                                )
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Color.White else SlateMuted,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
