package com.boostx.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.boostx.app.ui.theme.BoostXColors
import com.boostx.app.ui.theme.BoostXShapeTokens
import com.boostx.app.ui.theme.BoostXTheme

@Composable
fun SettingRow(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {},
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles
    val interactionSource = remember { MutableInteractionSource() }

    val clickModifier = if (onClick != null) {
        Modifier
            .focusRing(
                interactionSource = interactionSource,
                shape = BoostXShapeTokens.CardShape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .then(clickModifier)
            .alpha(if (enabled) 1f else 0.5f)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(20.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = textStyles.cardTitle,
            )
            if (description.isNotEmpty()) {
                Text(
                    text = description,
                    style = textStyles.caption,
                )
            }
        }

        trailing()
    }
}

@Composable
fun SwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }

    SettingRow(
        title = title,
        description = description,
        icon = icon,
        enabled = enabled,
        modifier = modifier
            .focusRing(
                interactionSource = interactionSource,
                shape = BoostXShapeTokens.CardShape,
            )
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
                onValueChange = onCheckedChange,
            ),
        trailing = {
            BoostXSwitch(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
            )
        },
    )
}

/**
 * Custom 50x30dp Obsidian Glass switch with 200ms thumb slide (collapsing to instant when
 * system reduce-motion is active) and full accessibility Role.Switch state exposure.
 */
@Composable
fun BoostXSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
) {
    val colors = BoostXTheme.colors
    val reduceMotion = BoostXTheme.reduceMotion
    val duration = if (reduceMotion) 0 else 200
    val interactionSource = remember { MutableInteractionSource() }

    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.accent else BoostXColors.SwitchTrackOff,
        animationSpec = tween(durationMillis = duration),
        label = "switchTrack",
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) BoostXColors.SwitchThumbOn else BoostXColors.SwitchThumbOff,
        animationSpec = tween(durationMillis = duration),
        label = "switchThumbColor",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 23.dp else 3.dp,
        animationSpec = tween(durationMillis = duration),
        label = "switchThumbOffset",
    )

    val interactiveModifier = if (onCheckedChange != null) {
        Modifier
            .defaultMinSize(minWidth = 50.dp, minHeight = 48.dp)
            .focusRing(
                interactionSource = interactionSource,
                shape = BoostXShapeTokens.PillShape,
            )
            .semantics {
                stateDescription = if (checked) "On" else "Off"
                if (!contentDescription.isNullOrBlank()) {
                    this.contentDescription = contentDescription
                }
            }
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
                onValueChange = onCheckedChange,
            )
    } else {
        Modifier
    }

    Box(
        modifier = modifier.then(interactiveModifier),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(BoostXShapeTokens.SwitchSize)
                .alpha(if (enabled) 1f else 0.45f)
                .clip(BoostXShapeTokens.PillShape)
                .background(trackColor)
                .then(
                    if (!checked) {
                        Modifier.border(1.dp, colors.hairlineBorder, BoostXShapeTokens.PillShape)
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(BoostXShapeTokens.SwitchThumbSize)
                    .clip(CircleShape)
                    .background(thumbColor),
            )
        }
    }
}

@Composable
fun SettingDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 1.dp,
        color = BoostXTheme.colors.hairlineBorder,
    )
}
