package com.boostx.app.ui.screens.library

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CenterFocusWeak
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Memory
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.boostx.app.R
import com.boostx.app.domain.model.ActiveSessionState
import com.boostx.app.domain.model.ConnectionType
import com.boostx.app.domain.model.InstalledAppInfo
import com.boostx.app.ui.components.BoltActionButton
import com.boostx.app.ui.components.BoostXTopBar
import com.boostx.app.ui.components.GameTile
import com.boostx.app.ui.components.GhostButton
import com.boostx.app.ui.components.GlassCard
import com.boostx.app.ui.components.HeroGlassCard
import com.boostx.app.ui.components.PillSearchField
import com.boostx.app.ui.components.PrimaryButton
import com.boostx.app.ui.components.StatReadout
import com.boostx.app.ui.components.centeredContentColumn
import com.boostx.app.ui.components.focusRing
import com.boostx.app.ui.theme.BoostXColors
import com.boostx.app.ui.theme.BoostXShapeTokens
import com.boostx.app.ui.theme.BoostXTheme
import com.boostx.app.util.FormatUtils

@Composable
fun LibraryScreen(
    uiState: LibraryUiState,
    activeSession: ActiveSessionState,
    isRouteActive: Boolean,
    onSetScreenVisible: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onScanGamesClick: () -> Unit,
    onOpenInstalledApps: () -> Unit,
    onBoostGameClick: (LibraryGameItem) -> Unit,
    onStopSessionClick: () -> Unit,
    onOpenUsageAccessSettings: () -> Unit,
    onOpenMemoryManager: () -> Unit = {},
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
            BoostXTopBar(
                statusText = if (activeSession.isActive) {
                    "Boosting ${activeSession.gameName}"
                } else {
                    stringResource(R.string.status_ready)
                },
                statusColor = if (activeSession.isActive) colors.accent else BoostXColors.Success,
            )
        }

        if (activeSession.isActive) {
            item(key = "active_session_banner") {
                Box(
                    modifier = Modifier
                        .centeredContentColumn()
                        .padding(bottom = 14.dp),
                ) {
                    ActiveSessionBanner(
                        session = activeSession,
                        onStopClick = onStopSessionClick,
                        onOpenUsageAccessSettings = onOpenUsageAccessSettings,
                    )
                }
            }
        }

        item(key = "live_status_card") {
            Box(modifier = Modifier.centeredContentColumn()) {
                LiveStatusCard(
                    uiState = uiState,
                    onOpenMemoryManager = onOpenMemoryManager,
                )
            }
        }

        item(key = "honesty_note") {
            Box(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(start = 4.dp, end = 4.dp, top = 10.dp),
            ) {
                Text(
                    text = stringResource(R.string.honesty_note),
                    style = textStyles.caption,
                )
            }
        }

        uiState.heroGame?.let { hero ->
            item(key = "hero_header") {
                Box(
                    modifier = Modifier
                        .centeredContentColumn()
                        .padding(top = 24.dp, bottom = 12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.library_continue_playing),
                        style = textStyles.sectionTitle,
                    )
                }
            }

            item(key = "hero_card_${hero.packageName}") {
                Box(modifier = Modifier.centeredContentColumn()) {
                    ContinuePlayingHeroCard(
                        game = hero,
                        onBoostClick = { onBoostGameClick(hero) },
                    )
                }
            }
        }

        item(key = "games_section_header") {
            val countLabel = if (uiState.searchQuery.isNotBlank()) {
                stringResource(R.string.library_games_found_count, uiState.filteredGames.size)
            } else {
                stringResource(R.string.library_games_installed_count, uiState.games.size)
            }
            Row(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(top = 26.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.library_your_games),
                    style = textStyles.sectionTitle,
                )
                Text(
                    text = countLabel,
                    style = textStyles.caption,
                )
            }
        }

        item(key = "search_bar") {
            Box(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(bottom = 12.dp),
            ) {
                PillSearchField(
                    query = uiState.searchQuery,
                    placeholder = stringResource(R.string.library_search_placeholder),
                    onQueryChange = onSearchQueryChange,
                )
            }
        }

        if (uiState.games.isEmpty() && uiState.scanStatus !is ScanStatus.Scanning) {
            item(key = "empty_library") {
                Box(modifier = Modifier.centeredContentColumn()) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.library_empty_message),
                            style = textStyles.body.copy(color = colors.textMuted),
                        )
                    }
                }
            }
        } else if (uiState.searchQuery.isNotBlank() && uiState.filteredGames.isEmpty()) {
            item(key = "empty_search") {
                Box(
                    modifier = Modifier
                        .centeredContentColumn()
                        .padding(vertical = 28.dp, horizontal = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.library_empty_search),
                        style = textStyles.body.copy(color = colors.textMuted),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            val gamesToShow = uiState.listGames
            if (gamesToShow.isEmpty() && uiState.heroGame != null) {
                item(key = "single_game_note") {
                    Box(
                        modifier = Modifier
                            .centeredContentColumn()
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.library_single_game_note),
                            style = textStyles.caption,
                        )
                    }
                }
            } else {
                items(
                    items = gamesToShow,
                    key = { it.packageName },
                ) { game ->
                    Box(
                        modifier = Modifier
                            .centeredContentColumn()
                            .padding(bottom = 8.dp),
                    ) {
                        GameRowCard(
                            game = game,
                            onBoostClick = { onBoostGameClick(game) },
                        )
                    }
                }
            }
        }

        item(key = "scan_actions") {
            Column(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val scanLabel = when (val status = uiState.scanStatus) {
                    ScanStatus.Idle -> stringResource(R.string.library_scan_games)
                    ScanStatus.Scanning -> stringResource(R.string.library_scanning)
                    is ScanStatus.Result -> when (status.addedCount) {
                        0 -> stringResource(R.string.library_scan_none)
                        1 -> stringResource(R.string.library_scan_one)
                        else -> stringResource(R.string.library_scan_many, status.addedCount)
                    }
                }

                GhostButton(
                    text = scanLabel,
                    leadingIcon = Icons.Rounded.CenterFocusWeak,
                    enabled = uiState.scanStatus !is ScanStatus.Scanning,
                    onClick = onScanGamesClick,
                    modifier = Modifier.fillMaxWidth(),
                )

                GhostButton(
                    text = stringResource(R.string.library_add_from_installed),
                    leadingIcon = Icons.Rounded.Add,
                    onClick = onOpenInstalledApps,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ActiveSessionBanner(
    session: ActiveSessionState,
    onStopClick: () -> Unit,
    onOpenUsageAccessSettings: () -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    HeroGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Session active · ${session.gameName}",
                    style = textStyles.cardTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (session.usageAccessAvailable) {
                        "Monitoring until you exit the game."
                    } else {
                        "Auto-exit tracking paused — tap Stop session when done."
                    },
                    style = textStyles.caption,
                )
            }
            Spacer(modifier = Modifier.size(12.dp))
            GhostButton(
                text = stringResource(R.string.action_stop_session),
                onClick = onStopClick,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            )
        }

        if (!session.usageAccessAvailable) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(BoostXShapeTokens.GainBannerShape)
                    .background(BoostXColors.WarningSoft)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Allow Usage access to detect game exit automatically.",
                    style = textStyles.caption.copy(color = colors.textPrimary),
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.size(8.dp))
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
private fun LiveStatusCard(
    uiState: LibraryUiState,
    onOpenMemoryManager: () -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    val memory = uiState.memory
    val battery = uiState.battery
    val network = uiState.network

    val memValue = if (memory.totalBytes > 0L) {
        FormatUtils.formatMemoryGb(memory.usedBytes)
    } else {
        "--"
    }
    val memUnit = if (memory.totalBytes > 0L) {
        "of ${FormatUtils.formatTotalMemoryGb(memory.totalBytes)}"
    } else {
        "GB"
    }

    val batterySubtext = buildString {
        append(FormatUtils.formatTemperatureC(battery.temperatureC))
        if (battery.isCharging) {
            append(" · Charging")
        }
    }
    val tempColor = if (battery.temperatureC >= 42f) colors.warning else colors.textMuted

    val pingValue = network.pingMs?.toString() ?: "--"
    val pingUnit = if (network.pingMs != null) "ms" else null
    val pingSubtext = if (network.connectionType == ConnectionType.OFFLINE) {
        "Offline"
    } else {
        network.host
    }

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            val memoryInteraction = remember { MutableInteractionSource() }
            Column(
                modifier = Modifier
                    .weight(1.45f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .focusRing(memoryInteraction, RoundedCornerShape(12.dp))
                    .semantics {
                        contentDescription =
                            "Open Memory manager. Memory used ${(memory.usedPercent * 100).toInt()} percent"
                    }
                    .clickable(
                        interactionSource = memoryInteraction,
                        indication = null,
                        role = Role.Button,
                        onClick = onOpenMemoryManager,
                    ),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatReadout(
                        label = stringResource(R.string.stat_memory),
                        value = memValue,
                        unit = memUnit,
                        icon = Icons.Rounded.Memory,
                        progress = memory.usedPercent,
                        progressDescription = "Memory used ${(memory.usedPercent * 100).toInt()} percent",
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier
                            .padding(start = 2.dp)
                            .size(16.dp),
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                StatReadout(
                    label = stringResource(R.string.stat_battery),
                    value = if (battery.percent > 0 || battery.temperatureC > 0f) {
                        battery.percent.toString()
                    } else {
                        "--"
                    },
                    unit = "%",
                    icon = Icons.Rounded.BatteryStd,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = batterySubtext,
                    style = textStyles.caption.copy(color = tempColor),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                StatReadout(
                    label = stringResource(R.string.stat_ping),
                    value = pingValue,
                    unit = pingUnit,
                    icon = Icons.Rounded.Wifi,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = pingSubtext,
                    style = textStyles.caption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ContinuePlayingHeroCard(
    game: LibraryGameItem,
    onBoostClick: () -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    val playedText = FormatUtils.formatRelativeLastPlayed(
        lastPlayedAtMs = game.lastPlayedAt,
        prefixPlayed = true,
    )
    val totalText = FormatUtils.formatDurationShort(game.totalPlayMs)

    HeroGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GameTile(
                name = game.name,
                packageName = game.packageName,
                iconBitmap = game.icon,
                size = 64.dp,
                cornerRadius = BoostXShapeTokens.HeroTileRadius,
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = game.name,
                    style = textStyles.heroTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$playedText · $totalText total",
                    style = textStyles.body.copy(color = colors.textMuted),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .clip(BoostXShapeTokens.PillShape)
                        .background(colors.accentSoft)
                        .padding(horizontal = 9.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = game.profileName,
                        style = textStyles.chip,
                        maxLines = 1,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        PrimaryButton(
            text = stringResource(R.string.action_boost_and_play),
            leadingIcon = Icons.Rounded.Bolt,
            onClick = onBoostClick,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun GameRowCard(
    game: LibraryGameItem,
    onBoostClick: () -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles
    val lastPlayed = FormatUtils.formatRelativeLastPlayed(game.lastPlayedAt)

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GameTile(
                name = game.name,
                packageName = game.packageName,
                iconBitmap = game.icon,
                size = 46.dp,
                cornerRadius = BoostXShapeTokens.GameTileRadius,
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = game.name,
                    style = textStyles.cardTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = "$lastPlayed · ${game.profileName}",
                    style = textStyles.caption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            BoltActionButton(
                onClick = onBoostClick,
                contentDescription = stringResource(R.string.cd_boost_and_play_game, game.name),
            )
        }
    }
}

@Composable
fun InstalledAppsSheetBody(
    uiState: LibraryUiState,
    onSearchChange: (String) -> Unit,
    onToggleApp: (InstalledAppInfo) -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    PillSearchField(
        query = uiState.installedAppsSearchQuery,
        placeholder = stringResource(R.string.library_installed_apps_search),
        onQueryChange = onSearchChange,
    )

    Spacer(modifier = Modifier.height(12.dp))

    if (uiState.isLoadingInstalledApps) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(
                color = colors.accent,
                modifier = Modifier.size(28.dp),
            )
        }
    } else if (uiState.filteredInstalledApps.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.library_installed_apps_empty),
                style = textStyles.body.copy(color = colors.textMuted),
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 360.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(
                items = uiState.filteredInstalledApps,
                key = { it.packageName },
            ) { app ->
                val interactionSource = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surface1.copy(alpha = 0.72f))
                        .border(1.dp, colors.hairlineBorder, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GameTile(
                        name = app.name,
                        packageName = app.packageName,
                        iconBitmap = uiState.icons[app.packageName],
                        size = 42.dp,
                        cornerRadius = 13.dp,
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.name,
                            style = textStyles.cardTitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (app.isGameCategory) {
                                "Detected game · ${app.packageName}"
                            } else {
                                app.packageName
                            },
                            style = textStyles.caption,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    val actionLabel = if (app.isAddedToLibrary) "Added" else "Add"
                    Row(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 68.dp, minHeight = 48.dp)
                            .clip(BoostXShapeTokens.PillShape)
                            .background(
                                if (app.isAddedToLibrary) colors.accentSoft else colors.ghostFill,
                            )
                            .border(
                                width = 1.dp,
                                color = if (app.isAddedToLibrary) {
                                    colors.accent.copy(alpha = 0.45f)
                                } else {
                                    colors.hairlineBorder
                                },
                                shape = BoostXShapeTokens.PillShape,
                            )
                            .focusRing(interactionSource, BoostXShapeTokens.PillShape)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Button,
                                onClick = { onToggleApp(app) },
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (app.isAddedToLibrary) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = colors.accentChipText,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                        Text(
                            text = actionLabel,
                            style = textStyles.captionMedium.copy(
                                color = if (app.isAddedToLibrary) {
                                    colors.accentChipText
                                } else {
                                    colors.textPrimary
                                },
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
