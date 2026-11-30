package com.boostx.app.ui.navigation

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.boostx.app.R
import com.boostx.app.ui.components.BoostXBackdrop
import com.boostx.app.ui.components.BoostXBottomSheet
import com.boostx.app.ui.components.GlassNavBar
import com.boostx.app.ui.components.GlassNavItem
import com.boostx.app.ui.screens.boost.BoostBottomSheetContent
import com.boostx.app.ui.screens.boost.BoostViewModel
import com.boostx.app.ui.screens.library.InstalledAppsSheetBody
import com.boostx.app.ui.screens.library.LibraryScreen
import com.boostx.app.ui.screens.library.LibraryViewModel
import com.boostx.app.ui.screens.memory.KeepAppsScreen
import com.boostx.app.ui.screens.memory.KeepAppsViewModel
import com.boostx.app.ui.screens.memory.MemoryScreen
import com.boostx.app.ui.screens.memory.MemoryViewModel
import com.boostx.app.ui.screens.onboarding.OnboardingScreen
import com.boostx.app.ui.screens.onboarding.OnboardingViewModel
import com.boostx.app.ui.screens.profiles.AddGameProfileSheetBody
import com.boostx.app.ui.screens.profiles.ProfilesEvent
import com.boostx.app.ui.screens.profiles.ProfilesScreen
import com.boostx.app.ui.screens.profiles.ProfilesStickyActionBar
import com.boostx.app.ui.screens.profiles.ProfilesViewModel
import com.boostx.app.ui.screens.profiles.UnsavedProfileChangesDialog
import com.boostx.app.ui.screens.stats.StatsScreen
import com.boostx.app.ui.screens.stats.StatsViewModel
import com.boostx.app.ui.screens.tools.ToolsScreen
import com.boostx.app.ui.screens.tools.ToolsViewModel
import com.boostx.app.ui.theme.BoostXTheme
import com.boostx.app.util.BoostXPermission
import com.boostx.app.util.PermissionUtils
import dev.chrisbanes.haze.hazeSource

sealed class BoostXRoute(val route: String) {
    data object Library : BoostXRoute("library")
    data object Profiles : BoostXRoute("profiles")
    data object Stats : BoostXRoute("stats")
    data object Tools : BoostXRoute("tools")
    data object Memory : BoostXRoute("memory")
    data object KeepRunning : BoostXRoute("keep_running")
}

@Composable
fun BoostXNavHost() {
    val onboardingViewModel: OnboardingViewModel = hiltViewModel()
    val onboardingCompleted by onboardingViewModel.onboardingCompleted.collectAsStateWithLifecycle()
    val onboardingUiState by onboardingViewModel.uiState.collectAsStateWithLifecycle()

    var replayOnboardingStartPage by rememberSaveable { mutableStateOf<Int?>(null) }
    var notificationRuntimePrompted by rememberSaveable { mutableStateOf(false) }
    var lastLoggedScreen by rememberSaveable { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            onboardingViewModel.clearSkippedPermission(BoostXPermission.NOTIFICATIONS)
        }
        onboardingViewModel.onNotificationsPromptFinished()
    }

    val onAllowOnboardingPermission: (BoostXPermission) -> Unit = { permission ->
        val isSkippedItem = onboardingUiState.permissions
            .firstOrNull { it.permission == permission }
            ?.isSkipped == true
        if (
            permission == BoostXPermission.NOTIFICATIONS &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !notificationRuntimePrompted &&
            !isSkippedItem &&
            !PermissionUtils.isGranted(context, BoostXPermission.NOTIFICATIONS)
        ) {
            notificationRuntimePrompted = true
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onboardingViewModel.onAllowClicked(permission)
        }
    }

    BoostXBackdrop { hazeState ->
        Box(modifier = Modifier.fillMaxSize()) {
            when (onboardingCompleted) {
                null -> Unit

                false -> {
                    LaunchedEffect(onboardingCompleted) {
                        if (lastLoggedScreen != "onboarding") {
                            lastLoggedScreen = "onboarding"
                            onboardingViewModel.logScreenView("onboarding", "OnboardingScreen")
                        }
                    }

                    OnboardingScreen(
                        uiState = onboardingUiState,
                        initialPage = 0,
                        isReplayMode = false,
                        onRefreshPermissions = onboardingViewModel::refreshPermissions,
                        onAllowPermission = onAllowOnboardingPermission,
                        onSkipPermission = onboardingViewModel::skipPermission,
                        onComplete = onboardingViewModel::completeOnboarding,
                    )
                }

                true -> {
                    BoostXMainShell(
                        hazeState = hazeState,
                        isOverlayOpen = replayOnboardingStartPage != null,
                        onOpenOnboardingPage = { startPage ->
                            replayOnboardingStartPage = startPage
                        },
                        onRouteChanged = { route ->
                            if (lastLoggedScreen != route) {
                                lastLoggedScreen = route
                                onboardingViewModel.logScreenView(route, "BoostXMainShell")
                            }
                        },
                    )

                    if (replayOnboardingStartPage != null) {
                        BackHandler {
                            replayOnboardingStartPage = null
                        }
                        LaunchedEffect(replayOnboardingStartPage) {
                            if (lastLoggedScreen != "onboarding_replay") {
                                lastLoggedScreen = "onboarding_replay"
                                onboardingViewModel.logScreenView("onboarding_replay", "OnboardingScreen")
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(BoostXTheme.colors.background),
                        ) {
                            OnboardingScreen(
                                uiState = onboardingUiState,
                                initialPage = replayOnboardingStartPage ?: 0,
                                isReplayMode = true,
                                onRefreshPermissions = onboardingViewModel::refreshPermissions,
                                onAllowPermission = onAllowOnboardingPermission,
                                onSkipPermission = onboardingViewModel::skipPermission,
                                onComplete = { replayOnboardingStartPage = null },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BoostXMainShell(
    hazeState: dev.chrisbanes.haze.HazeState,
    isOverlayOpen: Boolean,
    onOpenOnboardingPage: (Int) -> Unit,
    onRouteChanged: (String) -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: BoostXRoute.Library.route

    LaunchedEffect(currentRoute, isOverlayOpen) {
        if (!isOverlayOpen) {
            onRouteChanged(currentRoute)
        }
    }

    val navItems = listOf(
        GlassNavItem(
            id = BoostXRoute.Library.route,
            label = stringResource(R.string.nav_library),
            icon = Icons.Rounded.SportsEsports,
        ),
        GlassNavItem(
            id = BoostXRoute.Profiles.route,
            label = stringResource(R.string.nav_profiles),
            icon = Icons.Rounded.Tune,
        ),
        GlassNavItem(
            id = BoostXRoute.Stats.route,
            label = stringResource(R.string.nav_stats),
            icon = Icons.Rounded.BarChart,
        ),
        GlassNavItem(
            id = BoostXRoute.Tools.route,
            label = stringResource(R.string.nav_tools),
            icon = Icons.Rounded.Build,
        ),
    )

    val libraryViewModel: LibraryViewModel = hiltViewModel()
    val libraryUiState by libraryViewModel.uiState.collectAsStateWithLifecycle()

    val profilesViewModel: ProfilesViewModel = hiltViewModel()
    val profilesUiState by profilesViewModel.uiState.collectAsStateWithLifecycle()

    val statsViewModel: StatsViewModel = hiltViewModel()
    val statsUiState by statsViewModel.uiState.collectAsStateWithLifecycle()

    val toolsViewModel: ToolsViewModel = hiltViewModel()
    val toolsUiState by toolsViewModel.uiState.collectAsStateWithLifecycle()

    val boostViewModel: BoostViewModel = hiltViewModel()
    val boostSheetState by boostViewModel.sheetState.collectAsStateWithLifecycle()
    val activeSession by boostViewModel.activeSessionState.collectAsStateWithLifecycle()

    val context = LocalContext.current

    fun navigateToTab(route: String) {
        if (route == currentRoute) return
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(profilesViewModel) {
        profilesViewModel.events.collect { event ->
            when (event) {
                is ProfilesEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is ProfilesEvent.ExecuteRouteNavigation -> {
                    navigateToTab(event.route)
                }
                ProfilesEvent.ExecuteBackNavigation -> {
                    navController.popBackStack()
                }
            }
        }
    }

    LaunchedEffect(toolsViewModel) {
        toolsViewModel.toasts.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = BoostXRoute.Library.route,
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = hazeState, zIndex = 1f),
        ) {
            composable(BoostXRoute.Library.route) {
                val isLibraryActive = backStackEntry?.destination?.hierarchy?.any {
                    it.route == BoostXRoute.Library.route
                } ?: true

                LibraryScreen(
                    uiState = libraryUiState,
                    activeSession = activeSession,
                    isRouteActive = isLibraryActive,
                    onSetScreenVisible = libraryViewModel::setScreenVisible,
                    onSearchQueryChange = libraryViewModel::onSearchQueryChange,
                    onScanGamesClick = libraryViewModel::onScanGamesClick,
                    onOpenInstalledApps = libraryViewModel::openInstalledAppsSheet,
                    onBoostGameClick = { game ->
                        boostViewModel.startBoost(
                            packageName = game.packageName,
                            gameName = game.name,
                        )
                    },
                    onStopSessionClick = boostViewModel::stopActiveSession,
                    onOpenUsageAccessSettings = toolsViewModel::onOpenUsageAccessSettings,
                    onOpenMemoryManager = {
                        navController.navigate(BoostXRoute.Memory.route) {
                            launchSingleTop = true
                        }
                    },
                )
            }

            composable(BoostXRoute.Profiles.route) {
                val isProfilesActive = backStackEntry?.destination?.hierarchy?.any {
                    it.route == BoostXRoute.Profiles.route
                } ?: false

                ProfilesScreen(
                    uiState = profilesUiState,
                    isRouteActive = isProfilesActive,
                    onRefreshPermissions = profilesViewModel::refreshPermissions,
                    onOpenPermissionSettings = profilesViewModel::openPermissionSettings,
                    onProfilePillClick = profilesViewModel::onProfilePillClick,
                    onOpenAddCustomProfile = profilesViewModel::openAddCustomProfileSheet,
                    onDeleteCustomProfile = profilesViewModel::deleteSelectedCustomProfile,
                    onDndChanged = profilesViewModel::onDndChanged,
                    onFreeMemoryChanged = profilesViewModel::onFreeMemoryChanged,
                    onCleanupAggressivenessChanged = profilesViewModel::onCleanupAggressivenessChanged,
                    onOpenKeepRunning = {
                        navController.navigate(BoostXRoute.KeepRunning.route) {
                            launchSingleTop = true
                        }
                    },
                    onFloatingStatsChanged = profilesViewModel::onFloatingStatsChanged,
                    onKeepScreenOnChanged = profilesViewModel::onKeepScreenOnChanged,
                    onLockBrightnessChanged = profilesViewModel::onLockBrightnessChanged,
                    onBrightnessPercentChanged = profilesViewModel::onBrightnessPercentChanged,
                    onOrientationChanged = profilesViewModel::onOrientationChanged,
                    onOverheatAlertChanged = profilesViewModel::onOverheatAlertChanged,
                    onOverheatTempChanged = profilesViewModel::onOverheatTempChanged,
                    onLowBatteryAlertChanged = profilesViewModel::onLowBatteryAlertChanged,
                    onLowBatteryPercentChanged = profilesViewModel::onLowBatteryPercentChanged,
                    onSelectPingOption = profilesViewModel::onSelectPingOption,
                    onCustomPingHostChanged = profilesViewModel::onCustomPingHostChanged,
                    onTestConnectionClick = profilesViewModel::onTestConnectionClick,
                    onOverlayAppearanceChanged = profilesViewModel::onOverlayAppearanceChanged,
                    onResetOverlayPosition = profilesViewModel::onResetOverlayPosition,
                    onAttemptBack = profilesViewModel::onAttemptBackNavigation,
                )
            }

            composable(BoostXRoute.Stats.route) {
                StatsScreen(uiState = statsUiState)
            }

            composable(BoostXRoute.Tools.route) {
                val isToolsActive = backStackEntry?.destination?.hierarchy?.any {
                    it.route == BoostXRoute.Tools.route
                } ?: false

                ToolsScreen(
                    uiState = toolsUiState,
                    isRouteActive = isToolsActive,
                    onSetScreenVisible = toolsViewModel::setScreenVisible,
                    onOpenMemoryManager = {
                        navController.navigate(BoostXRoute.Memory.route) {
                            launchSingleTop = true
                        }
                    },
                    onRunNetworkTest = toolsViewModel::onRunNetworkTest,
                    onOpenUsageAccessSettings = toolsViewModel::onOpenUsageAccessSettings,
                    onClearOrOpenStorage = toolsViewModel::onClearOrOpenStorage,
                    onClearSystemCache = toolsViewModel::onClearSystemAppCaches,
                    onOpenSystemGameSettings = toolsViewModel::onOpenSystemGameSettings,
                    onScreenshotShortcut = toolsViewModel::onScreenshotShortcut,
                    onRecordShortcut = toolsViewModel::onRecordShortcut,
                    onOpenPermissionsChecklist = { onOpenOnboardingPage(3) },
                    onReplayOnboarding = { onOpenOnboardingPage(0) },
                    onToggleAnalyticsEnabled = toolsViewModel::onToggleAnalyticsEnabled,
                )
            }

            composable(BoostXRoute.Memory.route) {
                val isMemoryActive = backStackEntry?.destination?.hierarchy?.any {
                    it.route == BoostXRoute.Memory.route
                } ?: false
                val memoryViewModel: MemoryViewModel = hiltViewModel()
                val memoryUiState by memoryViewModel.uiState.collectAsStateWithLifecycle()

                MemoryScreen(
                    uiState = memoryUiState,
                    isRouteActive = isMemoryActive,
                    onSetScreenVisible = memoryViewModel::setScreenVisible,
                    onBackClick = { navController.popBackStack() },
                    onCleanNowClick = memoryViewModel::onCleanNowClick,
                    onSelectAggressiveness = memoryViewModel::onSelectAggressiveness,
                    onOpenKeepRunning = {
                        navController.navigate(BoostXRoute.KeepRunning.route) {
                            launchSingleTop = true
                        }
                    },
                    onOpenUsageAccessSettings = toolsViewModel::onOpenUsageAccessSettings,
                    onSetupShizukuClick = memoryViewModel::onSetupShizukuClick,
                    onToggleShizukuMode = memoryViewModel::onToggleShizukuMode,
                    onRequestShizukuPermission = memoryViewModel::onRequestShizukuPermission,
                    onOpenShizukuApp = memoryViewModel::onOpenShizukuApp,
                    onOpenDeveloperSettings = {
                        if (!PermissionUtils.openDeveloperSettings(context)) {
                            Toast.makeText(
                                context,
                                "Developer options are unavailable on this device.",
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    },
                    onRefreshShizukuAndTopUsers = memoryViewModel::onRefreshShizukuAndTopUsers,
                    onCloseTopMemoryUser = memoryViewModel::onCloseTopMemoryUser,
                    onToggleKeepApp = memoryViewModel::onToggleKeepApp,
                    onRefreshRecentApps = memoryViewModel::onRefreshRecentApps,
                    onOpenAppSettings = { pkg ->
                        if (!PermissionUtils.openAppDetailsSettings(context, pkg)) {
                            Toast.makeText(
                                context,
                                "Could not open app settings.",
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    },
                )
            }

            composable(BoostXRoute.KeepRunning.route) {
                val keepAppsViewModel: KeepAppsViewModel = hiltViewModel()
                val keepAppsUiState by keepAppsViewModel.uiState.collectAsStateWithLifecycle()

                KeepAppsScreen(
                    uiState = keepAppsUiState,
                    onBackClick = { navController.popBackStack() },
                    onSearchQueryChange = keepAppsViewModel::onSearchQueryChange,
                    onToggleApp = keepAppsViewModel::onToggleApp,
                    onRefresh = keepAppsViewModel::refresh,
                )
            }
        }

        if (currentRoute == BoostXRoute.Profiles.route) {
            ProfilesStickyActionBar(
                hasUnsavedChanges = profilesUiState.hasUnsavedChanges,
                onReset = profilesViewModel::onResetProfileClick,
                onSave = profilesViewModel::onSaveProfileClick,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }

        val showBottomNav = currentRoute == BoostXRoute.Library.route ||
            currentRoute == BoostXRoute.Profiles.route ||
            currentRoute == BoostXRoute.Stats.route ||
            currentRoute == BoostXRoute.Tools.route
        if (showBottomNav) {
            GlassNavBar(
                items = navItems,
                selectedId = currentRoute,
                onSelect = { item ->
                    if (currentRoute == BoostXRoute.Profiles.route && item.id != currentRoute) {
                        if (profilesViewModel.onAttemptNavigateAway(item.id)) {
                            navigateToTab(item.id)
                        }
                    } else {
                        navigateToTab(item.id)
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }

        BoostXBottomSheet(
            visible = libraryUiState.showInstalledAppsSheet,
            onDismissRequest = libraryViewModel::dismissInstalledAppsSheet,
            title = stringResource(R.string.library_installed_apps_title),
            subtitle = stringResource(R.string.library_installed_apps_subtitle),
        ) {
            InstalledAppsSheetBody(
                uiState = libraryUiState,
                onSearchChange = libraryViewModel::onInstalledAppsSearchChange,
                onToggleApp = libraryViewModel::toggleInstalledAppInLibrary,
            )
        }

        BoostXBottomSheet(
            visible = profilesUiState.showAddCustomProfileSheet,
            onDismissRequest = profilesViewModel::dismissAddCustomProfileSheet,
            title = stringResource(R.string.profiles_add_sheet_title),
            subtitle = stringResource(R.string.profiles_add_sheet_subtitle),
        ) {
            AddGameProfileSheetBody(
                games = profilesUiState.gamesWithoutCustomProfile,
                onSelectGame = profilesViewModel::createCustomProfileForGame,
            )
        }

        if (profilesUiState.pendingLeaveAction != null) {
            UnsavedProfileChangesDialog(
                profileName = profilesUiState.draftProfile.name,
                onDismissKeepEditing = profilesViewModel::dismissLeaveDialog,
                onDiscard = profilesViewModel::confirmDiscardAndProceed,
                onSaveAndLeave = profilesViewModel::saveAndProceed,
            )
        }

        BoostXBottomSheet(
            visible = boostSheetState.visible,
            onDismissRequest = boostViewModel::cancelBoostAndRestore,
            title = boostSheetState.gameName.ifBlank { null },
            subtitle = boostSheetState.takeIf { it.visible }?.let {
                stringResource(R.string.boost_applying_profile, it.profile.name)
            },
        ) {
            if (boostSheetState.visible) {
                BoostBottomSheetContent(
                    state = boostSheetState,
                    onOpenPermissionSettings = boostViewModel::openPermissionSettings,
                    onLaunchClick = {
                        val gameName = boostSheetState.gameName
                        val launched = boostViewModel.launchPreparedGame()
                        if (!launched) {
                            Toast.makeText(
                                context,
                                "Could not open $gameName. Check that it is installed.",
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    },
                )
            }
        }
    }
}
