package com.boostx.app.ui.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boostx.app.data.source.AppIconSource
import com.boostx.app.domain.analytics.AnalyticsTracker
import com.boostx.app.domain.model.BatterySnapshot
import com.boostx.app.domain.model.InstalledAppInfo
import com.boostx.app.domain.model.LiveNetworkStats
import com.boostx.app.domain.model.MemorySamplingSource
import com.boostx.app.domain.model.MemorySnapshot
import com.boostx.app.domain.model.Profile
import com.boostx.app.domain.repository.AppPreferencesRepository
import com.boostx.app.domain.repository.DeviceTelemetryRepository
import com.boostx.app.domain.repository.GameRepository
import com.boostx.app.domain.repository.InstalledAppsRepository
import com.boostx.app.domain.repository.MemoryRepository
import com.boostx.app.domain.repository.ProfileRepository
import com.boostx.app.domain.usecase.GetInstalledAppsUseCase
import com.boostx.app.domain.usecase.ScanGamesUseCase
import com.boostx.app.domain.usecase.ToggleLibraryGameUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val gameRepository: GameRepository,
    private val profileRepository: ProfileRepository,
    private val appPreferencesRepository: AppPreferencesRepository,
    private val analyticsTracker: AnalyticsTracker,
    private val telemetryRepository: DeviceTelemetryRepository,
    private val memoryRepository: MemoryRepository,
    private val installedAppsRepository: InstalledAppsRepository,
    private val scanGamesUseCase: ScanGamesUseCase,
    private val getInstalledAppsUseCase: GetInstalledAppsUseCase,
    private val toggleLibraryGameUseCase: ToggleLibraryGameUseCase,
    private val appIconSource: AppIconSource,
) : ViewModel() {

    private val isScreenVisible = MutableStateFlow(false)
    private val searchQuery = MutableStateFlow("")
    private val scanStatus = MutableStateFlow<ScanStatus>(ScanStatus.Idle)
    private val showInstalledAppsSheet = MutableStateFlow(false)
    private val installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    private val installedAppsSearch = MutableStateFlow("")
    private val isLoadingInstalledApps = MutableStateFlow(false)

    private val memoryState = MutableStateFlow(memoryRepository.snapshots.value)
    private val batteryState = MutableStateFlow(telemetryRepository.readBattery())
    private val networkState = MutableStateFlow(LiveNetworkStats.Empty)

    private var scanJob: Job? = null
    private var scanResetJob: Job? = null

    private val gameItemsFlow = combine(
        gameRepository.observeGames(),
        profileRepository.observeProfiles(),
    ) { games, profiles ->
        val profilesById = profiles.associateBy { it.id }
        val defaultProfile = profilesById[Profile.DEFAULT_ID] ?: Profile.createDefault()
        games.map { game ->
            val profile = profilesById[game.profileId] ?: defaultProfile
            LibraryGameItem(
                packageName = game.packageName,
                name = game.name,
                lastPlayedAt = game.lastPlayedAt,
                totalPlayMs = game.totalPlayMs,
                profileId = profile.id,
                profileName = profile.name,
                pingHost = profile.pingHost,
                icon = appIconSource.getCachedIcon(game.packageName),
            )
        }
    }

    private val activePingHostFlow = gameItemsFlow
        .map { items ->
            items.firstOrNull()?.pingHost ?: Profile.DEFAULT_PING_HOST
        }
        .distinctUntilChanged()

    private val telemetryInputsFlow = combine(
        memoryState,
        batteryState,
        networkState,
    ) { mem, batt, net ->
        Triple(mem, batt, net)
    }

    private val searchAndScanFlow = combine(
        searchQuery,
        scanStatus,
        appIconSource.observeCacheUpdates(),
    ) { query, status, cacheVersion ->
        Triple(query, status, cacheVersion)
    }

    private val sheetUiFlow = combine(
        showInstalledAppsSheet,
        installedApps,
        installedAppsSearch,
        isLoadingInstalledApps,
    ) { visible, apps, sheetQuery, loading ->
        SheetStateHolder(
            visible = visible,
            apps = apps,
            query = sheetQuery,
            loading = loading,
        )
    }

    val uiState: StateFlow<LibraryUiState> = combine(
        telemetryInputsFlow,
        gameItemsFlow,
        searchAndScanFlow,
        sheetUiFlow,
    ) { telemetry, items, searchAndScan, sheet ->
        val (mem, batt, net) = telemetry
        val (query, status, _) = searchAndScan
        val icons = buildMap {
            for (item in items) {
                appIconSource.getCachedIcon(item.packageName)?.let { put(item.packageName, it) }
            }
            for (app in sheet.apps) {
                appIconSource.getCachedIcon(app.packageName)?.let { put(app.packageName, it) }
            }
        }
        val hydratedItems = items.map { item ->
            item.copy(icon = icons[item.packageName] ?: item.icon)
        }
        LibraryUiState(
            memory = mem,
            battery = batt,
            network = net,
            games = hydratedItems,
            searchQuery = query,
            scanStatus = status,
            showInstalledAppsSheet = sheet.visible,
            installedApps = sheet.apps,
            installedAppsSearchQuery = sheet.query,
            isLoadingInstalledApps = sheet.loading,
            icons = icons,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = LibraryUiState(
            memory = memoryState.value,
            battery = batteryState.value,
        ),
    )

    init {
        viewModelScope.launch {
            profileRepository.ensureDefaultProfile()
            if (!appPreferencesRepository.isInitialGamesScanned()) {
                if (gameRepository.getAllGames().isEmpty()) {
                    runCatching { scanGamesUseCase() }
                }
                appPreferencesRepository.setInitialGamesScanned(true)
            }
        }
        viewModelScope.launch {
            gameItemsFlow.collect { items ->
                appIconSource.preloadIcons(items.map { it.packageName })
            }
        }
        observeVisibleTelemetry()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeVisibleTelemetry() {
        viewModelScope.launch {
            isScreenVisible.flatMapLatest { visible ->
                if (!visible) {
                    emptyFlow<MemorySnapshot>()
                } else {
                    memoryRepository.observeMemory(MemorySamplingSource.LIBRARY_CARD)
                }
            }.collect { snapshot ->
                memoryState.value = snapshot
            }
        }

        viewModelScope.launch {
            isScreenVisible.flatMapLatest { visible ->
                if (!visible) {
                    emptyFlow<BatterySnapshot>()
                } else {
                    telemetryRepository.observeBattery()
                }
            }.collect { snapshot ->
                batteryState.value = snapshot
            }
        }

        viewModelScope.launch {
            isScreenVisible.flatMapLatest { visible ->
                if (!visible) {
                    emptyFlow<LiveNetworkStats>()
                } else {
                    telemetryRepository.observeLiveNetwork(
                        hostFlow = activePingHostFlow,
                        intervalMs = 3_000L,
                    )
                }
            }.collect { stats ->
                networkState.value = stats
            }
        }
    }

    fun setScreenVisible(visible: Boolean) {
        isScreenVisible.value = visible
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onScanGamesClick() {
        if (scanJob?.isActive == true) return
        analyticsTracker.logFeatureUsed("scan_games")
        scanResetJob?.cancel()
        scanJob = viewModelScope.launch {
            scanStatus.value = ScanStatus.Scanning
            val result = runCatching { scanGamesUseCase() }.getOrNull()
            appPreferencesRepository.setInitialGamesScanned(true)
            scanStatus.value = ScanStatus.Result(addedCount = result?.addedCount ?: 0)
            scanResetJob = launch {
                delay(2_200L)
                scanStatus.value = ScanStatus.Idle
            }
        }
    }

    fun openInstalledAppsSheet() {
        showInstalledAppsSheet.value = true
        installedAppsSearch.value = ""
        analyticsTracker.logFeatureUsed("installed_apps_sheet_opened")
        viewModelScope.launch {
            isLoadingInstalledApps.value = true
            val apps = runCatching { getInstalledAppsUseCase() }.getOrDefault(emptyList())
            installedApps.value = apps
            isLoadingInstalledApps.value = false
            appIconSource.preloadIcons(apps.map { it.packageName })
        }
    }

    fun dismissInstalledAppsSheet() {
        showInstalledAppsSheet.value = false
    }

    fun onInstalledAppsSearchChange(query: String) {
        installedAppsSearch.value = query
    }

    fun toggleInstalledAppInLibrary(app: InstalledAppInfo) {
        viewModelScope.launch {
            if (app.isAddedToLibrary) {
                toggleLibraryGameUseCase.removeGame(app.packageName)
                analyticsTracker.logFeatureUsed("library_game_removed")
            } else {
                toggleLibraryGameUseCase.addApp(app.packageName, app.name)
                analyticsTracker.logFeatureUsed("library_game_added")
            }
            installedApps.value = installedApps.value.map { entry ->
                if (entry.packageName == app.packageName) {
                    entry.copy(isAddedToLibrary = !app.isAddedToLibrary)
                } else {
                    entry
                }
            }
        }
    }

    fun launchGameDirectly(packageName: String): Boolean =
        installedAppsRepository.launchApp(packageName)

    private data class SheetStateHolder(
        val visible: Boolean,
        val apps: List<InstalledAppInfo>,
        val query: String,
        val loading: Boolean,
    )
}
