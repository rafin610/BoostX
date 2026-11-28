package com.boostx.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.boostx.app.ui.theme.BoostXColors
import com.boostx.app.ui.theme.BoostXShapeTokens
import com.boostx.app.ui.theme.BoostXTheme
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.hazeBlur

@Immutable
data class GlassNavItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
)

/**
 * Bottom navigation bar with strong Haze blur, top 1dp hairline border, 3–4 items always showing
 * both icon and label, and an accent-tinted pill + glow exclusively on the active item.
 */
@Composable
fun GlassNavBar(
    items: List<GlassNavItem>,
    selectedId: String,
    onSelect: (GlassNavItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    require(items.size in 3..4) { "GlassNavBar supports 3 to 4 items, got ${items.size}" }

    val colors = BoostXTheme.colors
    val hazeState = LocalHazeState.current
    val navBlurStyle = remember { BoostXGlassStyles.navBarStyle() }

    val containerModifier = modifier
        .fillMaxWidth()
        .let { mod ->
            if (hazeState != null) {
                mod.hazeBlur(
                    input = HazeInput.Sources(state = hazeState),
                    style = navBlurStyle,
                )
            } else {
                mod.background(brush = BoostXColors.NavFallbackBrush)
            }
        }
        .drawBehind {
            drawLine(
                color = colors.hairlineBorder,
                start = androidx.compose.ui.geometry.Offset(0f, 0.5.dp.toPx()),
                end = androidx.compose.ui.geometry.Offset(size.width, 0.5.dp.toPx()),
                strokeWidth = 1.dp.toPx(),
            )
        }

    Box(
        modifier = containerModifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .centeredContentColumn()
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                val isSelected = item.id == selectedId
                GlassNavBarItem(
                    item = item,
                    selected = isSelected,
                    onClick = { onSelect(item) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun GlassNavBarItem(
    item: GlassNavItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles
    val reduceMotion = BoostXTheme.reduceMotion
    val interactionSource = remember { MutableInteractionSource() }
    val animDuration = if (reduceMotion) 0 else 180

    val pillColor by animateColorAsState(
        targetValue = if (selected) colors.accentSoft else Color.Transparent,
        animationSpec = tween(durationMillis = animDuration),
        label = "navPillColor",
    )
    val iconColor by animateColorAsState(
        targetValue = if (selected) colors.accent else colors.textMuted,
        animationSpec = tween(durationMillis = animDuration),
        label = "navIconColor",
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) colors.textPrimary else colors.textMuted,
        animationSpec = tween(durationMillis = animDuration),
        label = "navLabelColor",
    )

    Column(
        modifier = modifier
            .heightIn(min = 52.dp)
            .drawBehind {
                if (selected) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                colors.accent.copy(alpha = 0.22f),
                                Color.Transparent,
                            ),
                        ),
                        radius = size.maxDimension * 0.58f,
                    )
                }
            }
            .clip(BoostXShapeTokens.NavItemShape)
            .background(pillColor)
            .focusRing(
                interactionSource = interactionSource,
                shape = BoostXShapeTokens.NavItemShape,
            )
            .semantics {
                this.selected = selected
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(horizontal = 6.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
    ) {
        Icon(
            imageVector = if (selected) item.selectedIcon else item.icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = item.label,
            style = textStyles.navLabel.copy(color = labelColor),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
