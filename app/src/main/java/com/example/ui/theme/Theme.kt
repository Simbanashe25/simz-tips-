package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

private val PitchPulseLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = LightPitchPulseColors.emeraldSoft,
    onPrimaryContainer = LightPitchPulseColors.emeraldDark,
    secondary = LightPitchPulseColors.textPrimary,
    onSecondary = LightPitchPulseColors.surfaceCard,
    secondaryContainer = LightPitchPulseColors.pillBackground,
    onSecondaryContainer = LightPitchPulseColors.textPrimary,
    tertiary = PremierPurple,
    onTertiary = LightPitchPulseColors.surfaceCard,
    background = LightPitchPulseColors.surfaceCanvas,
    onBackground = LightPitchPulseColors.textPrimary,
    surface = LightPitchPulseColors.surfaceCard,
    onSurface = LightPitchPulseColors.textPrimary,
    surfaceVariant = LightPitchPulseColors.surfaceSubtle,
    onSurfaceVariant = LightPitchPulseColors.textSecondary,
    outline = LightPitchPulseColors.pillOutline,
    outlineVariant = LightPitchPulseColors.dividerHairline,
    error = TrendDown,
    onError = LightPitchPulseColors.surfaceCard
)

private val PitchPulseDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = DarkPitchPulseColors.emeraldSoft,
    onPrimaryContainer = DarkPitchPulseColors.emeraldDark,
    secondary = DarkPitchPulseColors.textPrimary,
    onSecondary = DarkPitchPulseColors.surfaceCard,
    secondaryContainer = DarkPitchPulseColors.pillBackground,
    onSecondaryContainer = DarkPitchPulseColors.textPrimary,
    tertiary = PremierPurple,
    onTertiary = DarkPitchPulseColors.textPrimary,
    background = DarkPitchPulseColors.surfaceCanvas,
    onBackground = DarkPitchPulseColors.textPrimary,
    surface = DarkPitchPulseColors.surfaceCard,
    onSurface = DarkPitchPulseColors.textPrimary,
    surfaceVariant = DarkPitchPulseColors.surfaceSubtle,
    onSurfaceVariant = DarkPitchPulseColors.textSecondary,
    outline = DarkPitchPulseColors.pillOutline,
    outlineVariant = DarkPitchPulseColors.dividerHairline,
    error = TrendDown,
    onError = DarkPitchPulseColors.surfaceCard
)

val PitchPulseShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun PitchPulseTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkPitchPulseColors else LightPitchPulseColors
    val colorScheme = if (darkTheme) PitchPulseDarkColorScheme else PitchPulseLightColorScheme

    CompositionLocalProvider(LocalPitchPulseColors provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PitchPulseTypography,
            shapes = PitchPulseShapes,
            content = content
        )
    }
}
