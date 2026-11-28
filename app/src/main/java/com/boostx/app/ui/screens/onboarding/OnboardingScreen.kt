package com.boostx.app.ui.screens.onboarding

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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AppSettingsAlt
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.boostx.app.R
import com.boostx.app.ui.components.GhostButton
import com.boostx.app.ui.components.GlassCard
import com.boostx.app.ui.components.HeroGlassCard
import com.boostx.app.ui.components.PrimaryButton
import com.boostx.app.ui.components.centeredContentColumn
import com.boostx.app.ui.components.focusRing
import com.boostx.app.ui.theme.BoostXColors
import com.boostx.app.ui.theme.BoostXShapeTokens
import com.boostx.app.ui.theme.BoostXTheme
import com.boostx.app.ui.theme.tabular
import com.boostx.app.util.BoostXPermission
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    uiState: OnboardingUiState,
    modifier: Modifier = Modifier,
    initialPage: Int = 0,
    isReplayMode: Boolean = false,
    onRefreshPermissions: () -> Unit,
    onAllowPermission: (BoostXPermission) -> Unit,
    onSkipPermission: (BoostXPermission) -> Unit,
    onComplete: () -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles
    val reduceMotion = BoostXTheme.reduceMotion
    val scope = rememberCoroutineScope()

    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, 3),
        pageCount = { 4 },
    )

    LifecycleResumeEffect(Unit) {
        onRefreshPermissions()
        onPauseOrDispose { }
    }

    fun goToPage(target: Int) {
        scope.launch {
            if (reduceMotion) {
                pagerState.scrollToPage(target.coerceIn(0, 3))
            } else {
                pagerState.animateScrollToPage(target.coerceIn(0, 3))
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        OnboardingTopBar(
            showSkipIntro = pagerState.currentPage < 3,
            isReplayMode = isReplayMode,
            onSkipIntro = { goToPage(3) },
            onCloseReplay = onComplete,
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) { page ->
            when (page) {
                0 -> IntroExplainerPage(
                    heroIcon = Icons.Rounded.Bolt,
                    heroTitle = "Play without distractions",
                    heroSubtitle = "BoostX silences alerts, clears background app memory, and measures real device stats — never fake FPS claims or overclocking.",
                    bullets = listOf(
                        IntroBullet(
                            icon = Icons.Rounded.NotificationsOff,
                            title = "Silence calls & notifications",
                            description = "Turns on Do not disturb while your game is on screen.",
                        ),
                        IntroBullet(
                            icon = Icons.Rounded.Memory,
                            title = "Measured background cleanup",
                            description = "Shows the actual RAM freed before and after — or tells you honestly if nothing changed.",
                        ),
                        IntroBullet(
                            icon = Icons.Rounded.Speed,
                            title = "Live RAM, battery & ping",
                            description = "Updates only while you are viewing stats or running an active session.",
                        ),
                    ),
                )

                1 -> IntroExplainerPage(
                    heroIcon = Icons.Rounded.Tune,
                    heroTitle = "Rules tailored to each game",
                    heroSubtitle = "Configure a shared Default profile or customize individual games with display locks and an optional floating overlay.",
                    bullets = listOf(
                        IntroBullet(
                            icon = Icons.Rounded.Brightness6,
                            title = "Lock brightness & rotation",
                            description = "Keep your screen awake and prevent accidental auto-dimming or orientation flips.",
                        ),
                        IntroBullet(
                            icon = Icons.Rounded.Layers,
                            title = "Floating glass stats pill",
                            description = "Drag, tap to collapse to a dot, or long-press for screenshot, recording, and stop controls.",
                        ),
                        IntroBullet(
                            icon = Icons.Rounded.Thermostat,
                            title = "Thermal & battery alerts",
                            description = "Get warned at your chosen °C or % threshold before a battery drop ends your match.",
                        ),
                    ),
                )

                2 -> IntroExplainerPage(
                    heroIcon = Icons.Rounded.Restore,
                    heroTitle = "Always restores your settings",
                    heroSubtitle = "BoostX backs up your current brightness, rotation, and Do not disturb state before applying any profile.",
                    bullets = listOf(
                        IntroBullet(
                            icon = Icons.Rounded.Security,
                            title = "Saved before every boost",
                            description = "Original device settings are persisted locally on your phone before changes are applied.",
                        ),
                        IntroBullet(
                            icon = Icons.Rounded.Restore,
                            title = "Guaranteed recovery",
                            description = "Restores automatically when you leave the game — and recovers cleanly on next launch if closed mid-session.",
                        ),
                    ),
                )

                else -> PermissionsChecklistPage(
                    uiState = uiState,
                    onAllowPermission = onAllowPermission,
                    onSkipPermission = onSkipPermission,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            colors.background.copy(alpha = 0.90f),
                            colors.background,
                        ),
                    ),
                )
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(modifier = Modifier.centeredContentColumn()) {
                if (pagerState.currentPage < 3) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        PagerDotsIndicator(
                            currentPage = pagerState.currentPage,
                            pageCount = 4,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (pagerState.currentPage > 0) {
                                GhostButton(
                                    text = stringResource(R.string.onboarding_back),
                                    onClick = { goToPage(pagerState.currentPage - 1) },
                                )
                            }
                            PrimaryButton(
                                text = stringResource(R.string.onboarding_next),
                                onClick = { goToPage(pagerState.currentPage + 1) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.tools_permissions_status,
                                    uiState.grantedCount,
                                    uiState.totalCount,
                                ),
                                style = textStyles.captionMedium.tabular(),
                            )
                            Text(
                                text = "Optional items can be enabled anytime",
                                style = textStyles.caption,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (!isReplayMode) {
                                GhostButton(
                                    text = stringResource(R.string.onboarding_back),
                                    onClick = { goToPage(2) },
                                )
                            }
                            PrimaryButton(
                                text = if (isReplayMode) {
                                    "Done"
                                } else {
                                    stringResource(R.string.onboarding_continue)
                                },
                                onClick = onComplete,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingTopBar(
    showSkipIntro: Boolean,
    isReplayMode: Boolean,
    onSkipIntro: () -> Unit,
    onCloseReplay: () -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    Row(
        modifier = Modifier
            .centeredContentColumn()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = colors.textPrimary)) {
                    append("Boost")
                }
                withStyle(SpanStyle(color = colors.accent)) {
                    append("X")
                }
            },
            style = textStyles.wordmark,
        )

        if (showSkipIntro) {
            GhostButton(
                text = stringResource(R.string.onboarding_skip),
                onClick = onSkipIntro,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            )
        } else if (isReplayMode) {
            GhostButton(
                text = "Close",
                onClick = onCloseReplay,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            )
        }
    }
}

private data class IntroBullet(
    val icon: ImageVector,
    val title: String,
    val description: String,
)

@Composable
private fun IntroExplainerPage(
    heroIcon: ImageVector,
    heroTitle: String,
    heroSubtitle: String,
    bullets: List<IntroBullet>,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.centeredContentColumn(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HeroGlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(BoostXShapeTokens.GameTileShape)
                        .background(colors.accentSoft)
                        .border(1.dp, colors.accent.copy(alpha = 0.40f), BoostXShapeTokens.GameTileShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = heroIcon,
                        contentDescription = null,
                        tint = colors.accentChipText,
                        modifier = Modifier.size(26.dp),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = heroTitle,
                    style = textStyles.pageTitle,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = heroSubtitle,
                    style = textStyles.body.copy(color = colors.textMuted),
                )
            }

            bullets.forEach { bullet ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = BoostXShapeTokens.CardShape,
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(BoostXShapeTokens.GameTileShape)
                                .background(colors.surface3.copy(alpha = 0.72f))
                                .border(1.dp, colors.hairlineBorder, BoostXShapeTokens.GameTileShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = bullet.icon,
                                contentDescription = null,
                                tint = colors.accentChipText,
                                modifier = Modifier.size(19.dp),
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = bullet.title,
                                style = textStyles.cardTitle,
                            )
                            Text(
                                text = bullet.description,
                                style = textStyles.body.copy(color = colors.textMuted),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionsChecklistPage(
    uiState: OnboardingUiState,
    onAllowPermission: (BoostXPermission) -> Unit,
    onSkipPermission: (BoostXPermission) -> Unit,
) {
    val textStyles = BoostXTheme.textStyles

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "perm_header") {
            Column(
                modifier = Modifier
                    .centeredContentColumn()
                    .padding(bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.onboarding_permissions_title),
                    style = textStyles.pageTitle,
                )
                Text(
                    text = stringResource(R.string.onboarding_permissions_subtitle),
                    style = textStyles.body.copy(color = BoostXTheme.colors.textMuted),
                )
            }
        }

        items(
            items = uiState.permissions,
            key = { it.permission.name },
        ) { item ->
            Box(modifier = Modifier.centeredContentColumn()) {
                PermissionChecklistCard(
                    item = item,
                    onAllowClick = { onAllowPermission(item.permission) },
                    onSkipClick = { onSkipPermission(item.permission) },
                )
            }
        }
    }
}

@Composable
private fun PermissionChecklistCard(
    item: OnboardingPermissionItem,
    onAllowClick: () -> Unit,
    onSkipClick: () -> Unit,
) {
    val colors = BoostXTheme.colors
    val textStyles = BoostXTheme.textStyles

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(BoostXShapeTokens.GameTileShape)
                    .background(
                        if (item.isEffectiveGranted) colors.accentSoft else colors.surface3,
                    )
                    .border(
                        1.dp,
                        if (item.isEffectiveGranted) {
                            colors.accent.copy(alpha = 0.42f)
                        } else {
                            colors.hairlineBorder
                        },
                        BoostXShapeTokens.GameTileShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = permissionIcon(item.permission),
                    contentDescription = null,
                    tint = if (item.isEffectiveGranted) colors.accentChipText else colors.textMuted,
                    modifier = Modifier.size(20.dp),
                )
            }

            Text(
                text = item.title,
                style = textStyles.cardTitle,
                modifier = Modifier.weight(1f),
            )

            when {
                item.isEffectiveGranted -> {
                    Row(
                        modifier = Modifier
                            .clip(BoostXShapeTokens.PillShape)
                            .background(BoostXColors.SuccessSoft)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = colors.success,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = item.statusBadge ?: stringResource(R.string.onboarding_allowed),
                            style = textStyles.captionMedium.copy(color = colors.success),
                        )
                    }
                }
                item.statusBadge != null -> {
                    Box(
                        modifier = Modifier
                            .clip(BoostXShapeTokens.PillShape)
                            .background(colors.accentSoft)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = item.statusBadge,
                            style = textStyles.captionMedium.copy(color = colors.accentChipText),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = item.reason,
            style = textStyles.body.copy(color = colors.textMuted),
        )

        if (item.isSkipped && !item.isEffectiveGranted) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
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
                    text = item.impactIfSkipped,
                    style = textStyles.caption.copy(color = colors.textPrimary),
                    modifier = Modifier.weight(1f),
                )
                val settingsInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(BoostXShapeTokens.PillShape)
                        .background(colors.surface2)
                        .border(1.dp, colors.warning.copy(alpha = 0.5f), BoostXShapeTokens.PillShape)
                        .focusRing(settingsInteraction, BoostXShapeTokens.PillShape)
                        .clickable(
                            interactionSource = settingsInteraction,
                            indication = null,
                            role = Role.Button,
                            onClick = onAllowClick,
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
        } else if (!item.isEffectiveGranted) {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GhostButton(
                    text = stringResource(R.string.onboarding_skip),
                    contentDescription = "Skip ${item.title}",
                    onClick = onSkipClick,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                )
                AllowPillButton(
                    label = stringResource(R.string.onboarding_allow),
                    contentDescription = "Allow ${item.title}",
                    onClick = onAllowClick,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun AllowPillButton(
    label: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textStyles = BoostXTheme.textStyles
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(BoostXShapeTokens.PillShape)
            .background(brush = BoostXColors.AccentGradientBrush)
            .focusRing(interactionSource, BoostXShapeTokens.PillShape)
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 18.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = textStyles.button.copy(color = Color.White),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PagerDotsIndicator(
    currentPage: Int,
    pageCount: Int,
) {
    val colors = BoostXTheme.colors

    Row(
        modifier = Modifier.semantics {
            contentDescription = "Step ${currentPage + 1} of $pageCount"
        },
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val isActive = index == currentPage
            Box(
                modifier = Modifier
                    .width(if (isActive) 22.dp else 7.dp)
                    .height(7.dp)
                    .clip(CircleShape)
                    .background(if (isActive) colors.accent else colors.surface3),
            )
        }
    }
}

private fun permissionIcon(permission: BoostXPermission): ImageVector = when (permission) {
    BoostXPermission.OVERLAY -> Icons.Rounded.Layers
    BoostXPermission.USAGE_ACCESS -> Icons.Rounded.Visibility
    BoostXPermission.DND_ACCESS -> Icons.Rounded.NotificationsOff
    BoostXPermission.WRITE_SETTINGS -> Icons.Rounded.Brightness6
    BoostXPermission.NOTIFICATIONS -> Icons.Rounded.NotificationsActive
    BoostXPermission.FOREGROUND_SERVICE -> Icons.Rounded.AppSettingsAlt
}
