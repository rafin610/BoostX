package com.boostx.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object BoostXColors {
    val Background = Color(0xFF0B0A10)
    val Surface1 = Color(0xFF14121B)
    val Surface2 = Color(0xFF1C1925)
    val Surface3 = Color(0xFF262233)

    val HairlineBorder = Color.White.copy(alpha = 0.08f)
    val TopInnerHighlight = Color.White.copy(alpha = 0.12f)
    val TileInnerHighlight = Color.White.copy(alpha = 0.25f)

    val GlassFill = Color.White.copy(alpha = 0.045f)
    val GlassFillSubtle = Color.White.copy(alpha = 0.03f)
    val GlassFillStrong = Color.White.copy(alpha = 0.06f)
    val GhostFill = Color.White.copy(alpha = 0.04f)

    val TextPrimary = Color(0xFFF2F0F7)
    val TextMuted = Color(0xFF9A96AA)

    val Accent = Color(0xFFC040FB)
    val AccentSecondary = Color(0xFF8B5CF6)
    val AccentSoft = Color(0xFFC040FB).copy(alpha = 0.14f)
    val AccentChipText = Color(0xFFE3A6FF)
    val HeroBorder = Color(0xFFC040FB).copy(alpha = 0.28f)
    val BackdropGlow = Color(0xFFC040FB).copy(alpha = 0.16f)

    val Success = Color(0xFF34D399)
    val SuccessSoft = Color(0xFF34D399).copy(alpha = 0.10f)
    val Warning = Color(0xFFFBBF24)
    val WarningSoft = Color(0xFFFBBF24).copy(alpha = 0.12f)
    val Error = Color(0xFFF87171)
    val ErrorSoft = Color(0xFFF87171).copy(alpha = 0.12f)

    val SwitchTrackOff = Surface3
    val SwitchThumbOff = Color(0xFFCFCBDB)
    val SwitchThumbOn = Color.White

    val Scrim = Color.Black.copy(alpha = 0.60f)

    val AccentGradientBrush: Brush = Brush.horizontalGradient(
        colors = listOf(AccentSecondary, Accent),
    )

    val GlassFallbackBrush: Brush = Brush.verticalGradient(
        colors = listOf(
            Surface2.copy(alpha = 0.88f),
            Surface1.copy(alpha = 0.94f),
        ),
    )

    val SheetFallbackBrush: Brush = Brush.verticalGradient(
        colors = listOf(
            Surface2.copy(alpha = 0.96f),
            Surface1.copy(alpha = 0.98f),
        ),
    )

    val NavFallbackBrush: Brush = Brush.verticalGradient(
        colors = listOf(
            Surface1.copy(alpha = 0.92f),
            Background.copy(alpha = 0.96f),
        ),
    )
}

@Immutable
data class BoostXColorScheme(
    val background: Color = BoostXColors.Background,
    val surface1: Color = BoostXColors.Surface1,
    val surface2: Color = BoostXColors.Surface2,
    val surface3: Color = BoostXColors.Surface3,
    val hairlineBorder: Color = BoostXColors.HairlineBorder,
    val topInnerHighlight: Color = BoostXColors.TopInnerHighlight,
    val glassFill: Color = BoostXColors.GlassFill,
    val glassFillStrong: Color = BoostXColors.GlassFillStrong,
    val ghostFill: Color = BoostXColors.GhostFill,
    val textPrimary: Color = BoostXColors.TextPrimary,
    val textMuted: Color = BoostXColors.TextMuted,
    val accent: Color = BoostXColors.Accent,
    val accentSecondary: Color = BoostXColors.AccentSecondary,
    val accentSoft: Color = BoostXColors.AccentSoft,
    val accentChipText: Color = BoostXColors.AccentChipText,
    val heroBorder: Color = BoostXColors.HeroBorder,
    val success: Color = BoostXColors.Success,
    val warning: Color = BoostXColors.Warning,
    val error: Color = BoostXColors.Error,
    val scrim: Color = BoostXColors.Scrim,
)

val LocalBoostXColors = staticCompositionLocalOf { BoostXColorScheme() }
