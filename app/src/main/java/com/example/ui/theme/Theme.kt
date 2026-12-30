package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorElevatedHighest = androidx.compose.ui.graphics.Color(0xFF1C3054)

private val ScamShieldDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = TextOnAccent,
    primaryContainer = ElectricCyanContainer,
    onPrimaryContainer = ElectricCyan,
    secondary = CyberBlue,
    onSecondary = TextPrimary,
    secondaryContainer = CyberBlueContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = RiskLowEmerald,
    onTertiary = TextOnAccent,
    tertiaryContainer = RiskLowContainer,
    onTertiaryContainer = RiskLowEmerald,
    background = MidnightCanvas,
    onBackground = TextPrimary,
    surface = DeepNavySurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateCardSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = MidnightCanvas,
    surfaceContainerLow = DeepNavySurface,
    surfaceContainer = SlateCardSurface,
    surfaceContainerHigh = ElevatedCardSurface,
    surfaceContainerHighest = ColorElevatedHighest,
    outline = CyberOutline,
    outlineVariant = CyberBorder,
    error = RiskHighCrimson,
    onError = TextPrimary,
    errorContainer = RiskHighContainer,
    onErrorContainer = RiskHighCrimson,
)

val ScamShieldShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ScamShieldTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ScamShieldDarkColorScheme,
        typography = ScamShieldTypography,
        shapes = ScamShieldShapes,
        content = content
    )
}
