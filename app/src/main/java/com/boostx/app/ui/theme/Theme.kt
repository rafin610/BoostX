package com.boostx.app.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.boostx.app.util.LocalReduceMotion
import com.boostx.app.util.rememberReduceMotion

private val ObsidianGlassDarkScheme = darkColorScheme(
    primary = BoostXColors.Accent,
    onPrimary = Color.White,
    primaryContainer = BoostXColors.AccentSoft,
    onPrimaryContainer = BoostXColors.AccentChipText,
    secondary = BoostXColors.AccentSecondary,
    onSecondary = Color.White,
    secondaryContainer = BoostXColors.Surface3,
    onSecondaryContainer = BoostXColors.TextPrimary,
    tertiary = BoostXColors.Success,
    onTertiary = Color(0xFF06281C),
    background = BoostXColors.Background,
    onBackground = BoostXColors.TextPrimary,
    surface = BoostXColors.Surface1,
    onSurface = BoostXColors.TextPrimary,
    surfaceVariant = BoostXColors.Surface2,
    onSurfaceVariant = BoostXColors.TextMuted,
    surfaceContainerLowest = BoostXColors.Background,
    surfaceContainerLow = BoostXColors.Surface1,
    surfaceContainer = BoostXColors.Surface2,
    surfaceContainerHigh = BoostXColors.Surface3,
    outline = BoostXColors.HairlineBorder,
    outlineVariant = BoostXColors.HairlineBorder,
    error = BoostXColors.Error,
    onError = Color(0xFF330A0A),
    scrim = BoostXColors.Scrim,
)

object BoostXTheme {
    val colors: BoostXColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalBoostXColors.current

    val textStyles: BoostXTextStyles
        @Composable
        @ReadOnlyComposable
        get() = LocalBoostXTextStyles.current

    val reduceMotion: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalReduceMotion.current
}

@Composable
fun BoostXTheme(
    reduceMotionOverride: Boolean? = null,
    content: @Composable () -> Unit,
) {
    val colors = remember { BoostXColorScheme() }
    val textStyles = remember { BoostXTextStyles() }
    val systemReduceMotion = rememberReduceMotion()
    val reduceMotion = reduceMotionOverride ?: systemReduceMotion

    CompositionLocalProvider(
        LocalBoostXColors provides colors,
        LocalBoostXTextStyles provides textStyles,
        LocalReduceMotion provides reduceMotion,
        LocalContentColor provides colors.textPrimary,
    ) {
        MaterialTheme(
            colorScheme = ObsidianGlassDarkScheme,
            shapes = BoostXShapes,
            typography = BoostXTypography,
            content = content,
        )
    }
}
