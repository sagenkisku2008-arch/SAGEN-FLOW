package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp

private val SagenDarkColorScheme = darkColorScheme(
    primary = NeonPurple,
    onPrimary = ObsidianBlack,
    primaryContainer = DeepVioletContainer,
    onPrimaryContainer = PureIceWhite,
    secondary = NeonBlue,
    onSecondary = ObsidianBlack,
    secondaryContainer = DeepCyanContainer,
    onSecondaryContainer = PureIceWhite,
    tertiary = MagentaSpark,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = PureIceWhite,
    surface = DeepNavy,
    onSurface = PureIceWhite,
    surfaceVariant = MidnightSlate,
    onSurfaceVariant = SoftLavenderText,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = DeepNavy,
    surfaceContainer = MidnightSlate,
    surfaceContainerHigh = ElevatedNavy,
    surfaceContainerHighest = GlassBorder,
    outline = GlassBorder,
    outlineVariant = SubtleDivider,
    error = NeonCoral,
    onError = PureIceWhite,
    errorContainer = CoralContainer,
    onErrorContainer = PureIceWhite,
)

val SagenShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

object SagenGradients {
    val primaryNeon = Brush.horizontalGradient(
        colors = listOf(ElectricViolet, NeonPurple, NeonBlue)
    )

    val subtleCardBorder = Brush.linearGradient(
        colors = listOf(
            NeonPurple.copy(alpha = 0.45f),
            NeonBlue.copy(alpha = 0.35f),
            GlassBorder.copy(alpha = 0.2f),
        )
    )

    val studioBackground = Brush.verticalGradient(
        colors = listOf(
            ObsidianBlack,
            DeepNavy,
            ObsidianBlack,
        )
    )
}

@Composable
fun SagenAIVideoTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = SagenDarkColorScheme,
        typography = SagenTypography,
        shapes = SagenShapes,
        content = content,
    )
}
