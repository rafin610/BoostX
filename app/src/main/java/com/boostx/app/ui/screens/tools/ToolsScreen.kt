package com.boostx.app.ui.screens.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.boostx.app.R
import com.boostx.app.domain.model.BatterySnapshot
import com.boostx.app.domain.model.ConnectionType
import com.boostx.app.domain.model.GameModeInfo
import com.boostx.app.domain.model.GameStorageInfo
import com.boostx.app.domain.model.ThermalLevel
import com.boostx.app.domain.model.ThermalSnapshot
import com.boostx.app.ui.components.BoostXSwitch
import com.boostx.app.ui.components.BoostXTopBar
import com.boostx.app.ui.components.GameTile
import com.boostx.app.ui.components.GhostButton
import com.boostx.app.ui.components.GlassCard
import com.boostx.app.ui.components.StatReadout
import com.boostx.app.ui.components.centeredContentColumn
import com.boostx.app.ui.components.focusRing
import com.boostx.app.ui.theme.BoostXColors
import com.boostx.app.ui.theme.BoostXShapeTokens
import com.boostx.app.ui.theme.BoostXTheme
import com.boostx.app.ui.theme.tabular
import com.boostx.app.util.FormatUtils

@Composable
fun ToolsScreen(
    uiState: ToolsUiState,
    isRouteActive: Boolean,
    onSetScreenVisible: (Boolean) -> Unit,
    onOpenMemoryManager: () -> Unit = {},
    onRunNetworkTest: () -> Unit,
    onOpenUsageAccessSettings: () -> Unit,
    onClearOrOpenStorage: (String) -> Unit,
    onClearSystemCache: () -> Unit,
    onOpenSystemGameSettings: (String?) -> Unit,
    onScreenshotShortcut: () -> Unit,
    onRecordShortcut: () -> Unit,
    onOpenPermissionsChecklist: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onToggleAnalyticsEnabled: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    LifecycleResumeEffect(isRouteActive) {
        onSetScreenVisible(isRouteActive)
        onPauseOrDispose {
            onSetScreenVisible(false)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 112.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item(key = "top_bar") {
            BoostXTopBar()
        }

        item(key = "page_title") {
            Box(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(top = 4.dp, bottom = 16.dp),
            ) {
                Text(
                    text = stringResource(R.string.nav_tools),
                    style = textStyles.pageTitle,
                )
            }
        }

        item(key = "memory_header") {
            Box(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(bottom = 12.dp),
            ) {
                Text(
                    text = stringResource(R.string.memory_title),
                    style = textStyles.sectionTitle,
                )
            }
        }

        item(key = "memory_card") {
            Box(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(bottom = 26.dp),
            ) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 64.dp),
                    onClick = onOpenMemoryManager,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.accentSoft)
                                .border(
                                    1.dp,
                                    colors.accent.copy(alpha = 0.28f),
                                    RoundedCornerShape(12.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Memory,
                                contentDescription = null,
                                tint = colors.accentChipText,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.memory_tools_title),
                                style = textStyles.cardTitle,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.memory_tools_desc),
                                style = textStyles.caption,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        item(key = "network_header") {
            Box(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(bottom = 12.dp),
            ) {
                Text(
                    text = stringResource(R.string.tools_network_check),
                    style = textStyles.sectionTitle,
                )
            }
        }

        item(key = "network_card") {
            Box(modifier = Modifier.centeredContentColumn()) {
                NetworkCheckCard(
                    uiState = uiState,
                    onRunTest = onRunNetworkTest,
                )
            }
        }

        item(key = "battery_thermal_header") {
            Box(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(top = 26.dp, bottom = 12.dp),
            ) {
                Text(
                    text = stringResource(R.string.tools_battery_thermal),
                    style = textStyles.sectionTitle,
                )
            }
        }

        item(key = "battery_thermal_card") {
            Box(modifier = Modifier.centeredContentColumn()) {
                BatteryThermalCard(
                    battery = uiState.battery,
                    thermal = uiState.thermal,
                )
            }
        }

        item(key = "capture_header") {
            Box(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(top = 26.dp, bottom = 12.dp),
            ) {
                Text(
                    text = stringResource(R.string.tools_capture_shortcuts),
                    style = textStyles.sectionTitle,
                )
            }
        }

        item(key = "capture_actions") {
            Row(
                modifier = Modifier.centeredContentColumn(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GhostButton(
                    text = stringResource(R.string.tools_screenshot),
                    leadingIcon = Icons.Rounded.CameraAlt,
                    onClick = onScreenshotShortcut,
                    modifier = Modifier.weight(1f),
                )
                GhostButton(
                    text = if (uiState.isRecordingScreen) {
                        stringResource(R.string.tools_stop_recording)
                    } else {
                        stringResource(R.string.tools_record_screen)
                    },
                    leadingIcon = if (uiState.isRecordingScreen) {
                        Icons.Rounded.Stop
                    } else {
                        Icons.Rounded.FiberManualRecord
                    },
                    onClick = onRecordShortcut,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (uiState.isGameModeSupported) {
            item(key = "gamemode_header") {
                Row(
                    modifier = Modifier
                        .centeredContentColumn()
                        .padding(top = 26.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.tools_game_mode),
                        style = textStyles.sectionTitle,
                    )
                    SmallPillButton(
                        label = stringResource(R.string.tools_open_game_settings),
                        onClick = { onOpenSystemGameSettings(null) },
                    )
                }
            }

            if (uiState.gameModes.isEmpty()) {
                item(key = "gamemode_empty") {
                    Box(modifier = Modifier.centeredContentColumn()) {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = stringResource(R.string.tools_no_games_yet),
                                style = textStyles.body.copy(color = colors.textMuted),
                            )
                        }
                    }
                }
            } else {
                items(
                    items = uiState.gameModes,
                    key = { "gm_${it.packageName}" },
                ) { modeInfo ->
                    Box(
                        modifier = Modifier
                            .centeredContentColumn()
                            .padding(bottom = 8.dp),
                    ) {
                        GameModeRow(
                            info = modeInfo,
                            icon = uiState.icons[modeInfo.packageName],
                            onOpenSettings = { onOpenSystemGameSettings(modeInfo.packageName) },
                        )
                    }
                }
            }
        }

        item(key = "storage_header") {
            Row(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(top = 26.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.tools_storage_by_game),
                    style = textStyles.sectionTitle,
                )
                if (uiState.supportsSystemClearCache) {
                    SmallPillButton(
                        label = stringResource(R.string.tools_clear_cache),
                        onClick = onClearSystemCache,
                    )
                }
            }
        }

        if (!uiState.usageAccessGranted) {
            item(key = "storage_permission_banner") {
                Box(
                    modifier = Modifier
                        .centeredContentColumn()
                        .padding(bottom = 10.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(BoostXShapeTokens.CardShape)
                            .background(BoostXColors.WarningSoft)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = colors.warning,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.tools_usage_access_prompt),
                            style = textStyles.caption.copy(color = colors.textPrimary),
                            modifier = Modifier.weight(1f),
                        )
                        SmallPillButton(
                            label = stringResource(R.string.action_turn_on_in_settings),
                            onClick = onOpenUsageAccessSettings,
                        )
                    }
                }
            }
        }

        if (uiState.isLoadingStorage && uiState.storageByGame.isEmpty()) {
            item(key = "storage_loading") {
                Box(
                    modifier = Modifier
                        .centeredContentColumn()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        color = colors.accent,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
        } else if (uiState.storageByGame.isEmpty()) {
            item(key = "storage_empty") {
                Box(modifier = Modifier.centeredContentColumn()) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.tools_no_games_yet),
                            style = textStyles.body.copy(color = colors.textMuted),
                        )
                    }
                }
            }
        } else {
            items(
                items = uiState.storageByGame,
                key = { "stor_${it.packageName}" },
            ) { item ->
                Box(
                    modifier = Modifier
                        .centeredContentColumn()
                        .padding(bottom = 8.dp),
                ) {
                    GameStorageRow(
                        info = item,
                        icon = uiState.icons[item.packageName],
                        onActionClick = { onClearOrOpenStorage(item.packageName) },
                    )
                }
            }
        }

        item(key = "permissions_setup_header") {
            Box(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(top = 26.dp, bottom = 12.dp),
            ) {
                Text(
                    text = stringResource(R.string.tools_permissions_setup),
                    style = textStyles.sectionTitle,
                )
            }
        }

        item(key = "permissions_setup_card") {
            Box(modifier = Modifier.centeredContentColumn()) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(
                            R.string.tools_permissions_status,
                            uiState.grantedPermissionsCount,
                            uiState.totalPermissionsCount,
                        ),
                        style = textStyles.cardTitle.tabular(),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.tools_permissions_desc),
                        style = textStyles.caption,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        GhostButton(
                            text = stringResource(R.string.tools_review_permissions),
                            onClick = onOpenPermissionsChecklist,
                            modifier = Modifier.weight(1f),
                        )
                        GhostButton(
                            text = stringResource(R.string.tools_replay_intro),
                            onClick = onReplayOnboarding,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        item(key = "privacy_diagnostics_header") {
            Box(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(top = 26.dp, bottom = 12.dp),
            ) {
                Text(
                    text = stringResource(R.string.tools_privacy_diagnostics),
                    style = textStyles.sectionTitle,
                )
            }
        }

        item(key = "privacy_diagnostics_card") {
            Box(modifier = Modifier.centeredContentColumn()) {
                PrivacyDiagnosticsCard(
                    analyticsEnabled = uiState.analyticsEnabled,
                    onToggleAnalytics = onToggleAnalyticsEnabled,
                )
            }
        }
    }
}

@Composable
private fun NetworkCheckCard(
    uiState: ToolsUiState,
    onRunTest: () -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles
    val net = uiState.liveNetwork

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Wifi,
                    contentDescription = null,
                    tint = if (net.connectionType == ConnectionType.OFFLINE) {
                        colors.error
                    } else {
                        colors.accent
                    },
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = net.connectionType.label,
                    style = textStyles.cardTitle,
                )
            }
            Text(
                text = net.host,
                style = textStyles.caption,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatReadout(
                label = stringResource(R.string.tools_live_ping),
                value = net.pingMs?.toString() ?: "--",
                unit = if (net.pingMs != null) "ms" else null,
                modifier = Modifier.weight(1f),
            )
            StatReadout(
                label = stringResource(R.string.tools_live_jitter),
                value = net.jitterMs?.toString() ?: "--",
                unit = if (net.jitterMs != null) "ms" else null,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                val result = uiState.lastConnectionTest
                when {
                    uiState.isTestingConnection -> {
                        Text(
                            text = "Running 5-ping check…",
                            style = textStyles.caption,
                        )
                    }
                    result != null -> {
                        val summary = if (result.avgLatencyMs != null) {
                            "Avg ${result.avgLatencyMs} ms · ${result.packetLossPercent}% loss"
                        } else {
                            result.errorMessage ?: "100% packet loss"
                        }
                        Text(
                            text = summary,
                            style = textStyles.captionMedium.tabular().copy(
                                color = if (result.avgLatencyMs != null) {
                                    colors.success
                                } else {
                                    colors.error
                                },
                            ),
                        )
                    }
                    else -> {
                        Text(
                            text = "Updates every 3 seconds while open.",
                            style = textStyles.caption,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            SmallPillButton(
                label = if (uiState.isTestingConnection) "Testing…" else "Test now",
                enabled = !uiState.isTestingConnection,
                onClick = onRunTest,
            )
        }
    }
}

@Composable
private fun GameModeRow(
    info: GameModeInfo,
    icon: androidx.compose.ui.graphics.ImageBitmap?,
    onOpenSettings: () -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GameTile(
                name = info.name,
                packageName = info.packageName,
                iconBitmap = icon,
                size = 44.dp,
                cornerRadius = BoostXShapeTokens.GameTileRadius,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = info.name,
                    style = textStyles.cardTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsEsports,
                        contentDescription = null,
                        tint = colors.accentChipText,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = info.modeLabel,
                        style = textStyles.caption.copy(color = colors.accentChipText),
                        maxLines = 1,
                    )
                }
            }
            SmallPillButton(
                label = "Settings",
                onClick = onOpenSettings,
            )
        }
    }
}

@Composable
private fun GameStorageRow(
    info: GameStorageInfo,
    icon: androidx.compose.ui.graphics.ImageBitmap?,
    onActionClick: () -> Unit,
) {
    val textStyles = BoostXTheme.textStyles

    val detailText = if (info.statsAvailable) {
        "${FormatUtils.formatStorageSize(info.totalBytes)} · ${
            FormatUtils.formatStorageSize(info.cacheBytes)
        } cache"
    } else {
        "Open app storage settings"
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GameTile(
                name = info.name,
                packageName = info.packageName,
                iconBitmap = icon,
                size = 44.dp,
                cornerRadius = BoostXShapeTokens.GameTileRadius,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = info.name,
                    style = textStyles.cardTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = detailText,
                    style = textStyles.caption.tabular(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            SmallPillButton(
                label = stringResource(R.string.tools_storage_settings),
                onClick = onActionClick,
            )
        }
    }
}

@Composable
private fun SmallPillButton(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(BoostXShapeTokens.PillShape)
            .background(colors.ghostFill)
            .border(1.dp, colors.hairlineBorder, BoostXShapeTokens.PillShape)
            .focusRing(interactionSource, BoostXShapeTokens.PillShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
            Text(
                text = label,
                style = textStyles.captionMedium.copy(
                    color = if (enabled) colors.textPrimary else colors.textMuted,
                ),
                maxLines = 1,
            )
        }
}

@Composable
private fun BatteryThermalCard(
    battery: BatterySnapshot,
    thermal: ThermalSnapshot,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    val voltageText = if (battery.voltageMv > 0) {
        String.format(java.util.Locale.US, "%.2f V", battery.voltageMv / 1000f)
    } else {
        "--"
    }
    val statusSummary = buildString {
        append(battery.statusLabel)
        if (battery.chargeSource != "On battery") {
            append(" · ")
            append(battery.chargeSource)
        }
        if (battery.isPowerSaveMode) {
            append(" · Power saver")
        }
    }
    val recommendation = when {
        thermal.level >= ThermalLevel.MODERATE || battery.temperatureC >= 40f ->
            "Device is running warm (${FormatUtils.formatTemperatureC(battery.temperatureC)}). Let it cool, reduce brightness, or pause fast charging."
        battery.isCharging && battery.temperatureC >= 37f ->
            "Charging adds heat during play. Unplugging when battery allows helps keep thermals lower."
        battery.isPowerSaveMode ->
            "System Power Saver is active. Android limits background work and may cap peak frame rates."
        battery.percent in 1..20 ->
            "Battery is low (${battery.percent}%). Connect a charger before long matches or lower screen brightness."
        else ->
            "Thermals and battery look normal. Lowering screen brightness saves more battery than background app kills."
    }
    val isWarningState =
        thermal.level >= ThermalLevel.MODERATE || battery.temperatureC >= 40f || battery.percent in 1..20

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${battery.percent}%",
                style = textStyles.heroTitle.tabular(),
            )
            Text(
                text = statusSummary,
                style = textStyles.captionMedium.copy(
                    color = if (battery.isCharging) colors.success else colors.textMuted,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatReadout(
                label = "Temperature",
                value = FormatUtils.formatTemperatureC(battery.temperatureC),
                modifier = Modifier.weight(1f),
            )
            StatReadout(
                label = "Thermal",
                value = thermal.level.label,
                modifier = Modifier.weight(1f),
            )
            StatReadout(
                label = "Health",
                value = battery.healthLabel,
                modifier = Modifier.weight(1f),
            )
            StatReadout(
                label = "Voltage",
                value = voltageText,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(BoostXShapeTokens.GainBannerShape)
                .background(if (isWarningState) BoostXColors.WarningSoft else colors.surface3)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isWarningState) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = colors.warning,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = recommendation,
                style = textStyles.caption.copy(color = colors.textPrimary),
            )
        }
    }
}

@Composable
private fun PrivacyDiagnosticsCard(
    analyticsEnabled: Boolean,
    onToggleAnalytics: (Boolean) -> Unit,
) {
    val textStyles = BoostXTheme.textStyles

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.tools_analytics_title),
                    style = textStyles.cardTitle,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.tools_analytics_desc),
                    style = textStyles.caption,
                )
            }
            BoostXSwitch(
                checked = analyticsEnabled,
                onCheckedChange = onToggleAnalytics,
                contentDescription = stringResource(R.string.tools_analytics_title),
            )
        }
    }
}
