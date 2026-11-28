package com.boostx.app.ui.screens.profiles

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.ScreenLockPortrait
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.boostx.app.R
import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.CleanupRun
import com.boostx.app.domain.model.Game
import com.boostx.app.domain.model.Profile
import com.boostx.app.domain.model.ScreenOrientation
import com.boostx.app.ui.components.BoostXTopBar
import com.boostx.app.ui.components.GameTile
import com.boostx.app.ui.components.GhostButton
import com.boostx.app.ui.components.GlassCard
import com.boostx.app.ui.components.PrimaryButton
import com.boostx.app.ui.components.SettingDivider
import com.boostx.app.ui.components.SwitchRow
import com.boostx.app.ui.components.centeredContentColumn
import com.boostx.app.ui.components.focusRing
import com.boostx.app.ui.theme.BoostXColors
import com.boostx.app.ui.theme.BoostXShapeTokens
import com.boostx.app.ui.theme.BoostXTheme
import com.boostx.app.ui.theme.tabular
import com.boostx.app.util.BoostXPermission
import com.boostx.app.util.FormatUtils
import kotlin.math.roundToInt

@Composable
fun ProfilesScreen(
    uiState: ProfilesUiState,
    isRouteActive: Boolean,
    onRefreshPermissions: () -> Unit,
    onOpenPermissionSettings: (BoostXPermission) -> Unit,
    onProfilePillClick: (Profile) -> Unit,
    onOpenAddCustomProfile: () -> Unit,
    onDeleteCustomProfile: () -> Unit,
    onDndChanged: (Boolean) -> Unit,
    onFreeMemoryChanged: (Boolean) -> Unit,
    onCleanupAggressivenessChanged: (CleanupAggressiveness) -> Unit,
    onOpenKeepRunning: () -> Unit,
    onFloatingStatsChanged: (Boolean) -> Unit,
    onKeepScreenOnChanged: (Boolean) -> Unit,
    onLockBrightnessChanged: (Boolean) -> Unit,
    onBrightnessPercentChanged: (Int) -> Unit,
    onOrientationChanged: (ScreenOrientation) -> Unit,
    onOverheatAlertChanged: (Boolean) -> Unit,
    onOverheatTempChanged: (Int) -> Unit,
    onLowBatteryAlertChanged: (Boolean) -> Unit,
    onLowBatteryPercentChanged: (Int) -> Unit,
    onSelectPingOption: (PingHostOption) -> Unit,
    onCustomPingHostChanged: (String) -> Unit,
    onTestConnectionClick: () -> Unit,
    onOverlayAppearanceChanged: (Float, Float) -> Unit,
    onResetOverlayPosition: () -> Unit,
    onAttemptBack: () -> Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles
    val reduceMotion = BoostXTheme.reduceMotion
    val draft = uiState.draftProfile

    LifecycleResumeEffect(isRouteActive) {
        if (isRouteActive) {
            onRefreshPermissions()
        }
        onPauseOrDispose {}
    }

    BackHandler(enabled = isRouteActive && uiState.hasUnsavedChanges) {
        onAttemptBack()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 196.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item(key = "top_bar") {
            BoostXTopBar()
        }

        item(key = "header") {
            Row(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.nav_profiles),
                    style = textStyles.pageTitle,
                )

                if (!draft.isDefault) {
                    val removeInteraction = remember { MutableInteractionSource() }
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(BoostXShapeTokens.PillShape)
                            .background(colors.ghostFill)
                            .border(1.dp, colors.hairlineBorder, BoostXShapeTokens.PillShape)
                            .focusRing(removeInteraction, BoostXShapeTokens.PillShape)
                            .clickable(
                                interactionSource = removeInteraction,
                                indication = null,
                                role = Role.Button,
                                onClick = onDeleteCustomProfile,
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "Use Default",
                            style = textStyles.captionMedium,
                        )
                    }
                }
            }
        }

        item(key = "profile_selector") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp),
                contentAlignment = Alignment.Center,
            ) {
                LazyRow(
                    modifier = Modifier.centeredContentColumn(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items(
                        items = uiState.profiles,
                        key = { it.id },
                    ) { profile ->
                        SelectablePill(
                            label = profile.name,
                            selected = profile.id == uiState.selectedProfileId,
                            onClick = { onProfilePillClick(profile) },
                        )
                    }

                    if (uiState.gamesWithoutCustomProfile.isNotEmpty()) {
                        item(key = "add_custom_profile") {
                            val addInteraction = remember { MutableInteractionSource() }
                            Row(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(BoostXShapeTokens.PillShape)
                                    .background(colors.ghostFill)
                                    .border(1.dp, colors.hairlineBorder, BoostXShapeTokens.PillShape)
                                    .focusRing(addInteraction, BoostXShapeTokens.PillShape)
                                    .clickable(
                                        interactionSource = addInteraction,
                                        indication = null,
                                        role = Role.Button,
                                        onClick = onOpenAddCustomProfile,
                                    )
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = colors.accentChipText,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = stringResource(R.string.profiles_add_game),
                                    style = textStyles.captionMedium.copy(color = colors.textPrimary),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "group_during_play") {
            ProfileGroupContainer(title = stringResource(R.string.profiles_group_during_play)) {
                SwitchRow(
                    title = stringResource(R.string.profile_dnd_title),
                    description = stringResource(R.string.profile_dnd_desc),
                    checked = draft.dnd && uiState.dndGranted,
                    onCheckedChange = onDndChanged,
                    enabled = uiState.dndGranted,
                    icon = Icons.Rounded.NotificationsOff,
                )

                InlinePermissionNotice(
                    visible = !uiState.dndGranted,
                    message = "Do not disturb is disabled until access is allowed.",
                    onOpenSettings = { onOpenPermissionSettings(BoostXPermission.DND_ACCESS) },
                )

                SettingDivider()

                SwitchRow(
                    title = stringResource(R.string.profile_memory_title),
                    description = stringResource(R.string.profile_memory_desc),
                    checked = draft.freeMemory,
                    onCheckedChange = onFreeMemoryChanged,
                    icon = Icons.Rounded.Memory,
                )

                AnimatedVisibility(
                    visible = draft.freeMemory,
                    enter = if (reduceMotion) fadeIn() else fadeIn() + expandVertically(),
                    exit = if (reduceMotion) fadeOut() else fadeOut() + shrinkVertically(),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ProfileMemoryCleanupControls(
                            selected = draft.cleanupAggressiveness,
                            usageAccessGranted = uiState.usageAccessGranted,
                            protectedAppsCount = uiState.protectedAppsCount,
                            onSelectAggressiveness = onCleanupAggressivenessChanged,
                            onOpenKeepRunning = onOpenKeepRunning,
                            onOpenUsageAccessSettings = {
                                onOpenPermissionSettings(BoostXPermission.USAGE_ACCESS)
                            },
                        )
                        LastMemoryBoostBanner(run = uiState.latestCleanupRun)
                    }
                }

                SettingDivider()

                SwitchRow(
                    title = stringResource(R.string.profile_overlay_title),
                    description = stringResource(R.string.profile_overlay_desc),
                    checked = draft.floatingStats && uiState.overlayGranted,
                    onCheckedChange = onFloatingStatsChanged,
                    enabled = uiState.overlayGranted,
                    icon = Icons.Rounded.Layers,
                )

                InlinePermissionNotice(
                    visible = !uiState.overlayGranted,
                    message = "Floating stats are disabled until overlay access is allowed.",
                    onOpenSettings = { onOpenPermissionSettings(BoostXPermission.OVERLAY) },
                )

                AnimatedVisibility(
                    visible = draft.floatingStats && uiState.overlayGranted,
                    enter = if (reduceMotion) fadeIn() else fadeIn() + expandVertically(),
                    exit = if (reduceMotion) fadeOut() else fadeOut() + shrinkVertically(),
                ) {
                    OverlayAppearanceControls(
                        scale = uiState.overlayConfig.scale,
                        alpha = uiState.overlayConfig.alpha,
                        onScaleChange = { newScale ->
                            onOverlayAppearanceChanged(newScale, uiState.overlayConfig.alpha)
                        },
                        onAlphaChange = { newAlpha ->
                            onOverlayAppearanceChanged(uiState.overlayConfig.scale, newAlpha)
                        },
                        onResetPosition = onResetOverlayPosition,
                    )
                }
            }
        }

        item(key = "group_screen") {
            ProfileGroupContainer(title = stringResource(R.string.profiles_group_screen)) {
                SwitchRow(
                    title = stringResource(R.string.profile_keep_awake_title),
                    description = stringResource(R.string.profile_keep_awake_desc),
                    checked = draft.keepScreenOn,
                    onCheckedChange = onKeepScreenOnChanged,
                    icon = Icons.Rounded.ScreenLockPortrait,
                )

                SettingDivider()

                SwitchRow(
                    title = stringResource(R.string.profile_brightness_title),
                    description = stringResource(R.string.profile_brightness_desc),
                    checked = draft.lockBrightness && uiState.writeSettingsGranted,
                    onCheckedChange = onLockBrightnessChanged,
                    enabled = uiState.writeSettingsGranted,
                    icon = Icons.Rounded.Brightness6,
                )

                InlinePermissionNotice(
                    visible = !uiState.writeSettingsGranted,
                    message = "Brightness and rotation lock are disabled until system settings access is allowed.",
                    onOpenSettings = { onOpenPermissionSettings(BoostXPermission.WRITE_SETTINGS) },
                )

                AnimatedVisibility(
                    visible = draft.lockBrightness && uiState.writeSettingsGranted,
                    enter = if (reduceMotion) fadeIn() else fadeIn() + expandVertically(),
                    exit = if (reduceMotion) fadeOut() else fadeOut() + shrinkVertically(),
                ) {
                    BrightnessAndOrientationControls(
                        brightnessPercent = draft.brightnessPercent,
                        orientation = draft.orientation,
                        onBrightnessChange = onBrightnessPercentChanged,
                        onOrientationChange = onOrientationChanged,
                    )
                }
            }
        }

        item(key = "group_protection") {
            ProfileGroupContainer(title = stringResource(R.string.profiles_group_protection)) {
                SwitchRow(
                    title = stringResource(R.string.profile_overheat_title),
                    description = stringResource(
                        R.string.profile_overheat_desc,
                        draft.overheatTempC,
                    ),
                    checked = draft.overheatAlert,
                    onCheckedChange = onOverheatAlertChanged,
                    icon = Icons.Rounded.Thermostat,
                )

                AnimatedVisibility(
                    visible = draft.overheatAlert,
                    enter = if (reduceMotion) fadeIn() else fadeIn() + expandVertically(),
                    exit = if (reduceMotion) fadeOut() else fadeOut() + shrinkVertically(),
                ) {
                    ThresholdSliderBlock(
                        label = stringResource(R.string.profile_overheat_threshold),
                        valueText = "${draft.overheatTempC}°C",
                        value = draft.overheatTempC.toFloat(),
                        valueRange = 36f..48f,
                        steps = 11,
                        onValueChange = { onOverheatTempChanged(it.roundToInt()) },
                    )
                }

                SettingDivider()

                SwitchRow(
                    title = stringResource(R.string.profile_low_battery_title),
                    description = stringResource(
                        R.string.profile_low_battery_desc,
                        draft.lowBatteryPercent,
                    ),
                    checked = draft.lowBatteryAlert,
                    onCheckedChange = onLowBatteryAlertChanged,
                    icon = Icons.Rounded.BatteryAlert,
                )

                AnimatedVisibility(
                    visible = draft.lowBatteryAlert,
                    enter = if (reduceMotion) fadeIn() else fadeIn() + expandVertically(),
                    exit = if (reduceMotion) fadeOut() else fadeOut() + shrinkVertically(),
                ) {
                    ThresholdSliderBlock(
                        label = stringResource(R.string.profile_low_battery_threshold),
                        valueText = "${draft.lowBatteryPercent}%",
                        value = draft.lowBatteryPercent.toFloat(),
                        valueRange = 10f..40f,
                        steps = 5,
                        onValueChange = { onLowBatteryPercentChanged(it.roundToInt()) },
                    )
                }

                InlinePermissionNotice(
                    visible = (draft.overheatAlert || draft.lowBatteryAlert) &&
                        !uiState.notificationsGranted,
                    message = "Notifications are off — thermal and battery warnings show only in the overlay.",
                    onOpenSettings = { onOpenPermissionSettings(BoostXPermission.NOTIFICATIONS) },
                )
            }
        }

        item(key = "group_connection") {
            ConnectionCheckCard(
                pingHost = draft.pingHost,
                selectedOption = uiState.pingHostOption,
                connectionCheck = uiState.connectionCheck,
                onSelectOption = onSelectPingOption,
                onCustomHostChange = onCustomPingHostChanged,
                onTestNow = onTestConnectionClick,
            )
        }
    }
}

@Composable
private fun ProfileGroupContainer(
    title: String,
    content: @Composable () -> Unit,
) {
    val textStyles = BoostXTheme.textStyles

    Column(
        modifier = Modifier
            .centeredContentColumn()
            .padding(start = 16.dp, end = 16.dp, bottom = 18.dp),
    ) {
        Text(
            text = title,
            style = textStyles.captionMedium,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
        )

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(0.dp),
        ) {
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileMemoryCleanupControls(
    selected: CleanupAggressiveness,
    usageAccessGranted: Boolean,
    protectedAppsCount: Int,
    onSelectAggressiveness: (CleanupAggressiveness) -> Unit,
    onOpenKeepRunning: () -> Unit,
    onOpenUsageAccessSettings: () -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles
    val keepInteraction = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "Cleanup strength",
            style = textStyles.caption,
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CleanupAggressiveness.entries.forEach { option ->
                SelectablePill(
                    label = option.label,
                    selected = selected == option,
                    onClick = { onSelectAggressiveness(option) },
                )
            }
        }

        Text(
            text = selected.description,
            style = textStyles.caption,
        )

        if (selected == CleanupAggressiveness.STRONG) {
            Text(
                text = stringResource(R.string.memory_strong_warning),
                style = textStyles.caption.copy(color = colors.warning),
            )
        }

        if (!usageAccessGranted && selected != CleanupAggressiveness.STRONG) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(BoostXShapeTokens.GainBannerShape)
                    .background(BoostXColors.WarningSoft)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.memory_usage_access_notice),
                    style = textStyles.caption.copy(color = colors.textPrimary),
                    modifier = Modifier.weight(1f),
                )
                SelectablePill(
                    label = stringResource(R.string.action_turn_on_in_settings),
                    selected = false,
                    onClick = onOpenUsageAccessSettings,
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clip(BoostXShapeTokens.GainBannerShape)
                .background(colors.surface1.copy(alpha = 0.72f))
                .border(1.dp, colors.hairlineBorder, BoostXShapeTokens.GainBannerShape)
                .focusRing(keepInteraction, BoostXShapeTokens.GainBannerShape)
                .clickable(
                    interactionSource = keepInteraction,
                    indication = null,
                    role = Role.Button,
                    onClick = onOpenKeepRunning,
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = colors.accentChipText,
                modifier = Modifier.size(18.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.keep_running_title),
                    style = textStyles.captionMedium.copy(color = colors.textPrimary),
                )
                Text(
                    text = FormatUtils.formatProtectedAppsCount(protectedAppsCount),
                    style = textStyles.caption.tabular(),
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun LastMemoryBoostBanner(run: CleanupRun?) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    val (bannerBg, textColor, summaryText) = when {
        run == null -> Triple(
            colors.surface3.copy(alpha = 0.65f),
            colors.textMuted,
            "No memory boost recorded yet",
        )
        run.freedMb <= 0L -> Triple(
            colors.surface3.copy(alpha = 0.65f),
            colors.textMuted,
            "${FormatUtils.formatMemoryAmountMb(run.availableBeforeMb)} → ${
                FormatUtils.formatMemoryAmountMb(run.availableAfterMb)
            } avail · ${FormatUtils.formatFreedDelta(run.freedMb)}",
        )
        else -> Triple(
            BoostXColors.SuccessSoft,
            colors.success,
            "${FormatUtils.formatMemoryAmountMb(run.availableBeforeMb)} → ${
                FormatUtils.formatMemoryAmountMb(run.availableAfterMb)
            } avail · ${FormatUtils.formatMemoryAmountMb(run.freedMb)} freed",
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(BoostXShapeTokens.GainBannerShape)
                .background(bannerBg)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Last boost",
                style = textStyles.captionMedium.copy(color = textColor),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = summaryText,
                style = textStyles.captionMedium.tabular().copy(color = textColor),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BrightnessAndOrientationControls(
    brightnessPercent: Int,
    orientation: ScreenOrientation,
    onBrightnessChange: (Int) -> Unit,
    onOrientationChange: (ScreenOrientation) -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.profile_brightness_label),
                style = textStyles.caption,
            )
            Text(
                text = "$brightnessPercent%",
                style = textStyles.captionMedium.tabular().copy(color = colors.textPrimary),
            )
        }

        Slider(
            value = brightnessPercent.toFloat(),
            onValueChange = { onBrightnessChange(it.roundToInt()) },
            valueRange = 10f..100f,
            colors = SliderDefaults.colors(
                thumbColor = colors.accent,
                activeTrackColor = colors.accent,
                inactiveTrackColor = colors.surface3,
            ),
        )

        Text(
            text = stringResource(R.string.profile_rotation_label),
            style = textStyles.caption,
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ScreenOrientation.entries.forEach { option ->
                SelectablePill(
                    label = option.label,
                    selected = orientation == option,
                    onClick = { onOrientationChange(option) },
                )
            }
        }
    }
}

@Composable
private fun OverlayAppearanceControls(
    scale: Float,
    alpha: Float,
    onScaleChange: (Float) -> Unit,
    onAlphaChange: (Float) -> Unit,
    onResetPosition: () -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Overlay size",
                style = textStyles.caption,
            )
            Text(
                text = "${(scale * 100f).roundToInt()}%",
                style = textStyles.captionMedium.tabular().copy(color = colors.textPrimary),
            )
        }
        Slider(
            value = scale,
            onValueChange = onScaleChange,
            valueRange = 0.8f..1.25f,
            colors = SliderDefaults.colors(
                thumbColor = colors.accent,
                activeTrackColor = colors.accent,
                inactiveTrackColor = colors.surface3,
            ),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Overlay opacity",
                style = textStyles.caption,
            )
            Text(
                text = "${(alpha * 100f).roundToInt()}%",
                style = textStyles.captionMedium.tabular().copy(color = colors.textPrimary),
            )
        }
        Slider(
            value = alpha,
            onValueChange = onAlphaChange,
            valueRange = 0.55f..1.0f,
            colors = SliderDefaults.colors(
                thumbColor = colors.accent,
                activeTrackColor = colors.accent,
                inactiveTrackColor = colors.surface3,
            ),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Drag the floating pill during a session to reposition.",
                style = textStyles.caption,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            SelectablePill(
                label = "Reset position",
                selected = false,
                onClick = onResetPosition,
            )
        }
    }
}

@Composable
private fun ThresholdSliderBlock(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = textStyles.caption,
            )
            Text(
                text = valueText,
                style = textStyles.captionMedium.tabular().copy(color = colors.textPrimary),
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = colors.accent,
                activeTrackColor = colors.accent,
                inactiveTrackColor = colors.surface3,
            ),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConnectionCheckCard(
    pingHost: String,
    selectedOption: PingHostOption,
    connectionCheck: ConnectionCheckState,
    onSelectOption: (PingHostOption) -> Unit,
    onCustomHostChange: (String) -> Unit,
    onTestNow: () -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles
    val focusManager = LocalFocusManager.current
    var hostFieldFocused by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .centeredContentColumn()
            .padding(start = 16.dp, end = 16.dp, bottom = 18.dp),
    ) {
        Text(
            text = stringResource(R.string.profiles_group_connection),
            style = textStyles.captionMedium,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
        )

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.profile_ping_title),
                style = textStyles.cardTitle,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.profile_ping_desc),
                style = textStyles.caption,
            )

            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SelectablePill(
                    label = "Google · 8.8.8.8",
                    selected = selectedOption == PingHostOption.GOOGLE,
                    onClick = { onSelectOption(PingHostOption.GOOGLE) },
                )
                SelectablePill(
                    label = "Cloudflare · 1.1.1.1",
                    selected = selectedOption == PingHostOption.CLOUDFLARE,
                    onClick = { onSelectOption(PingHostOption.CLOUDFLARE) },
                )
                SelectablePill(
                    label = "Custom",
                    selected = selectedOption == PingHostOption.CUSTOM,
                    onClick = { onSelectOption(PingHostOption.CUSTOM) },
                )
            }

            if (selectedOption == PingHostOption.CUSTOM) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(BoostXShapeTokens.PillShape)
                        .background(colors.background.copy(alpha = 0.65f))
                        .border(
                            width = 1.dp,
                            color = if (hostFieldFocused) colors.accent else colors.hairlineBorder,
                            shape = BoostXShapeTokens.PillShape,
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (pingHost.isEmpty()) {
                        Text(
                            text = "Enter IP or hostname (e.g. 1.1.1.1)",
                            style = textStyles.body.copy(color = colors.textMuted),
                        )
                    }
                    BasicTextField(
                        value = pingHost,
                        onValueChange = onCustomHostChange,
                        singleLine = true,
                        textStyle = textStyles.body.copy(color = colors.textPrimary),
                        cursorBrush = SolidColor(colors.accent),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { hostFieldFocused = it.isFocused }
                            .semantics { contentDescription = "Custom ping server" },
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    when (connectionCheck) {
                        ConnectionCheckState.Idle -> {
                            Text(
                                text = stringResource(R.string.profile_ping_not_tested),
                                style = textStyles.caption,
                            )
                        }
                        is ConnectionCheckState.Testing -> {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularProgressIndicator(
                                    color = colors.accent,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "Testing ${connectionCheck.host}…",
                                    style = textStyles.caption,
                                )
                            }
                        }
                        is ConnectionCheckState.Completed -> {
                            val res = connectionCheck.result
                            if (res.avgLatencyMs != null) {
                                Text(
                                    text = "${res.avgLatencyMs} ms",
                                    style = textStyles.kpiValue,
                                )
                                Text(
                                    text = buildString {
                                        append("${res.packetLossPercent}% packet loss")
                                        res.jitterMs?.let { append(" · $it ms jitter") }
                                    },
                                    style = textStyles.caption.tabular(),
                                )
                            } else {
                                Text(
                                    text = "${res.packetLossPercent}% packet loss",
                                    style = textStyles.bodyMedium.copy(color = colors.error),
                                )
                                Text(
                                    text = res.errorMessage ?: "Server did not respond.",
                                    style = textStyles.caption,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                val testInteraction = remember { MutableInteractionSource() }
                val testing = connectionCheck is ConnectionCheckState.Testing
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(BoostXShapeTokens.PillShape)
                        .background(colors.ghostFill)
                        .border(1.dp, colors.hairlineBorder, BoostXShapeTokens.PillShape)
                        .focusRing(testInteraction, BoostXShapeTokens.PillShape)
                        .clickable(
                            interactionSource = testInteraction,
                            indication = null,
                            enabled = !testing,
                            role = Role.Button,
                            onClick = onTestNow,
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.profile_ping_test_now),
                        style = textStyles.captionMedium.copy(color = colors.textPrimary),
                    )
                }
            }
        }
    }
}

@Composable
private fun InlinePermissionNotice(
    visible: Boolean,
    message: String,
    onOpenSettings: () -> Unit,
) {
    if (!visible) return
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
            .clip(BoostXShapeTokens.GainBannerShape)
            .background(BoostXColors.WarningSoft)
            .padding(horizontal = 12.dp, vertical = 10.dp),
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
            text = message,
            style = textStyles.caption.copy(color = colors.textPrimary),
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .clip(BoostXShapeTokens.PillShape)
                .background(colors.surface2)
                .border(1.dp, colors.warning.copy(alpha = 0.5f), BoostXShapeTokens.PillShape)
                .focusRing(interactionSource, BoostXShapeTokens.PillShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onOpenSettings,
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

@Composable
fun SelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(BoostXShapeTokens.PillShape)
            .background(
                if (selected) colors.accent.copy(alpha = 0.16f) else colors.surface1,
            )
            .border(
                width = 1.dp,
                color = if (selected) colors.accent.copy(alpha = 0.55f) else colors.hairlineBorder,
                shape = BoostXShapeTokens.PillShape,
            )
            .focusRing(interactionSource, BoostXShapeTokens.PillShape)
            .semantics { this.selected = selected }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = 15.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = textStyles.captionMedium.copy(
                color = if (selected) Color.White else colors.textMuted,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Sticky bottom bar rendered above GlassNavBar for Reset and Save profile actions.
 */
@Composable
fun ProfilesStickyActionBar(
    hasUnsavedChanges: Boolean,
    onReset: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BoostXTheme.colors

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        colors.background.copy(alpha = 0.86f),
                        colors.background.copy(alpha = 0.96f),
                    ),
                ),
            )
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 84.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.centeredContentColumn(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GhostButton(
                text = stringResource(R.string.action_reset),
                enabled = hasUnsavedChanges,
                onClick = onReset,
            )
            PrimaryButton(
                text = stringResource(R.string.action_save_profile),
                enabled = hasUnsavedChanges,
                onClick = onSave,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun UnsavedProfileChangesDialog(
    profileName: String,
    onDismissKeepEditing: () -> Unit,
    onDiscard: () -> Unit,
    onSaveAndLeave: () -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    Dialog(onDismissRequest = onDismissKeepEditing) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
        ) {
            Text(
                text = stringResource(R.string.profiles_unsaved_title),
                style = textStyles.heroTitle,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.profiles_unsaved_body, profileName),
                style = textStyles.body.copy(color = colors.textMuted),
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GhostButton(
                    text = stringResource(R.string.action_discard),
                    onClick = onDiscard,
                    modifier = Modifier.weight(1f),
                )
                PrimaryButton(
                    text = stringResource(R.string.action_save),
                    onClick = onSaveAndLeave,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            GhostButton(
                text = stringResource(R.string.action_keep_editing),
                onClick = onDismissKeepEditing,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun AddGameProfileSheetBody(
    games: List<Game>,
    onSelectGame: (Game) -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    if (games.isEmpty()) {
        Text(
            text = "All games in your library already have custom profiles.",
            style = textStyles.body.copy(color = colors.textMuted),
        )
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 320.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(
                items = games,
                key = { it.packageName },
            ) { game ->
                val interactionSource = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surface1.copy(alpha = 0.72f))
                        .border(1.dp, colors.hairlineBorder, RoundedCornerShape(16.dp))
                        .focusRing(interactionSource, RoundedCornerShape(16.dp))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Button,
                            onClick = { onSelectGame(game) },
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GameTile(
                        name = game.name,
                        packageName = game.packageName,
                        size = 42.dp,
                        cornerRadius = 13.dp,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = game.name,
                            style = textStyles.cardTitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Create custom profile from Default",
                            style = textStyles.caption,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
