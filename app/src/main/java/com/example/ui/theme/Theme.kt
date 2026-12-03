package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

private val SkillFlexLightColorScheme = lightColorScheme(
    primary = BrandViolet,
    onPrimary = Color.White,
    primaryContainer = EmeraldTintSurface,
    onPrimaryContainer = BrandVioletDeep,
    secondary = BrandAccent,
    onSecondary = Color.White,
    secondaryContainer = LavenderSurface,
    onSecondaryContainer = LavenderDeep,
    tertiary = SuccessGreen,
    onTertiary = Color.White,
    tertiaryContainer = SuccessGreenSoft,
    onTertiaryContainer = SuccessGreen,
    background = MintWashMid,
    onBackground = ForestInk,
    surface = GlassSurfaceStrong,
    onSurface = ForestInk,
    surfaceVariant = LavenderSurface,
    onSurfaceVariant = SlateMuted,
    outline = GlassBorder,
    outlineVariant = Color(0xFFDED3F5),
    error = RecordRed,
    onError = Color.White,
    errorContainer = RecordRedSoft,
    onErrorContainer = RecordRed,
)

private val SkillFlexShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun SkillFlexTheme(
    content: @Composable () -> Unit,
) {
    val currentDensity = LocalDensity.current
    val staticFontDensity = Density(
        density = currentDensity.density,
        fontScale = 1.0f,
    )
    CompositionLocalProvider(LocalDensity provides staticFontDensity) {
        MaterialTheme(
            colorScheme = SkillFlexLightColorScheme,
            typography = SkillFlexTypography,
            shapes = SkillFlexShapes,
            content = content,
        )
    }
}
