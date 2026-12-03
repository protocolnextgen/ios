package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.AppLanguage
import com.example.i18n.SkillFlexStrings
import com.example.ui.theme.BrandAccent
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.BrandVioletDeep
import com.example.ui.theme.EmeraldCtaEnd
import com.example.ui.theme.EmeraldCtaStart
import com.example.ui.theme.EmeraldTintSurface
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestInk
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassInnerRim
import com.example.ui.theme.GlassSpecularHighlight
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceClayBottom
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.InfoTeal
import com.example.ui.theme.InfoTealSoft
import com.example.ui.theme.LiquidGlowSoft
import com.example.ui.theme.MintWashBottom
import com.example.ui.theme.MintWashMid
import com.example.ui.theme.MintWashTop
import com.example.ui.theme.RecordRed
import com.example.ui.theme.RecordRedSoft
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft
import com.example.ui.theme.WarnAmber
import com.example.ui.theme.WarnAmberSoft

fun formatDuration(seconds: Int?): String {
    val total = (seconds ?: 0).coerceAtLeast(0)
    val mins = total / 60
    val secs = total % 60
    return "$mins:${secs.toString().padStart(2, '0')}"
}

fun formatIsoDateShort(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    return iso.take(10)
}

@Composable
fun MintBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MintWashTop, MintWashMid, MintWashBottom),
                ),
            )
            .drawWithContent {
                // iOS 26 Liquid ambient radial blooms
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.65f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.18f, size.height * 0.08f),
                        radius = size.width * 0.65f,
                    ),
                    center = Offset(size.width * 0.18f, size.height * 0.08f),
                    radius = size.width * 0.65f,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            LiquidGlowSoft.copy(alpha = 0.22f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.88f, size.height * 0.28f),
                        radius = size.width * 0.55f,
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.28f),
                    radius = size.width * 0.55f,
                )
                drawContent()
            },
    ) {
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    containerColor: Color = GlassSurface,
    borderColor: Color = GlassSpecularHighlight.copy(alpha = 0.92f),
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    LiquidGlassCard(
        modifier = modifier,
        containerColor = containerColor,
        borderColor = borderColor,
        contentPadding = contentPadding,
        onClick = onClick,
        content = content,
    )
}

@Composable
fun SkillFlexWordmark(
    modifier: Modifier = Modifier,
    large: Boolean = false,
) {
    val textStyle = if (large) {
        MaterialTheme.typography.headlineLarge
    } else {
        MaterialTheme.typography.titleMedium
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "Skill",
            style = textStyle,
            fontWeight = FontWeight.ExtraBold,
            color = ForestInk,
            maxLines = 1,
            softWrap = false,
        )
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = GlassSurfaceStrong,
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White, GlassBorder),
                ),
            ),
            shadowElevation = 3.dp,
        ) {
            Text(
                text = "Flex",
                style = textStyle,
                fontWeight = FontWeight.ExtraBold,
                color = BrandViolet,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.White, EmeraldTintSurface.copy(alpha = 0.45f)),
                        ),
                    )
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
fun EmeraldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    busy: Boolean = false,
    icon: ImageVector? = null,
) {
    val shape = RoundedCornerShape(999.dp)
    val active = enabled && !busy
    val gradient = Brush.verticalGradient(
        colors = if (active) {
            listOf(
                Color(0xFFA078FF),
                EmeraldCtaStart,
                EmeraldCtaEnd,
                Color(0xFF5628C0),
            )
        } else {
            listOf(
                EmeraldCtaStart.copy(alpha = 0.45f),
                EmeraldCtaEnd.copy(alpha = 0.45f),
            )
        },
    )
    Button(
        onClick = onClick,
        enabled = active,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContentColor = Color.White.copy(alpha = 0.85f),
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .heightIn(min = 50.dp)
            .shadow(
                elevation = if (active) 9.dp else 0.dp,
                shape = shape,
                ambientColor = BrandViolet.copy(alpha = 0.42f),
                spotColor = BrandVioletDeep.copy(alpha = 0.45f),
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .background(gradient, shape)
                .border(
                    width = 1.2.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (active) 0.65f else 0.25f),
                            Color.White.copy(alpha = 0.10f),
                            BrandVioletDeep.copy(alpha = 0.45f),
                        ),
                    ),
                    shape = shape,
                )
                .drawWithContent {
                    // iOS liquid top gloss reflection
                    if (active) {
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.28f),
                                    Color.Transparent,
                                ),
                                startY = 0f,
                                endY = size.height * 0.48f,
                            ),
                            topLeft = Offset(6.dp.toPx(), 2.dp.toPx()),
                            size = Size(
                                (size.width - 12.dp.toPx()).coerceAtLeast(0f),
                                size.height * 0.46f,
                            ),
                            cornerRadius = CornerRadius(size.height, size.height),
                        )
                    }
                    drawContent()
                }
                .padding(horizontal = 18.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White,
                    )
                    Spacer(Modifier.width(10.dp))
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun SubmissionStatusPill(
    status: String,
    hasFeedback: Boolean,
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val awaitingNew = SkillFlexStrings.isAwaitingNewFeedback(status, hasFeedback)
    val reviewedCurrent = SkillFlexStrings.isReviewedCurrent(status, hasFeedback)
    val (bg, fg) = when {
        awaitingNew -> WarnAmberSoft to WarnAmber
        reviewedCurrent -> SuccessGreenSoft to SuccessGreen
        status == "in_review" -> WarnAmberSoft to WarnAmber
        status == "submitted" -> InfoTealSoft to InfoTeal
        else -> EmeraldTintSurface to SlateMuted
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.22f)),
    ) {
        Text(
            text = SkillFlexStrings.statusLabel(status, hasFeedback, language),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}

@Composable
fun LanguageSwitcherChip(
    language: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = GlassSurfaceStrong,
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(GlassInnerRim, GlassBorder),
                ),
            ),
            shadowElevation = 3.dp,
            modifier = Modifier
                .testTag("language_switcher_chip")
                .height(38.dp)
                .clip(RoundedCornerShape(999.dp))
                .clickable { expanded = true },
        ) {
            Row(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.White, GlassSurfaceClayBottom.copy(alpha = 0.35f)),
                        ),
                    )
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Language,
                    contentDescription = stringResource(R.string.cd_language_switcher),
                    tint = BrandViolet,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = language.shortLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ForestInk,
                    maxLines = 1,
                    softWrap = false,
                )
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    tint = SlateMuted,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            AppLanguage.entries.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option.label,
                            fontWeight = if (option == language) FontWeight.Bold else FontWeight.Normal,
                            color = if (option == language) BrandVioletDeep else ForestInk,
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    },
                    modifier = Modifier.testTag("lang_option_${option.code}"),
                )
            }
        }
    }
}

@Composable
fun SkillFlexTopBar(
    language: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenMentor: (() -> Unit)? = null,
    onSignOut: (() -> Unit)? = null,
    userName: String? = null,
) {
    val firstName = userName?.trim()?.split(" ")?.firstOrNull().orEmpty()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        SkillFlexWordmark()

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (onOpenMentor != null) {
                Surface(
                    onClick = onOpenMentor,
                    shape = CircleShape,
                    color = GlassSurfaceStrong,
                    border = BorderStroke(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White, GlassBorder),
                        ),
                    ),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("topbar_mentor_button"),
                ) {
                    Box(
                        modifier = Modifier.background(
                            Brush.verticalGradient(
                                colors = listOf(Color.White, GlassSurfaceClayBottom.copy(alpha = 0.4f)),
                            ),
                        ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.School,
                            contentDescription = SkillFlexStrings.t("home.your_mentor", language),
                            tint = BrandViolet,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            LanguageSwitcherChip(
                language = language,
                onSelect = onSelectLanguage,
            )

            if (firstName.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = GlassSurfaceStrong,
                    border = BorderStroke(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White, GlassBorder),
                        ),
                    ),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .height(38.dp)
                        .widthIn(max = 82.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.White, GlassSurfaceClayBottom.copy(alpha = 0.35f)),
                                ),
                            )
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = SlateMuted,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = firstName,
                            style = MaterialTheme.typography.labelMedium,
                            color = ForestInk,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if (onSignOut != null) {
                Surface(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(999.dp),
                    color = GlassSurfaceStrong,
                    border = BorderStroke(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White, GlassBorder),
                        ),
                    ),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("topbar_signout_button"),
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.White, GlassSurfaceClayBottom.copy(alpha = 0.4f)),
                                ),
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.cd_sign_out),
                            tint = ForestInk,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = SkillFlexStrings.t("nav.exit", language),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ForestInk,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ErrorBanner(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    retryLabel: String = "Retry",
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = RecordRedSoft,
        border = BorderStroke(1.dp, RecordRed.copy(alpha = 0.3f)),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Filled.ErrorOutline,
                    contentDescription = null,
                    tint = RecordRed,
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .size(20.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = RecordRed,
                )
            }
            if (onRetry != null) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onRetry,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RecordRed.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .testTag("error_retry_button")
                        .heightIn(min = 48.dp),
                ) {
                    Text(text = retryLabel, color = RecordRed)
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    GlassCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(EmeraldTintSurface, CircleShape)
                    .border(1.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ForestDeep,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = ForestInk,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = SlateMuted,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(16.dp))
                EmeraldPrimaryButton(
                    text = actionLabel,
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
