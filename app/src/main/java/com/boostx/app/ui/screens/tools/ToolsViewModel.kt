package com.boostx.app.ui.screens.tools

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boostx.app.data.source.AppIconSource
import com.boostx.app.data.source.ToolsSystemSource
import com.boostx.app.domain.analytics.AnalyticsTracker
import com.boostx.app.domain.model.BatterySnapshot
import com.boostx.app.domain.model.ConnectionTestResult
import com.boostx.app.domain.model.Game
import com.boostx.app.domain.model.GameModeInfo
import com.boostx.app.domain.model.GameStorageInfo
import com.boostx.app.domain.model.LiveNetworkStats
import com.boostx.app.domain.model.Profile
import com.boostx.app.domain.model.ThermalSnapshot
import com.boostx.app.domain.repository.AppPreferencesRepository
import com.boostx.app.domain.repository.DeviceTelemetryRepository
import com.boostx.app.domain.repository.GameRepository
import com.boostx.app.domain.repository.ProfileRepository
import com.boostx.app.domain.usecase.TestConnectionUseCase
import com.boostx.app.service.CaptureShortcutActivity
import com.boostx.app.service.CaptureStateHolder
import com.boostx.app.service.ScreenCaptureService
import com.boostx.app.util.BoostXPermission
import com.boostx.app.util.FormatUtils
import com.boostx.app.util.PermissionUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class ToolsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gameRepository: GameRepository,
    profileRepository: ProfileRepository,
    private val appPreferencesRepository: AppPreferencesRepository,
    private val analyticsTracker: AnalyticsTracker,
    private val telemetryRepository: DeviceTelemetryRepository,
    private val testConnectionUseCase: TestConnectionUseCase,
    private val toolsSystemSource: ToolsSystemSource,
    private val appIconSource: AppIconSource,
    private val captureStateHolder: CaptureStateHolder,
) : ViewModel() {

    private val isScreenVisible = MutableStateFlow(false)
    private val liveNetwork = MutableStateFlow(LiveNetworkStats.Empty)
    private val batterySnapshot = MutableStateFlow(telemetryRepository.readBattery())
    private val thermalSnapshot = MutableStateFlow(telemetryRepository.readThermal())
    private val isTestingConnection = MutableStateFlow(false)
    private val lastConnectionTest = MutableStateFlow<ConnectionTestResult?>(null)
    private val storageState = MutableStateFlow<Pair<Boolean, List<GameStorageInfo>>>(true to emptyList())
    private val isLoadingStorage = MutableStateFlow(false)
    private val gameModes = MutableStateFlow<List<GameModeInfo>>(emptyList())
    private val grantedPermissionsCount = MutableStateFlow(
        PermissionUtils.countGrantedChecklistPermissions(context),
    )

    private val _toasts = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toasts: SharedFlow<String> = _toasts.asSharedFlow()

    private var connectionTestJob: Job? = null

    private val defaultPingHostFlow = profileRepository.observeProfile(Profile.DEFAULT_ID)
        .map { it?.pingHost ?: Profile.DEFAULT_PING_HOST }
        .distinctUntilChanged()

    private val networkGroupFlow = combine(
        liveNetwork,
        isTestingConnection,
        lastConnectionTest,
    ) { live, testing, testResult ->
        Triple(live, testing, testResult)
    }

    private val telemetryDiagnosticsFlow = combine(
        batterySnapshot,
        thermalSnapshot,
        appPreferencesRepository.observeAnalyticsEnabled(),
    ) { battery, thermal, analyticsEnabled ->
        Triple(battery, thermal, analyticsEnabled)
    }

    private val storageGroupFlow = combine(
        storageState,
        isLoadingStorage,
    ) { (granted, list), loading ->
        Triple(granted, list, loading)
    }

    private val iconsAndPermGroupFlow = combine(
        gameRepository.observeGames(),
        appIconSource.observeCacheUpdates(),
        grantedPermissionsCount,
    ) { games, _, permCount ->
        val icons = buildMap {
            for (game in games) {
                appIconSource.getCachedIcon(game.packageName)?.let { put(game.packageName, it) }
            }
            appIconSource.getCachedIcon(context.packageName)?.let { put(context.packageName, it) }
        }
        icons to permCount
    }

    val uiState: StateFlow<ToolsUiState> = combine(
        combine(networkGroupFlow, telemetryDiagnosticsFlow) { net, diag -> net to diag },
        storageGroupFlow,
        gameModes,
        captureStateHolder.isRecording,
        iconsAndPermGroupFlow,
    ) { (netGroup, diagGroup), storGroup, modes, isRecording, (icons, permCount) ->
        ToolsUiState(
            liveNetwork = netGroup.first,
            battery = diagGroup.first,
            thermal = diagGroup.second,
            analyticsEnabled = diagGroup.third,
            isTestingConnection = netGroup.second,
            lastConnectionTest = netGroup.third,
            usageAccessGranted = storGroup.first,
            storageByGame = storGroup.second,
            isLoadingStorage = storGroup.third,
            supportsSystemClearCache = toolsSystemSource.canClearSystemAppCaches(),
            isGameModeSupported = toolsSystemSource.isGameModeSupported(),
            gameModes = modes,
            isRecordingScreen = isRecording,
            grantedPermissionsCount = permCount,
            totalPermissionsCount = BoostXPermission.entries.size,
            icons = icons,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = ToolsUiState(
            battery = batterySnapshot.value,
            thermal = thermalSnapshot.value,
            supportsSystemClearCache = toolsSystemSource.canClearSystemAppCaches(),
            isGameModeSupported = toolsSystemSource.isGameModeSupported(),
            grantedPermissionsCount = PermissionUtils.countGrantedChecklistPermissions(context),
            totalPermissionsCount = BoostXPermission.entries.size,
        ),
    )

    init {
        observeVisibleTelemetry()
        observeVisibleGamesTools()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeVisibleTelemetry() {
        viewModelScope.launch {
            isScreenVisible.flatMapLatest { visible ->
                if (!visible) {
                    emptyFlow()
                } else {
                    telemetryRepository.observeLiveNetwork(
                        hostFlow = defaultPingHostFlow,
                        intervalMs = 3_000L,
                    )
                }
            }.collect { stats ->
                liveNetwork.value = stats
            }
        }
        viewModelScope.launch {
            isScreenVisible.flatMapLatest { visible ->
                if (!visible) emptyFlow() else telemetryRepository.observeBattery()
            }.collect { snap ->
                batterySnapshot.value = snap
            }
        }
        viewModelScope.launch {
            isScreenVisible.flatMapLatest { visible ->
                if (!visible) emptyFlow() else telemetryRepository.observeThermal()
            }.collect { snap ->
                thermalSnapshot.value = snap
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeVisibleGamesTools() {
        viewModelScope.launch {
            isScreenVisible.flatMapLatest { visible ->
                if (!visible) emptyFlow() else gameRepository.observeGames()
            }.collect { games ->
                refreshGamesToolsData(games)
                val packagesToPreload = games.map { it.packageName } + context.packageName
                appIconSource.preloadIcons(packagesToPreload)
            }
        }
    }

    fun setScreenVisible(visible: Boolean) {
        isScreenVisible.value = visible
        if (visible) {
            refreshAll()
        }
    }

    fun refreshAll() {
        grantedPermissionsCount.value = PermissionUtils.countGrantedChecklistPermissions(context)
        batterySnapshot.value = telemetryRepository.readBattery()
        thermalSnapshot.value = telemetryRepository.readThermal()
        viewModelScope.launch {
            val games = gameRepository.getAllGames()
            refreshGamesToolsData(games)
            appIconSource.preloadIcons(games.map { it.packageName } + context.packageName)
        }
    }

    private suspend fun refreshGamesToolsData(games: List<Game>) {
        isLoadingStorage.value = true
        storageState.value = toolsSystemSource.readStorageForGames(games)
        isLoadingStorage.value = false

        if (toolsSystemSource.isGameModeSupported()) {
            gameModes.value = toolsSystemSource.readGameModes(games)
        }
    }

    fun onToggleAnalyticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            appPreferencesRepository.setAnalyticsEnabled(enabled)
            analyticsTracker.setAnalyticsEnabled(enabled)
            if (enabled) {
                analyticsTracker.logFeatureUsed("analytics_consent", "enabled")
            }
        }
    }

    fun onRunNetworkTest() {
        val host = liveNetwork.value.host.ifBlank { Profile.DEFAULT_PING_HOST }
        analyticsTracker.logFeatureUsed("network_test")
        connectionTestJob?.cancel()
        connectionTestJob = viewModelScope.launch {
            isTestingConnection.value = true
            lastConnectionTest.value = testConnectionUseCase(host = host, samples = 5)
            isTestingConnection.value = false
        }
    }

    fun onClearOrOpenStorage(packageName: String) {
        if (packageName == context.packageName) {
            analyticsTracker.logFeatureUsed("clear_own_cache")
            viewModelScope.launch {
                val freed = toolsSystemSource.clearBoostXOwnCache()
                _toasts.tryEmit(
                    if (freed > 0L) {
                        "Cleared ${FormatUtils.formatStorageSize(freed)} of cache"
                    } else {
                        "No cached files to clear"
                    },
                )
                refreshAll()
            }
        } else {
            analyticsTracker.logFeatureUsed("open_app_storage_settings")
            val opened = toolsSystemSource.openAppStorageSettings(packageName)
            if (!opened) {
                _toasts.tryEmit("Could not open app storage settings.")
            }
        }
    }

    fun onClearSystemAppCaches() {
        analyticsTracker.logFeatureUsed("system_clear_cache")
        val opened = toolsSystemSource.openSystemClearAppCache()
        if (!opened) {
            _toasts.tryEmit("System cache cleaner is unavailable on this device.")
        }
    }

    fun onOpenUsageAccessSettings() {
        analyticsTracker.logFeatureUsed("open_usage_access_settings")
        PermissionUtils.openSystemSettings(context, BoostXPermission.USAGE_ACCESS)
    }

    fun onOpenSystemGameSettings(packageName: String? = null) {
        analyticsTracker.logFeatureUsed("open_system_game_settings")
        val opened = toolsSystemSource.openSystemGameSettings(packageName)
        if (!opened) {
            _toasts.tryEmit("Could not open system game settings.")
        }
    }

    fun onScreenshotShortcut() {
        analyticsTracker.logFeatureUsed("screenshot_shortcut")
        context.startActivity(
            CaptureShortcutActivity.createIntent(
                context = context,
                mode = ScreenCaptureService.MODE_SCREENSHOT,
            ),
        )
    }

    fun onRecordShortcut() {
        analyticsTracker.logFeatureUsed(
            if (captureStateHolder.isRecording.value) "record_stop_shortcut" else "record_start_shortcut",
        )
        if (captureStateHolder.isRecording.value) {
            context.startService(ScreenCaptureService.stopIntent(context))
        } else {
            context.startActivity(
                CaptureShortcutActivity.createIntent(
                    context = context,
                    mode = ScreenCaptureService.MODE_RECORD,
                ),
            )
        }
    }
}
