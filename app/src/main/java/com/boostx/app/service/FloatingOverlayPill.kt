package com.boostx.app.service

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boostx.app.domain.model.ActiveSessionState
import com.boostx.app.domain.model.MemoryPressure
import com.boostx.app.domain.model.OverlayConfig
import com.boostx.app.ui.components.glassTopHighlight
import com.boostx.app.ui.theme.BoostXColors
import com.boostx.app.ui.theme.BoostXShapeTokens
import com.boostx.app.ui.theme.BoostXTheme
import com.boostx.app.ui.theme.PlusJakartaSansFontFamily
import com.boostx.app.util.FormatUtils
import kotlin.math.roundToInt
import kotlinx.coroutines.withTimeoutOrNull

@Composable
fun FloatingOverlayContent(
    sessionState: ActiveSessionState,
    telemetry: SessionLiveTelemetry,
    config: OverlayConfig,
    isRecording: Boolean,
    onDragDelta: (dx: Float, dy: Float) -> Unit,
    onDragEnd: () -> Unit,
    onToggleCollapsed: () -> Unit,
    onScreenshotClick: () -> Unit,
    onRecordToggleClick: () -> Unit,
    onStopSessionClick: () -> Unit,
    onCleanMemoryNowClick: () -> Unit = {},
    onDismissMemoryHintClick: () -> Unit = {},
) {
    val colors = BoostXTheme.colors
    val haptics = LocalHapticFeedback.current
    var menuOpen by remember { mutableStateOf(false) }

    val latestToggleCollapsed by rememberUpdatedState(onToggleCollapsed)
    val latestDragDelta by rememberUpdatedState(onDragDelta)
    val latestDragEnd by rememberUpdatedState(onDragEnd)

    val hasOverheat = sessionState.overheatWarningTempC != null
    val hasLowBattery = sessionState.lowBatteryWarningPercent != null
    val hasAlert = hasOverheat || hasLowBattery

    val memPercent = (telemetry.memory.usedPercent * 100f).roundToInt().coerceIn(0, 100)
    val memPressure = telemetry.memory.pressure
    val memPressureColor = when (memPressure) {
        MemoryPressure.COMFORTABLE -> BoostXColors.Success
        MemoryPressure.TIGHT -> BoostXColors.Warning
        MemoryPressure.CRITICAL -> BoostXColors.Error
    }
    val battPercent = telemetry.battery.percent.coerceIn(0, 100)
    val tempText = FormatUtils.formatTemperatureC(telemetry.battery.temperatureC)
    val pingText = telemetry.network.pingMs?.let { "${it}ms" } ?: "--"

    val gestureModifier = Modifier.pointerInput(Unit) {
        val touchSlop = viewConfiguration.touchSlop
        val longPressTimeoutMs = viewConfiguration.longPressTimeoutMillis

        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            var dragged = false
            var longPressed = false
            var totalDrag = Offset.Zero

            val releasedOrDragged = withTimeoutOrNull(longPressTimeoutMs) {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Main)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) {
                        return@withTimeoutOrNull true
                    }
                    totalDrag += change.positionChange()
                    if (totalDrag.getDistance() > touchSlop) {
                        dragged = true
                        change.consume()
                        latestDragDelta(totalDrag.x, totalDrag.y)
                        return@withTimeoutOrNull true
                    }
                }
                true
            }

            if (releasedOrDragged == null && !dragged) {
                longPressed = true
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                menuOpen = !menuOpen
            }

            if (dragged) {
                drag(down.id) { change ->
                    val delta = change.positionChange()
                    if (delta != Offset.Zero) {
                        latestDragDelta(delta.x, delta.y)
                        change.consume()
                    }
                }
                latestDragEnd()
            } else if (!longPressed && releasedOrDragged == true) {
                if (menuOpen) {
                    menuOpen = false
                } else {
                    latestToggleCollapsed()
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .graphicsLayer {
                scaleX = config.scale
                scaleY = config.scale
            }
            .alpha(config.alpha),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        if (sessionState.showCriticalMemoryHint) {
            CriticalMemoryOverlayHint(
                isCleaning = sessionState.isCleaningMemoryFromOverlay,
                statusMessage = sessionState.overlayCleanupStatusMessage,
                onCleanNowClick = onCleanMemoryNowClick,
                onDismissClick = onDismissMemoryHintClick,
            )
        }

        if (hasAlert && !config.collapsed) {
            val overheatTemp = sessionState.overheatWarningTempC
            val warningLabel = when {
                overheatTemp != null -> "Overheat · ${
                    FormatUtils.formatTemperatureC(overheatTemp)
                }"
                hasLowBattery -> "Low battery · ${sessionState.lowBatteryWarningPercent}%"
                else -> ""
            }
            if (warningLabel.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .clip(BoostXShapeTokens.PillShape)
                        .background(colors.surface2.copy(alpha = 0.94f))
                        .border(1.dp, colors.warning.copy(alpha = 0.65f), BoostXShapeTokens.PillShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = colors.warning,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = warningLabel,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.sp,
                        color = colors.warning,
                        maxLines = 1,
                    )
                }
            }
        }

        if (config.collapsed) {
            val dotBorder = when {
                hasAlert -> colors.warning.copy(alpha = 0.85f)
                isRecording -> colors.error.copy(alpha = 0.85f)
                else -> colors.hairlineBorder
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                colors.surface2.copy(alpha = 0.88f),
                                colors.surface1.copy(alpha = 0.92f),
                            ),
                        ),
                    )
                    .background(Color.White.copy(alpha = 0.08f))
                    .glassTopHighlight(cornerRadius = 21.dp)
                    .border(1.dp, dotBorder, CircleShape)
                    .semantics { contentDescription = "Expand floating stats" }
                    .then(gestureModifier),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = when {
                        hasAlert -> colors.warning
                        isRecording -> colors.error
                        else -> colors.accent
                    },
                    modifier = Modifier.size(19.dp),
                )
            }
        } else {
            val pillBorder = if (hasAlert) {
                colors.warning.copy(alpha = 0.65f)
            } else {
                colors.hairlineBorder
            }

            Row(
                modifier = Modifier
                    .clip(BoostXShapeTokens.PillShape)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                colors.surface2.copy(alpha = 0.86f),
                                colors.surface1.copy(alpha = 0.90f),
                            ),
                        ),
                    )
                    .background(Color.White.copy(alpha = 0.08f))
                    .glassTopHighlight(cornerRadius = 20.dp)
                    .border(1.dp, pillBorder, BoostXShapeTokens.PillShape)
                    .semantics {
                        contentDescription =
                            "Floating game stats. Memory $memPercent percent, ${memPressure.label}. Tap to collapse, long press for menu."
                    }
                    .then(gestureModifier)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isRecording) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(colors.error),
                    )
                }

                OverlayMetricChip(
                    icon = Icons.Rounded.Memory,
                    text = "$memPercent%",
                    tint = colors.textPrimary,
                    indicatorColor = memPressureColor,
                )
                OverlayMetricChip(
                    icon = Icons.Rounded.BatteryStd,
                    text = "$battPercent%",
                    tint = if (hasLowBattery) colors.warning else colors.textPrimary,
                )
                OverlayMetricChip(
                    icon = Icons.Rounded.Thermostat,
                    text = tempText,
                    tint = if (hasOverheat) colors.warning else colors.textPrimary,
                )
                OverlayMetricChip(
                    icon = Icons.Rounded.Wifi,
                    text = pingText,
                    tint = colors.textPrimary,
                )
            }
        }

        AnimatedVisibility(
            visible = menuOpen,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            OverlayActionMenu(
                isRecording = isRecording,
                onScreenshot = {
                    menuOpen = false
                    onScreenshotClick()
                },
                onRecordToggle = {
                    menuOpen = false
                    onRecordToggleClick()
                },
                onStopSession = {
                    menuOpen = false
                    onStopSessionClick()
                },
                onCloseMenu = { menuOpen = false },
            )
        }
    }
}

@Composable
private fun OverlayMetricChip(
    icon: ImageVector,
    text: String,
    tint: Color,
    indicatorColor: Color? = null,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = BoostXColors.TextMuted,
            modifier = Modifier.size(13.dp),
        )
        Text(
            text = text,
            style = BoostXTheme.textStyles.captionMedium.copy(
                color = tint,
                fontFeatureSettings = "tnum",
            ),
            maxLines = 1,
        )
        if (indicatorColor != null) {
            Spacer(modifier = Modifier.width(1.dp))
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(indicatorColor),
            )
        }
    }
}

@Composable
private fun CriticalMemoryOverlayHint(
    isCleaning: Boolean,
    statusMessage: String?,
    onCleanNowClick: () -> Unit,
    onDismissClick: () -> Unit,
) {
    val colors = BoostXTheme.colors
    val cleanInteraction = remember { MutableInteractionSource() }
    val dismissInteraction = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .clip(BoostXShapeTokens.PillShape)
            .background(colors.surface2.copy(alpha = 0.95f))
            .border(1.dp, colors.error.copy(alpha = 0.7f), BoostXShapeTokens.PillShape)
            .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(colors.error),
        )
        Text(
            text = statusMessage ?: "Memory critical",
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 11.sp,
            color = colors.textPrimary,
            maxLines = 1,
        )
        if (statusMessage == null) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(BoostXShapeTokens.PillShape)
                    .background(colors.accentSoft)
                    .border(1.dp, colors.accent.copy(alpha = 0.55f), BoostXShapeTokens.PillShape)
                    .clickable(
                        interactionSource = cleanInteraction,
                        indication = null,
                        enabled = !isCleaning,
                        role = Role.Button,
                        onClick = onCleanNowClick,
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (isCleaning) "Cleaning…" else "Clean now",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.sp,
                    color = colors.textPrimary,
                    maxLines = 1,
                )
            }
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .semantics { contentDescription = "Dismiss memory hint" }
                .clickable(
                    interactionSource = dismissInteraction,
                    indication = null,
                    role = Role.Button,
                    onClick = onDismissClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(15.dp),
            )
        }
    }
}

@Composable
private fun OverlayActionMenu(
    isRecording: Boolean,
    onScreenshot: () -> Unit,
    onRecordToggle: () -> Unit,
    onStopSession: () -> Unit,
    onCloseMenu: () -> Unit,
) {
    val colors = BoostXTheme.colors
    val shape = RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .width(176.dp)
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        colors.surface2.copy(alpha = 0.94f),
                        colors.surface1.copy(alpha = 0.96f),
                    ),
                ),
            )
            .glassTopHighlight(cornerRadius = 18.dp)
            .border(1.dp, colors.hairlineBorder, shape)
            .padding(vertical = 4.dp),
    ) {
        OverlayMenuRow(
            icon = Icons.Rounded.CameraAlt,
            label = "Screenshot",
            tint = colors.textPrimary,
            onClick = onScreenshot,
        )
        OverlayMenuRow(
            icon = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.FiberManualRecord,
            label = if (isRecording) "Stop recording" else "Record",
            tint = if (isRecording) colors.error else colors.textPrimary,
            onClick = onRecordToggle,
        )
        OverlayMenuRow(
            icon = Icons.Rounded.PowerSettingsNew,
            label = "Stop session",
            tint = colors.warning,
            onClick = onStopSession,
        )
        OverlayMenuRow(
            icon = Icons.Rounded.Close,
            label = "Close menu",
            tint = colors.textMuted,
            onClick = onCloseMenu,
        )
    }
}

@Composable
private fun OverlayMenuRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .defaultMinSize(minHeight = 44.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = label,
            style = BoostXTheme.textStyles.captionMedium.copy(color = tint),
            maxLines = 1,
        )
        Spacer(modifier = Modifier.weight(1f))
    }
}
