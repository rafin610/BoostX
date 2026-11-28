package com.boostx.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.boostx.app.ui.theme.BoostXColors
import com.boostx.app.ui.theme.BoostXShapeTokens
import com.boostx.app.ui.theme.BoostXTheme

/**
 * Obsidian Glass surface card: 3–6% white fill over a Haze blurred backdrop (with a translucent
 * gradient fallback when blur is unavailable), 1dp hairline border, 1dp inner top highlight, and
 * 22dp corner radius.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = BoostXShapeTokens.CardShape,
    cornerRadius: Dp = BoostXShapeTokens.CardRadius,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = BoostXTheme.colors
    val hazeState = LocalHazeState.current
    val blurStyle = remember { BoostXGlassStyles.cardStyle() }
    val interactionSource = remember { MutableInteractionSource() }

    val baseModifier = modifier
        .obsidianGlass(
            shape = shape,
            hazeState = hazeState,
            blurStyle = blurStyle,
            fallbackBrush = BoostXColors.GlassFallbackBrush,
            borderColor = colors.hairlineBorder,
            topHighlightCornerRadius = cornerRadius,
            topHighlightColor = colors.topInnerHighlight,
        )
        .let { mod ->
            if (onClick != null) {
                mod
                    .focusRing(interactionSource = interactionSource, shape = shape)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = onClick,
                    )
            } else {
                mod
            }
        }

    Column(
        modifier = baseModifier.padding(contentPadding),
        content = content,
    )
}

/**
 * Hero card variant: surface2-to-surface1 gradient over backdrop blur, a faint accent glow in the
 * top-right corner, 28% accent border, and 1dp inner top highlight.
 */
@Composable
fun HeroGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = BoostXShapeTokens.CardShape,
    cornerRadius: Dp = BoostXShapeTokens.CardRadius,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = BoostXTheme.colors
    val hazeState = LocalHazeState.current
    val heroBlurStyle = remember { BoostXGlassStyles.heroStyle() }

    Box(
        modifier = modifier
            .obsidianGlass(
                shape = shape,
                hazeState = hazeState,
                blurStyle = heroBlurStyle,
                fallbackBrush = Brush.linearGradient(
                    colors = listOf(
                        colors.surface2.copy(alpha = 0.96f),
                        colors.surface1.copy(alpha = 0.98f),
                    ),
                ),
                borderColor = colors.heroBorder,
                topHighlightCornerRadius = cornerRadius,
                topHighlightColor = colors.topInnerHighlight,
            )
            .drawBehind {
                val glowCenter = Offset(x = size.width - 12.dp.toPx(), y = 12.dp.toPx())
                val glowRadius = 150.dp.toPx()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            BoostXColors.BackdropGlow,
                            Color.Transparent,
                        ),
                        center = glowCenter,
                        radius = glowRadius,
                    ),
                    center = glowCenter,
                    radius = glowRadius,
                )
            },
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}
