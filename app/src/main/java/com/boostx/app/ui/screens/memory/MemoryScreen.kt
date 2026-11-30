package com.boostx.app.ui.screens.memory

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.boostx.app.R
import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.CleanupMode
import com.boostx.app.domain.model.CleanupResult
import com.boostx.app.domain.model.CleanupRun
import com.boostx.app.domain.model.MemoryPressure
import com.boostx.app.domain.model.MemorySnapshot
import com.boostx.app.domain.model.SessionMemorySample
import com.boostx.app.domain.model.ShizukuAvailability
import com.boostx.app.ui.components.BoostXSwitch
import com.boostx.app.ui.components.GameTile
import com.boostx.app.ui.components.GhostButton
import com.boostx.app.ui.components.GlassCard
import com.boostx.app.ui.components.HeroGlassCard
import com.boostx.app.ui.components.PrimaryButton
import com.boostx.app.ui.components.SessionMemoryTrendChart
import com.boostx.app.ui.components.StatProgressBar
import com.boostx.app.ui.components.centeredContentColumn
import com.boostx.app.ui.components.focusRing
import com.boostx.app.ui.theme.BoostXColors
import com.boostx.app.ui.theme.BoostXShapeTokens
import com.boostx.app.ui.theme.BoostXTheme
import com.boostx.app.ui.theme.PlusJakartaSansFontFamily
import com.boostx.app.ui.theme.tabular
import com.boostx.app.util.FormatUtils
import kotlin.math.roundToInt

@Composable
fun MemoryScreen(
    uiState: MemoryUiState,
    isRouteActive: Boolean,
    onSetScreenVisible: (Boolean) -> Unit,
    onBackClick: () -> Unit,
    onCleanNowClick: () -> Unit,
    onSelectAggressiveness: (CleanupAggressiveness) -> Unit,
    onOpenKeepRunning: () -> Unit,
    onOpenUsageAccessSettings: () -> Unit,
    modifier: Modifier = Modifier,
    onSetupShizukuClick: () -> Unit = {},
    onToggleShizukuMode: (Boolean) -> Unit = {},
    onRequestShizukuPermission: () -> Unit = {},
    onOpenShizukuApp: () -> Unit = {},
    onOpenDeveloperSettings: () -> Unit = {},
    onRefreshShizukuAndTopUsers: () -> Unit = {},
    onCloseTopMemoryUser: (String) -> Unit = {},
    onToggleKeepApp: (String, Boolean) -> Unit = { _, _ -> },
    onRefreshRecentApps: () -> Unit = {},
    onOpenAppSettings: (String) -> Unit = {},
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
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier
                    .centeredContentColumn()
                    .statusBarsPadding()
                    .padding(top = 12.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val backInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.ghostFill)
                        .border(1.dp, colors.hairlineBorder, CircleShape)
                        .focusRing(backInteraction, CircleShape)
                        .semantics { contentDescription = "Back" }
                        .clickable(
                            interactionSource = backInteraction,
                            indication = null,
                            role = Role.Button,
                            onClick = onBackClick,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Text(
                    text = stringResource(R.string.memory_title),
                    style = textStyles.pageTitle,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // 1. Memory status glass card
        item(key = "memory_status_card") {
            Box(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(bottom = 14.dp),
            ) {
                MemoryStatusCard(snapshot = uiState.snapshot)
            }
        }

        // 2. Clean memory now CTA + progress / cooldown / result card
        item(key = "clean_action") {
            Column(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val buttonText = when {
                    uiState.isCleaning -> stringResource(R.string.memory_cleaning_progress)
                    uiState.cooldownSecondsRemaining > 0 -> {
                        uiState.cooldownMessage
                            ?: "Just cleaned. Try again in ${uiState.cooldownSecondsRemaining} s"
                    }
                    else -> stringResource(R.string.memory_clean_now)
                }

                PrimaryButton(
                    text = buttonText,
                    leadingIcon = if (uiState.isCleaning) null else Icons.Rounded.CleaningServices,
                    enabled = !uiState.isCleaning && uiState.cooldownSecondsRemaining == 0,
                    onClick = onCleanNowClick,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (
                    uiState.shizukuModeEnabled &&
                    uiState.shizukuAvailability == ShizukuAvailability.READY &&
                    !uiState.isCleaning
                ) {
                    Text(
                        text = "Shizuku mode active · uses stronger force-stop while protecting keep-list apps.",
                        style = textStyles.caption.copy(color = colors.accentChipText),
                    )
                }

                if (uiState.isCleaning) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(
                                color = colors.accent,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(R.string.memory_cleaning_detail),
                                style = textStyles.caption.copy(color = colors.textPrimary),
                            )
                        }
                    }
                }

                uiState.cleanupErrorMessage?.let { errorMsg ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(BoostXShapeTokens.GainBannerShape)
                            .background(BoostXColors.WarningSoft)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = colors.warning,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = errorMsg,
                            style = textStyles.caption.copy(color = colors.textPrimary),
                        )
                    }
                }

                uiState.lastCleanupResult?.let { result ->
                    CleanupResultCard(result = result)
                }
            }
        }

        // 3. Aggressiveness segmented control
        item(key = "aggressiveness_section") {
            Box(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(bottom = 12.dp),
            ) {
                AggressivenessControlCard(
                    selected = uiState.selectedAggressiveness,
                    usageAccessGranted = uiState.usageAccessGranted,
                    onSelect = onSelectAggressiveness,
                    onOpenUsageAccessSettings = onOpenUsageAccessSettings,
                )
            }
        }

        // 4. Keep running row
        item(key = "keep_running_row") {
            Box(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(bottom = 24.dp),
            ) {
                KeepRunningEntryRow(
                    protectedCount = uiState.protectedAppsCount,
                    onClick = onOpenKeepRunning,
                )
            }
        }

        // 5. Top memory users section (Shizuku mode, off by default with locked state)
        item(key = "top_memory_users_header") {
            Row(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.memory_top_users),
                    style = textStyles.sectionTitle,
                )
                if (uiState.shizukuModeEnabled) {
                    ShizukuTagBadge()
                }
            }
        }

        if (!uiState.shizukuModeEnabled && !uiState.isShizukuSetupExpanded) {
            item(key = "top_memory_users_locked") {
                Box(
                    modifier = Modifier
                        .centeredContentColumn()
                        .padding(bottom = 24.dp),
                ) {
                    ShizukuLockedCard(onSetupClick = onSetupShizukuClick)
                }
            }
        } else {
            item(key = "shizuku_status_card") {
                Box(
                    modifier = Modifier
                        .centeredContentColumn()
                        .padding(bottom = 10.dp),
                ) {
                    ShizukuModeControlCard(
                        enabled = uiState.shizukuModeEnabled,
                        availability = uiState.shizukuAvailability,
                        isRefreshing = uiState.isLoadingTopMemoryUsers,
                        actionMessage = uiState.shizukuActionMessage,
                        errorMessage = uiState.topMemoryUsersError,
                        onToggleEnabled = onToggleShizukuMode,
                        onOpenShizukuApp = onOpenShizukuApp,
                        onOpenDeveloperSettings = onOpenDeveloperSettings,
                        onRequestPermission = onRequestShizukuPermission,
                        onRefresh = onRefreshShizukuAndTopUsers,
                    )
                }
            }

            if (uiState.shizukuModeEnabled && uiState.shizukuAvailability == ShizukuAvailability.READY) {
                when {
                    uiState.isLoadingTopMemoryUsers && uiState.topMemoryUsers.isEmpty() -> {
                        item(key = "top_users_loading") {
                            Box(
                                modifier = Modifier
                                    .centeredContentColumn()
                                    .padding(bottom = 24.dp),
                            ) {
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(14.dp),
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        CircularProgressIndicator(
                                            color = colors.accent,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = "Reading process memory via Shizuku…",
                                            style = textStyles.caption.copy(color = colors.textPrimary),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    uiState.topMemoryUsers.isEmpty() && uiState.topMemoryUsersError == null -> {
                        item(key = "top_users_empty") {
                            Box(
                                modifier = Modifier
                                    .centeredContentColumn()
                                    .padding(bottom = 24.dp),
                            ) {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "No background user apps above 0 MB. Protected apps are excluded.",
                                        style = textStyles.body.copy(color = colors.textMuted),
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        items(
                            items = uiState.topMemoryUsers,
                            key = { "top_user_${it.packageName}" },
                        ) { appItem ->
                            Box(
                                modifier = Modifier
                                    .centeredContentColumn()
                                    .padding(bottom = 8.dp),
                            ) {
                                TopMemoryUserRow(
                                    item = appItem,
                                    onCloseClick = { onCloseTopMemoryUser(appItem.packageName) },
                                )
                            }
                        }
                        item(key = "top_users_bottom_spacer") {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            } else {
                item(key = "shizuku_setup_spacer") {
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }

        // 6. Recent cleanups list from Room
        item(key = "recent_cleanups_header") {
            Box(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(bottom = 10.dp),
            ) {
                Text(
                    text = stringResource(R.string.memory_recent_cleanups),
                    style = textStyles.sectionTitle,
                )
            }
        }

        if (uiState.recentCleanups.isEmpty()) {
            item(key = "recent_cleanups_empty") {
                Box(
                    modifier = Modifier
                        .centeredContentColumn()
                        .padding(bottom = 24.dp),
                ) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.memory_recent_cleanups_empty),
                            style = textStyles.body.copy(color = colors.textMuted),
                        )
                    }
                }
            }
        } else {
            items(
                items = uiState.recentCleanups,
                key = { "run_${it.id}" },
            ) { run ->
                Box(
                    modifier = Modifier
                        .centeredContentColumn()
                        .padding(bottom = 8.dp),
                ) {
                    RecentCleanupRow(run = run)
                }
            }
            item(key = "recent_cleanups_spacer") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // 7. Memory timeline chart for the last session
        item(key = "session_timeline_header") {
            Box(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(bottom = 10.dp),
            ) {
                Text(
                    text = stringResource(R.string.memory_session_timeline),
                    style = textStyles.sectionTitle,
                )
            }
        }

        item(key = "session_timeline_card") {
            Box(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(bottom = 24.dp),
            ) {
                if (uiState.lastSessionSamples.isEmpty()) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.memory_session_timeline_empty),
                            style = textStyles.body.copy(color = colors.textMuted),
                        )
                    }
                } else {
                    SessionMemoryTimelineCard(samples = uiState.lastSessionSamples)
                }
            }
        }

        // 8. Shizuku-free native Recent app activity (via UsageStatsManager)
        item(key = "recent_activity_header") {
            Row(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.memory_recent_activity),
                    style = textStyles.sectionTitle,
                    modifier = Modifier.weight(1f),
                )
                if (uiState.usageAccessGranted) {
                    GhostButton(
                        text = "Refresh",
                        leadingIcon = Icons.Rounded.Refresh,
                        enabled = !uiState.isLoadingRecentApps,
                        onClick = onRefreshRecentApps,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }

        when {
            !uiState.usageAccessGranted -> {
                item(key = "recent_activity_usage_prompt") {
                    Box(modifier = Modifier.centeredContentColumn()) {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = stringResource(R.string.memory_recent_activity_usage_prompt),
                                style = textStyles.body.copy(color = colors.textPrimary),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            GhostButton(
                                text = stringResource(R.string.action_turn_on_in_settings),
                                onClick = onOpenUsageAccessSettings,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }

            uiState.isLoadingRecentApps && uiState.recentAppUsages.isEmpty() -> {
                item(key = "recent_activity_loading") {
                    Box(modifier = Modifier.centeredContentColumn()) {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(14.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularProgressIndicator(
                                    color = colors.accent,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Reading recent app activity…",
                                    style = textStyles.caption.copy(color = colors.textPrimary),
                                )
                            }
                        }
                    }
                }
            }

            uiState.recentAppUsages.isEmpty() -> {
                item(key = "recent_activity_empty") {
                    Box(modifier = Modifier.centeredContentColumn()) {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = stringResource(R.string.memory_recent_activity_empty),
                                style = textStyles.body.copy(color = colors.textMuted),
                            )
                        }
                    }
                }
            }

            else -> {
                item(key = "recent_activity_desc") {
                    Box(
                        modifier = Modifier
                            .centeredContentColumn()
                            .padding(bottom = 10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.memory_recent_activity_desc),
                            style = textStyles.caption,
                        )
                    }
                }

                items(
                    items = uiState.recentAppUsages,
                    key = { "recent_app_${it.packageName}" },
                ) { appUsage ->
                    Box(
                        modifier = Modifier
                            .centeredContentColumn()
                            .padding(bottom = 8.dp),
                    ) {
                        RecentAppUsageRow(
                            item = appUsage,
                            onToggleKeep = { keep -> onToggleKeepApp(appUsage.packageName, keep) },
                            onOpenAppSettings = { onOpenAppSettings(appUsage.packageName) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryStatusCard(snapshot: MemorySnapshot) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    val hasMeasuredTotal = snapshot.totalBytes > 0L
    val usedText = if (hasMeasuredTotal) {
        FormatUtils.formatMemoryGb(snapshot.usedBytes)
    } else {
        "--"
    }
    val totalText = if (hasMeasuredTotal) {
        "of ${FormatUtils.formatTotalMemoryGb(snapshot.totalBytes)}"
    } else {
        "GB"
    }
    val availableText = if (hasMeasuredTotal) {
        "${FormatUtils.formatMemoryAmountMb(snapshot.availableMb)} available"
    } else {
        "Measuring memory…"
    }

    HeroGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "RAM used",
                    style = textStyles.caption,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = usedText,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        lineHeight = 36.sp,
                        color = colors.textPrimary,
                        style = textStyles.statValue.copy(fontSize = 32.sp, lineHeight = 36.sp),
                    )
                    Text(
                        text = totalText,
                        style = textStyles.bodyMedium.copy(color = colors.textMuted),
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
            }

            PressurePill(pressure = snapshot.pressure)
        }

        Spacer(modifier = Modifier.height(14.dp))

        StatProgressBar(
            progress = snapshot.usedPercent,
            height = 8.dp,
            contentDescription = "Memory used ${(snapshot.usedPercent * 100f).roundToInt()} percent",
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = availableText,
                style = textStyles.captionMedium.tabular().copy(color = colors.textPrimary),
            )
            snapshot.ownFootprintMb?.let { ownMb ->
                Text(
                    text = "BoostX uses $ownMb MB",
                    style = textStyles.caption.tabular(),
                )
            }
        }

        val extras = buildList {
            snapshot.cachedMb?.let { add("Cached ${FormatUtils.formatMemoryAmountMb(it)}") }
            val swapTotal = snapshot.swapTotalMb
            val swapUsed = snapshot.swapUsedMb
            if (swapTotal != null && swapTotal > 0L && swapUsed != null) {
                add(
                    "Swap ${FormatUtils.formatMemoryAmountMb(swapUsed)} / ${
                        FormatUtils.formatMemoryAmountMb(swapTotal)
                    }",
                )
            }
        }
        if (extras.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = extras.joinToString(" · "),
                style = textStyles.caption.tabular(),
            )
        }
    }
}

@Composable
fun PressurePill(
    pressure: MemoryPressure,
    modifier: Modifier = Modifier,
) {
    val textStyles = BoostXTheme.textStyles
    val (bgColor, dotColor, textColor) = when (pressure) {
        MemoryPressure.COMFORTABLE -> Triple(
            BoostXColors.SuccessSoft,
            BoostXColors.Success,
            BoostXColors.Success,
        )
        MemoryPressure.TIGHT -> Triple(
            BoostXColors.WarningSoft,
            BoostXColors.Warning,
            BoostXColors.Warning,
        )
        MemoryPressure.CRITICAL -> Triple(
            BoostXColors.ErrorSoft,
            BoostXColors.Error,
            BoostXColors.Error,
        )
    }

    Row(
        modifier = modifier
            .clip(BoostXShapeTokens.PillShape)
            .background(bgColor)
            .border(1.dp, dotColor.copy(alpha = 0.35f), BoostXShapeTokens.PillShape)
            .semantics(mergeDescendants = true) {
                contentDescription = "Memory pressure: ${pressure.label}"
            }
            .padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Text(
            text = pressure.label,
            style = textStyles.captionMedium.copy(color = textColor),
            maxLines = 1,
        )
    }
}

@Composable
private fun CleanupResultCard(result: CleanupResult) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    val freedHeadline = when {
        result.freedMb >= 1024L -> "Freed ${FormatUtils.formatMbAsGb(result.freedMb)} GB"
        result.freedMb > 0L -> "Freed ${result.freedMb} MB"
        result.freedMb == 0L -> "Freed 0 MB"
        else -> "Freed ${result.freedMb} MB"
    }
    val closedHeadline = when {
        result.androidBackgroundKillRestricted -> {
            if (result.killedCount == 1) {
                "1 app closed · Restricted"
            } else {
                "${result.killedCount} apps closed · Restricted"
            }
        }
        result.killedCount == 1 -> "Closed 1 app"
        else -> "Closed ${result.killedCount} apps"
    }
    val beforeAfterText = "${FormatUtils.formatMemoryAmountMb(result.availableBeforeMb)} → ${
        FormatUtils.formatMemoryAmountMb(result.availableAfterMb)
    }"

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = freedHeadline,
                style = textStyles.heroTitle.tabular().copy(
                    color = when {
                        result.freedMb > 0L -> colors.success
                        result.freedMb < 0L -> colors.warning
                        else -> colors.textPrimary
                    },
                ),
            )
            Text(
                text = if (result.mode == CleanupMode.SHIZUKU) {
                    "$closedHeadline · Shizuku"
                } else {
                    closedHeadline
                },
                style = textStyles.captionMedium.tabular().copy(color = colors.textPrimary),
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Available: $beforeAfterText",
            style = textStyles.captionMedium.tabular(),
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = result.verdict,
            style = textStyles.body,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.memory_apps_reopen_note),
            style = textStyles.caption,
        )

        result.hint?.let { hintText ->
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(BoostXShapeTokens.GainBannerShape)
                    .background(BoostXColors.WarningSoft)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = colors.warning,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = hintText,
                    style = textStyles.caption.copy(color = colors.textPrimary),
                )
            }
        }
    }
}

@Composable
private fun AggressivenessControlCard(
    selected: CleanupAggressiveness,
    usageAccessGranted: Boolean,
    onSelect: (CleanupAggressiveness) -> Unit,
    onOpenUsageAccessSettings: () -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Cleanup strength",
            style = textStyles.cardTitle,
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(BoostXShapeTokens.PillShape)
                .background(colors.background.copy(alpha = 0.65f))
                .border(1.dp, colors.hairlineBorder, BoostXShapeTokens.PillShape)
                .padding(4.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            CleanupAggressiveness.entries.forEach { option ->
                val isSelected = option == selected
                val interactionSource = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(BoostXShapeTokens.PillShape)
                        .background(if (isSelected) colors.accentSoft else Color.Transparent)
                        .then(
                            if (isSelected) {
                                Modifier.border(
                                    width = 1.dp,
                                    color = colors.accent.copy(alpha = 0.45f),
                                    shape = BoostXShapeTokens.PillShape,
                                )
                            } else {
                                Modifier
                            },
                        )
                        .focusRing(interactionSource, BoostXShapeTokens.PillShape)
                        .semantics { this.selected = isSelected }
                        .selectable(
                            selected = isSelected,
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelect(option) },
                        )
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = option.label,
                        style = textStyles.captionMedium.copy(
                            color = if (isSelected) colors.textPrimary else colors.textMuted,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = selected.description,
            style = textStyles.caption,
        )

        if (selected == CleanupAggressiveness.STRONG) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.memory_strong_warning),
                style = textStyles.caption.copy(color = colors.warning),
            )
        }

        if (!usageAccessGranted && selected != CleanupAggressiveness.STRONG) {
            Spacer(modifier = Modifier.height(10.dp))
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
                GhostButton(
                    text = stringResource(R.string.action_turn_on_in_settings),
                    onClick = onOpenUsageAccessSettings,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun KeepRunningEntryRow(
    protectedCount: Int,
    onClick: () -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp),
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = colors.accentChipText,
                modifier = Modifier.size(20.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.keep_running_title),
                    style = textStyles.cardTitle,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = FormatUtils.formatProtectedAppsCount(protectedCount),
                    style = textStyles.caption.tabular(),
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

@Composable
private fun RecentCleanupRow(run: CleanupRun) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    val freedText = FormatUtils.formatFreedDelta(run.freedMb)
    val freedColor = when {
        run.freedMb > 0L -> colors.success
        run.freedMb < 0L -> colors.warning
        else -> colors.textMuted
    }
    val closedText = if (run.killedCount == 1) {
        "1 app closed"
    } else {
        "${run.killedCount} apps closed"
    }
    val timeText = FormatUtils.formatRelativeCleanupTime(run.startedAt)

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$closedText · ${run.mode.label}",
                    style = textStyles.cardTitle.tabular(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$timeText · ${run.aggressiveness.label}",
                    style = textStyles.caption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = freedText,
                style = textStyles.cardTitle.tabular().copy(color = freedColor),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SessionMemoryTimelineCard(samples: List<SessionMemorySample>) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    val minAvail = samples.minOf { it.availableMb }
    val maxAvail = samples.maxOf { it.availableMb }
    val firstAvail = samples.first().availableMb
    val lastAvail = samples.last().availableMb
    val totalDurationSec = (samples.last().tOffsetSec - samples.first().tOffsetSec).coerceAtLeast(0)

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Available RAM",
                    style = textStyles.caption,
                )
                Text(
                    text = "${FormatUtils.formatMemoryAmountMb(minAvail)} – ${
                        FormatUtils.formatMemoryAmountMb(maxAvail)
                    }",
                    style = textStyles.cardTitle.tabular(),
                )
            }
            Text(
                text = if (totalDurationSec >= 60) {
                    "${totalDurationSec / 60}m session"
                } else {
                    "${totalDurationSec}s session"
                },
                style = textStyles.caption.tabular(),
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        SessionMemoryTrendChart(
            samples = samples,
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp),
            strokeWidth = 2.5.dp,
            descriptionPrefix = "Last session available memory from ${
                FormatUtils.formatMemoryAmountMb(firstAvail)
            } to ${FormatUtils.formatMemoryAmountMb(lastAvail)}, min ${
                FormatUtils.formatMemoryAmountMb(minAvail)
            }, max ${FormatUtils.formatMemoryAmountMb(maxAvail)} — ${samples.size} points",
        )
    }
}

@Composable
private fun ShizukuTagBadge() {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    Box(
        modifier = Modifier
            .clip(BoostXShapeTokens.PillShape)
            .background(colors.accentSoft)
            .border(1.dp, colors.accent.copy(alpha = 0.4f), BoostXShapeTokens.PillShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = stringResource(R.string.memory_shizuku_label),
            style = textStyles.captionMedium.copy(color = colors.accentChipText),
        )
    }
}

@Composable
private fun ShizukuLockedCard(
    onSetupClick: () -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = stringResource(R.string.memory_shizuku_locked),
                style = textStyles.body.copy(color = colors.textPrimary),
                modifier = Modifier.weight(1f),
            )
            GhostButton(
                text = stringResource(R.string.memory_shizuku_setup_cta),
                onClick = onSetupClick,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun ShizukuModeControlCard(
    enabled: Boolean,
    availability: ShizukuAvailability,
    isRefreshing: Boolean,
    actionMessage: String?,
    errorMessage: String?,
    onToggleEnabled: (Boolean) -> Unit,
    onOpenShizukuApp: () -> Unit,
    onOpenDeveloperSettings: () -> Unit,
    onRequestPermission: () -> Unit,
    onRefresh: () -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    val (stateLabel, stateBg, stateTint) = when {
        !enabled -> Triple("Off", colors.surface3, colors.textMuted)
        availability == ShizukuAvailability.NOT_INSTALLED ->
            Triple("Not installed", BoostXColors.WarningSoft, colors.warning)
        availability == ShizukuAvailability.NOT_RUNNING ->
            Triple("Not running", BoostXColors.WarningSoft, colors.warning)
        availability == ShizukuAvailability.PERMISSION_NOT_GRANTED ->
            Triple("Permission needed", BoostXColors.WarningSoft, colors.warning)
        else ->
            Triple("Ready", BoostXColors.SuccessSoft, colors.success)
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Shizuku mode",
                        style = textStyles.cardTitle,
                    )
                    Box(
                        modifier = Modifier
                            .clip(BoostXShapeTokens.PillShape)
                            .background(stateBg)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = stateLabel,
                            style = textStyles.captionMedium.copy(color = stateTint),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (enabled && availability == ShizukuAvailability.READY) {
                        "Reads dumpsys meminfo and uses am force-stop. Protected apps stay excluded."
                    } else {
                        "Optional advanced mode. BoostX works fully in Normal mode."
                    },
                    style = textStyles.caption,
                )
            }

            BoostXSwitch(
                checked = enabled,
                onCheckedChange = onToggleEnabled,
                contentDescription = "Shizuku mode",
            )
        }

        if (!enabled || availability != ShizukuAvailability.READY) {
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.memory_shizuku_step_install),
                    style = textStyles.caption.copy(color = colors.textPrimary),
                )
                Text(
                    text = stringResource(R.string.memory_shizuku_step_start),
                    style = textStyles.caption.copy(color = colors.textPrimary),
                )
                Text(
                    text = stringResource(R.string.memory_shizuku_step_allow),
                    style = textStyles.caption.copy(color = colors.textPrimary),
                )
                Text(
                    text = stringResource(R.string.memory_shizuku_step_wireless),
                    style = textStyles.caption,
                )
            }

            if (actionMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = actionMessage,
                    style = textStyles.captionMedium.copy(color = colors.accentChipText),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when (availability) {
                    ShizukuAvailability.NOT_INSTALLED -> {
                        GhostButton(
                            text = "Install Shizuku",
                            onClick = onOpenShizukuApp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                    ShizukuAvailability.NOT_RUNNING -> {
                        GhostButton(
                            text = "Open Shizuku",
                            onClick = onOpenShizukuApp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                    ShizukuAvailability.PERMISSION_NOT_GRANTED -> {
                        GhostButton(
                            text = "Tap Allow",
                            onClick = onRequestPermission,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                    ShizukuAvailability.READY -> Unit
                }

                GhostButton(
                    text = "Refresh status",
                    leadingIcon = Icons.Rounded.Refresh,
                    onClick = onRefresh,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                )
            }

            if (
                availability == ShizukuAvailability.NOT_INSTALLED ||
                availability == ShizukuAvailability.NOT_RUNNING
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                GhostButton(
                    text = stringResource(R.string.memory_shizuku_developer_options),
                    onClick = onOpenDeveloperSettings,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        } else {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = actionMessage ?: "Measured by summary PSS",
                    style = textStyles.caption.copy(
                        color = if (actionMessage != null) colors.textPrimary else colors.textMuted,
                    ),
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                GhostButton(
                    text = "Refresh",
                    leadingIcon = Icons.Rounded.Refresh,
                    enabled = !isRefreshing,
                    onClick = onRefresh,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(BoostXShapeTokens.GainBannerShape)
                    .background(BoostXColors.WarningSoft)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = colors.warning,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = errorMessage,
                    style = textStyles.caption.copy(color = colors.textPrimary),
                )
            }
        }
    }
}

@Composable
private fun TopMemoryUserRow(
    item: TopMemoryUserUiItem,
    onCloseClick: () -> Unit,
) {
    val textStyles = BoostXTheme.textStyles
    val colors = BoostXTheme.colors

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
                name = item.appName,
                packageName = item.packageName,
                iconBitmap = item.icon,
                size = 42.dp,
                cornerRadius = BoostXShapeTokens.GameTileRadius,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.appName,
                    style = textStyles.cardTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${FormatUtils.formatMemoryAmountMb(item.memoryMb)} · Shizuku",
                    style = textStyles.caption.tabular().copy(color = colors.accentChipText),
                    maxLines = 1,
                )
            }
            GhostButton(
                text = if (item.isClosing) "Closing…" else "Close",
                enabled = !item.isClosing,
                onClick = onCloseClick,
                contentDescription = "Close ${item.appName}",
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun RecentAppUsageRow(
    item: RecentAppUsageUiItem,
    onToggleKeep: (Boolean) -> Unit,
    onOpenAppSettings: () -> Unit,
) {
    val textStyles = BoostXTheme.textStyles
    val colors = BoostXTheme.colors

    val lastUsedText = if (item.lastUsedAtMs > 0L) {
        FormatUtils.formatRelativeCleanupTime(item.lastUsedAtMs)
    } else {
        "Not recorded"
    }
    val fgText = if (item.totalTimeInForegroundMs > 0L) {
        FormatUtils.formatDurationShort(item.totalTimeInForegroundMs) + " today"
    } else {
        "Background"
    }
    val subtitle = buildString {
        append(lastUsedText)
        append(" · ")
        append(fgText)
        if (item.isRecentlyActive) {
            append(" · ")
            append(stringResource(R.string.memory_active_now))
        }
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GameTile(
                name = item.appName,
                packageName = item.packageName,
                iconBitmap = item.icon,
                size = 42.dp,
                cornerRadius = BoostXShapeTokens.GameTileRadius,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.appName,
                    style = textStyles.cardTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = textStyles.caption.tabular().copy(
                        color = if (item.isRecentlyActive) colors.accentChipText else colors.textMuted,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            GhostButton(
                text = stringResource(R.string.memory_app_info),
                onClick = onOpenAppSettings,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            )
            BoostXSwitch(
                checked = item.isProtected,
                onCheckedChange = onToggleKeep,
                contentDescription = "Keep ${item.appName} running",
            )
        }
    }
}
