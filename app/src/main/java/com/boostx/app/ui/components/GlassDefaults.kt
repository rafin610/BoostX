package com.boostx.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.boostx.app.R
import com.boostx.app.ui.theme.BoostXColors
import com.boostx.app.ui.theme.BoostXShapeTokens
import com.boostx.app.ui.theme.BoostXTheme
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

val LocalHazeState = compositionLocalOf<HazeState?> { null }

object BoostXGlassStyles {
    fun cardStyle(): HazeBlurStyle = HazeBlurStyle {
        blurRadius(20.dp)
        noiseFactor(0.04f)
        colorEffects(
            listOf(
                HazeColorEffect.tint(BoostXColors.Surface1.copy(alpha = 0.62f)),
                HazeColorEffect.tint(BoostXColors.GlassFill),
            ),
        )
        fallbackColorEffect(
            HazeColorEffect.tint(BoostXColors.GlassFallbackBrush),
        )
    }

    fun heroStyle(): HazeBlurStyle = HazeBlurStyle {
        blurRadius(22.dp)
        noiseFactor(0.04f)
        colorEffects(
            listOf(
                HazeColorEffect.tint(
                    Brush.linearGradient(
                        colors = listOf(
                            BoostXColors.Surface2.copy(alpha = 0.86f),
                            BoostXColors.Surface1.copy(alpha = 0.90f),
                        ),
                    ),
                ),
            ),
        )
        fallbackColorEffect(
            HazeColorEffect.tint(
                Brush.linearGradient(
                    colors = listOf(
                        BoostXColors.Surface2.copy(alpha = 0.96f),
                        BoostXColors.Surface1.copy(alpha = 0.98f),
                    ),
                ),
            ),
        )
    }

    fun navBarStyle(): HazeBlurStyle = HazeBlurStyle {
        blurRadius(28.dp)
        noiseFactor(0.04f)
        colorEffects(
            listOf(
                HazeColorEffect.tint(BoostXColors.Background.copy(alpha = 0.78f)),
                HazeColorEffect.tint(BoostXColors.GlassFillSubtle),
            ),
        )
        fallbackColorEffect(
            HazeColorEffect.tint(BoostXColors.NavFallbackBrush),
        )
    }

    fun sheetStyle(): HazeBlurStyle = HazeBlurStyle {
        blurRadius(30.dp)
        noiseFactor(0.05f)
        colorEffects(
            listOf(
                HazeColorEffect.tint(BoostXColors.Surface2.copy(alpha = 0.86f)),
                HazeColorEffect.tint(BoostXColors.GlassFill),
            ),
        )
        fallbackColorEffect(
            HazeColorEffect.tint(BoostXColors.SheetFallbackBrush),
        )
    }

    fun overlayPillStyle(): HazeBlurStyle = HazeBlurStyle {
        blurRadius(24.dp)
        noiseFactor(0.04f)
        colorEffects(
            listOf(
                HazeColorEffect.tint(BoostXColors.Surface2.copy(alpha = 0.72f)),
                HazeColorEffect.tint(Color.White.copy(alpha = 0.08f)),
            ),
        )
        fallbackColorEffect(
            HazeColorEffect.tint(BoostXColors.SheetFallbackBrush),
        )
    }
}

/**
 * Provides the Obsidian Glass backdrop (#0B0A10 with the soft top-right #C040FB 16% radial glow)
 * and registers it as a Haze source layer at zIndex = 0f.
 *
 * Scrollable screen content can mark itself as zIndex = 1f while bottom bars and sheets remain
 * sibling overlays outside zIndex = 1f so they blur both the backdrop and scrolled content.
 */
@Composable
fun BoostXBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.(HazeState) -> Unit,
) {
    val hazeState = rememberHazeState()

    CompositionLocalProvider(LocalHazeState provides hazeState) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(BoostXColors.Background),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val glowCenter = Offset(x = size.width * 0.86f, y = -size.height * 0.04f)
                        val glowRadius = (size.width.coerceAtLeast(360f)) * 0.92f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    BoostXColors.BackdropGlow,
                                    BoostXColors.BackdropGlow.copy(alpha = 0.06f),
                                    Color.Transparent,
                                ),
                                center = glowCenter,
                                radius = glowRadius,
                            ),
                            center = glowCenter,
                            radius = glowRadius,
                        )
                    }
                    .hazeSource(state = hazeState, zIndex = 0f),
            )

            content(hazeState)
        }
    }
}

/**
 * Centers content up to 460dp on tablets while filling small and large phones cleanly.
 */
fun Modifier.centeredContentColumn(maxWidth: Dp = BoostXShapeTokens.MaxContentWidth): Modifier =
    this
        .fillMaxWidth()
        .widthIn(max = maxWidth)

fun Modifier.obsidianGlass(
    shape: Shape,
    hazeState: HazeState?,
    blurStyle: HazeBlurStyle,
    fallbackBrush: Brush,
    borderColor: Color = BoostXColors.HairlineBorder,
    topHighlightCornerRadius: Dp = BoostXShapeTokens.CardRadius,
    topHighlightColor: Color = BoostXColors.TopInnerHighlight,
): Modifier {
    val base = this.clip(shape)
    val surface = if (hazeState != null) {
        base.hazeBlur(
            input = HazeInput.Sources(state = hazeState),
            style = blurStyle,
        )
    } else {
        base.background(brush = fallbackBrush)
    }
    return surface
        .glassTopHighlight(
            cornerRadius = topHighlightCornerRadius,
            color = topHighlightColor,
        )
        .border(width = 1.dp, color = borderColor, shape = shape)
}

fun Modifier.glassTopHighlight(
    cornerRadius: Dp,
    color: Color = BoostXColors.TopInnerHighlight,
    strokeWidth: Dp = 1.dp,
): Modifier = drawWithContent {
    drawContent()
    val strokePx = strokeWidth.toPx()
    val radiusPx = cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
    val fadeHeight = (strokePx * 3.5f).coerceAtLeast(radiusPx * 0.35f)
    val inset = strokePx * 0.5f
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(color, Color.Transparent),
            startY = 0f,
            endY = fadeHeight,
        ),
        topLeft = Offset(inset, inset),
        size = Size(
            width = (size.width - strokePx).coerceAtLeast(0f),
            height = (size.height - strokePx).coerceAtLeast(0f),
        ),
        cornerRadius = CornerRadius(
            x = (radiusPx - inset).coerceAtLeast(0f),
            y = (radiusPx - inset).coerceAtLeast(0f),
        ),
        style = Stroke(width = strokePx),
    )
}

@Composable
fun Modifier.focusRing(
    interactionSource: InteractionSource,
    shape: Shape,
    ringColor: Color = BoostXColors.Accent,
): Modifier {
    val isFocused by interactionSource.collectIsFocusedAsState()
    return if (isFocused) {
        this.border(width = 2.dp, color = ringColor, shape = shape)
    } else {
        this
    }
}

@Composable
fun BoostXTopBar(
    modifier: Modifier = Modifier,
    statusText: String = stringResource(R.string.status_ready),
    statusColor: Color = BoostXColors.Success,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.centeredContentColumn(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = buildAnnotatedString {
                    append("Boost")
                    withStyle(SpanStyle(color = colors.accent)) {
                        append("X")
                    }
                },
                style = textStyles.wordmark,
            )

            Row(
                modifier = Modifier
                    .clip(BoostXShapeTokens.PillShape)
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, colors.hairlineBorder, BoostXShapeTokens.PillShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                    .semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        statusColor.copy(alpha = 0.55f),
                                        Color.Transparent,
                                    ),
                                ),
                                radius = size.minDimension * 1.4f,
                            )
                        }
                        .clip(CircleShape)
                        .background(statusColor),
                )
                Text(
                    text = statusText,
                    style = textStyles.captionMedium.copy(color = colors.textMuted),
                    maxLines = 1,
                )
            }
        }
    }
}
