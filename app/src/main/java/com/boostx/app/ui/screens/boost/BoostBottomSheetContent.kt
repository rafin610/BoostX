package com.boostx.app.ui.screens.boost

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.boostx.app.R
import com.boostx.app.domain.model.BoostStep
import com.boostx.app.domain.model.BoostStepStatus
import com.boostx.app.ui.components.PrimaryButton
import com.boostx.app.ui.components.focusRing
import com.boostx.app.ui.theme.BoostXShapeTokens
import com.boostx.app.ui.theme.BoostXTheme
import com.boostx.app.util.BoostXPermission

@Composable
fun BoostBottomSheetContent(
    state: BoostSheetUiState,
    onOpenPermissionSettings: (BoostXPermission) -> Unit,
    onLaunchClick: () -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        state.steps.forEach { step ->
            BoostChecklistRow(
                step = step,
                onOpenSettings = { permission -> onOpenPermissionSettings(permission) },
            )
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    val buttonLabel = if (state.isReadyToLaunch) {
        stringResource(R.string.action_launch_game, state.gameName)
    } else {
        stringResource(R.string.boost_preparing)
    }

    PrimaryButton(
        text = buttonLabel,
        leadingIcon = if (state.isReadyToLaunch) Icons.Rounded.Bolt else null,
        enabled = state.isReadyToLaunch,
        onClick = onLaunchClick,
        modifier = Modifier.fillMaxWidth(),
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = stringResource(R.string.boost_cancel_hint),
        style = textStyles.caption.copy(color = colors.textMuted),
    )
}

@Composable
private fun BoostChecklistRow(
    step: BoostStep,
    onOpenSettings: (BoostXPermission) -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles
    val reduceMotion = BoostXTheme.reduceMotion
    val animMs = if (reduceMotion) 0 else 220

    val circleFill by animateColorAsState(
        targetValue = when (step.status) {
            BoostStepStatus.COMPLETED -> colors.success
            BoostStepStatus.SKIPPED -> colors.warning.copy(alpha = 0.22f)
            BoostStepStatus.RUNNING,
            BoostStepStatus.PENDING,
            -> Color.Transparent
        },
        animationSpec = tween(durationMillis = animMs),
        label = "stepCircleFill",
    )

    val borderColor by animateColorAsState(
        targetValue = when (step.status) {
            BoostStepStatus.COMPLETED -> colors.success
            BoostStepStatus.SKIPPED -> colors.warning
            BoostStepStatus.RUNNING -> colors.accent
            BoostStepStatus.PENDING -> colors.surface3
        },
        animationSpec = tween(durationMillis = animMs),
        label = "stepCircleBorder",
    )

    val textColor by animateColorAsState(
        targetValue = when (step.status) {
            BoostStepStatus.COMPLETED -> colors.textPrimary
            BoostStepStatus.SKIPPED -> colors.textPrimary
            BoostStepStatus.RUNNING -> colors.textPrimary
            BoostStepStatus.PENDING -> colors.textMuted
        },
        animationSpec = tween(durationMillis = animMs),
        label = "stepTextColor",
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(circleFill)
                .border(width = 1.5.dp, color = borderColor, shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            when (step.status) {
                BoostStepStatus.PENDING -> Unit
                BoostStepStatus.RUNNING -> {
                    CircularProgressIndicator(
                        color = colors.accent,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(14.dp),
                    )
                }
                BoostStepStatus.COMPLETED -> {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color(0xFF06281C),
                        modifier = Modifier.size(14.dp),
                    )
                }
                BoostStepStatus.SKIPPED -> {
                    Icon(
                        imageVector = Icons.Rounded.PriorityHigh,
                        contentDescription = null,
                        tint = colors.warning,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        Text(
            text = step.label,
            style = textStyles.body.copy(color = textColor),
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        val missing = step.missingPermission
        if (step.isFinished && missing != null) {
            val interactionSource = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(BoostXShapeTokens.PillShape)
                    .background(colors.ghostFill)
                    .border(1.dp, colors.warning.copy(alpha = 0.5f), BoostXShapeTokens.PillShape)
                    .focusRing(interactionSource, BoostXShapeTokens.PillShape)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = { onOpenSettings(missing) },
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.action_turn_on_in_settings),
                    style = textStyles.captionMedium.copy(color = colors.warning),
                    maxLines = 1,
                )
            }
        }
    }
}
