package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val EmeraldPrimary = Color(0xFF00E676)
val EmeraldOnPrimary = Color(0xFF062112)
val TrendUp = Color(0xFF00E676)
val TrendDown = Color(0xFFE05252)

val PremierPurple = Color(0xFF3D195B)
val SerieABlue = Color(0xFF0052A5)
val LaLigaCoral = Color(0xFFFF4B44)
val BundesligaRed = Color(0xFFD20515)
val UclNavy = Color(0xFF0E1E5B)

val AccentAmber = Color(0xFFF59E0B)
val AccentCrimson = Color(0xFFA8241E)
val AccentRoyal = Color(0xFF1D4ED8)
val AccentSky = Color(0xFF0284C7)

@Immutable
data class PitchPulseColors(
    val emeraldDark: Color,
    val emeraldSoft: Color,
    val surfaceCanvas: Color,
    val surfaceCard: Color,
    val surfaceSubtle: Color,
    val dividerHairline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val pillBackground: Color,
    val pillOutline: Color,
    val statusFinishedBg: Color,
    val statusFinishedText: Color,
    val trendFlat: Color
)

val LightPitchPulseColors = PitchPulseColors(
    emeraldDark = Color(0xFF00A14B),
    emeraldSoft = Color(0xFFE0FFF0),
    surfaceCanvas = Color(0xFFF3F4F6),
    surfaceCard = Color(0xFFFFFFFF),
    surfaceSubtle = Color(0xFFF7F8FA),
    dividerHairline = Color(0xFFEEF0F2),
    textPrimary = Color(0xFF14171A),
    textSecondary = Color(0xFF53606B),
    textMuted = Color(0xFF9AA4AE),
    pillBackground = Color(0xFFF5F6F8),
    pillOutline = Color(0xFFE4E7EB),
    statusFinishedBg = Color(0xFFCFD4D9),
    statusFinishedText = Color(0xFFFFFFFF),
    trendFlat = Color(0xFFB5BDC6)
)

val DarkPitchPulseColors = PitchPulseColors(
    emeraldDark = Color(0xFF4ADE80),
    emeraldSoft = Color(0xFF0F2E1E),
    surfaceCanvas = Color(0xFF0D1117),
    surfaceCard = Color(0xFF161B22),
    surfaceSubtle = Color(0xFF1E252F),
    dividerHairline = Color(0xFF262E39),
    textPrimary = Color(0xFFF0F4F8),
    textSecondary = Color(0xFFA0B0C0),
    textMuted = Color(0xFF6E7E8F),
    pillBackground = Color(0xFF212832),
    pillOutline = Color(0xFF303846),
    statusFinishedBg = Color(0xFF2A323D),
    statusFinishedText = Color(0xFFC9D3DD),
    trendFlat = Color(0xFF5C6877)
)

val LocalPitchPulseColors = staticCompositionLocalOf { LightPitchPulseColors }

val EmeraldDark: Color
    @Composable @ReadOnlyComposable get() = LocalPitchPulseColors.current.emeraldDark

val EmeraldSoft: Color
    @Composable @ReadOnlyComposable get() = LocalPitchPulseColors.current.emeraldSoft

val SurfaceCanvas: Color
    @Composable @ReadOnlyComposable get() = LocalPitchPulseColors.current.surfaceCanvas

val SurfaceCard: Color
    @Composable @ReadOnlyComposable get() = LocalPitchPulseColors.current.surfaceCard

val SurfaceSubtle: Color
    @Composable @ReadOnlyComposable get() = LocalPitchPulseColors.current.surfaceSubtle

val DividerHairline: Color
    @Composable @ReadOnlyComposable get() = LocalPitchPulseColors.current.dividerHairline

val TextPrimary: Color
    @Composable @ReadOnlyComposable get() = LocalPitchPulseColors.current.textPrimary

val TextSecondary: Color
    @Composable @ReadOnlyComposable get() = LocalPitchPulseColors.current.textSecondary

val TextMuted: Color
    @Composable @ReadOnlyComposable get() = LocalPitchPulseColors.current.textMuted

val PillBackground: Color
    @Composable @ReadOnlyComposable get() = LocalPitchPulseColors.current.pillBackground

val PillOutline: Color
    @Composable @ReadOnlyComposable get() = LocalPitchPulseColors.current.pillOutline

val StatusFinishedBg: Color
    @Composable @ReadOnlyComposable get() = LocalPitchPulseColors.current.statusFinishedBg

val StatusFinishedText: Color
    @Composable @ReadOnlyComposable get() = LocalPitchPulseColors.current.statusFinishedText

val TrendFlat: Color
    @Composable @ReadOnlyComposable get() = LocalPitchPulseColors.current.trendFlat
