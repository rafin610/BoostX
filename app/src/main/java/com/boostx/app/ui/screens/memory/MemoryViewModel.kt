package com.boostx.app.ui.screens.memory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boostx.app.data.source.AppIconLoader
import com.boostx.app.domain.analytics.AnalyticsTracker
import com.boostx.app.domain.analytics.NoOpAnalyticsTracker
import com.boostx.app.domain.model.AppMemoryUsageItem
import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.CleanupOutcome
import com.boostx.app.domain.model.CleanupResult
import com.boostx.app.domain.model.CleanupRun
import com.boostx.app.domain.model.CleanupTrigger
import com.boostx.app.domain.model.MemorySamplingSource
import com.boostx.app.domain.model.MemorySnapshot
import com.boostx.app.domain.model.Profile
import com.boostx.app.domain.model.RecentAppUsageItem
import com.boostx.app.domain.model.SessionMemorySample
import com.boostx.app.domain.model.ShizukuAvailability
import com.boostx.app.domain.repository.AppPreferencesRepository
import com.boostx.app.domain.repository.MemoryRepository
import com.boostx.app.domain.repository.ProfileRepository
import com.boostx.app.domain.repository.ShizukuMemoryGateway
import com.boostx.app.domain.repository.UsageAccessChecker
import com.boostx.app.domain.usecase.MemoryCleaner
import com.boostx.app.service.ActiveSessionHolder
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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@HiltViewModel
class MemoryViewModel @Inject constructor(
    private val memoryRepository: MemoryRepository,
    private val profileRepository: ProfileRepository,
    private val appPreferencesRepository: AppPreferencesRepository,
    private val memoryCleaner: MemoryCleaner,
    private val shizukuGateway: ShizukuMemoryGateway,
    private val usageAccessChecker: UsageAccessChecker,
    private val appIconLoader: AppIconLoader,
    private val activeSessionHolder: ActiveSessionHolder,
    private val analyticsTracker: AnalyticsTracker,
) : ViewModel() {

    constructor(
        memoryRepository: MemoryRepository,
        profileRepository: ProfileRepository,
        appPreferencesRepository: AppPreferencesRepository,
        memoryCleaner: MemoryCleaner,
        shizukuGateway: ShizukuMemoryGateway,
        usageAccessChecker: UsageAccessChecker,
        appIconLoader: AppIconLoader,
    ) : this(
        memoryRepository = memoryRepository,
        profileRepository = profileRepository,
        appPreferencesRepository = appPreferencesRepository,
        memoryCleaner = memoryCleaner,
        shizukuGateway = shizukuGateway,
        usageAccessChecker = usageAccessChecker,
        appIconLoader = appIconLoader,
        activeSessionHolder = ActiveSessionHolder(),
        analyticsTracker = NoOpAnalyticsTracker,
    )

    private val isScreenVisible = MutableStateFlow(false)
    private val snapshotState = MutableStateFlow(memoryRepository.snapshots.value)
    private val usageAccessGranted = MutableStateFlow(usageAccessChecker.hasUsageStatsAccess())
    private val isCleaning = MutableStateFlow(false)
    private val cooldownSecondsRemaining = MutableStateFlow(0)
    private val cooldownMessage = MutableStateFlow<String?>(null)
    private val cleanupErrorMessage = MutableStateFlow<String?>(null)
    private val lastCleanupResult = MutableStateFlow<CleanupResult?>(null)

    private val isLoadingRecentApps = MutableStateFlow(false)
    private val rawRecentApps = MutableStateFlow<List<RecentAppUsageItem>>(emptyList())

    private val isShizukuSetupExpanded = MutableStateFlow(false)
    private val isLoadingTopMemoryUsers = MutableStateFlow(false)
    private val rawTopMemoryUsers = MutableStateFlow<List<AppMemoryUsageItem>>(emptyList())
    private val topMemoryUsersError = MutableStateFlow<String?>(null)
    private val shizukuActionMessage = MutableStateFlow<String?>(null)
    private val closingPackages = MutableStateFlow<Set<String>>(emptySet())

    private var cooldownTickerJob: Job? = null
    private var topUsersJob: Job? = null
    private var recentAppsJob: Job? = null

    private val defaultAggressivenessFlow = profileRepository.observeProfile(Profile.DEFAULT_ID)
        .map { it?.cleanupAggressiveness ?: CleanupAggressiveness.BALANCED }

    private val baseEnvironmentFlow = combine(
        snapshotState,
        defaultAggressivenessFlow,
        usageAccessGranted,
    ) { snapshot, aggressiveness, usageGranted ->
        BaseEnvironmentHolder(
            snapshot = snapshot,
            aggressiveness = aggressiveness,
            usageAccessGranted = usageGranted,
        )
    }

    private val cleanupInteractionFlow = combine(
        isCleaning,
        cooldownSecondsRemaining,
        cooldownMessage,
        cleanupErrorMessage,
        lastCleanupResult,
    ) { cleaning, cooldownSec, cooldownMsg, errorMsg, lastResult ->
        CleanupInteractionHolder(
            isCleaning = cleaning,
            cooldownSeconds = cooldownSec,
            cooldownMessage = cooldownMsg,
            errorMessage = errorMsg,
            lastResult = lastResult,
        )
    }

    private val historyFlow = combine(
        memoryRepository.observeKeepCount(),
        memoryRepository.observeRecentCleanups(limit = 20),
        memoryRepository.observeLatestSessionMemorySamples(),
        isLoadingRecentApps,
        rawRecentApps,
    ) { keepCount, cleanups, sessionSamples, loadingRecent, recentList ->
        HistoryHolder(
            protectedCount = keepCount,
            recentCleanups = cleanups,
            sessionSamples = sessionSamples,
            isLoadingRecentApps = loadingRecent,
            recentApps = recentList,
        )
    }

    private val recentAppsUiFlow = combine(
        historyFlow,
        memoryRepository.observeKeepPackageNames(),
        appIconLoader.observeCacheUpdates(),
    ) { history, keepPackages, _ ->
        val uiRecent = history.recentApps.map { item ->
            RecentAppUsageUiItem(
                packageName = item.packageName,
                appName = item.appName,
                lastUsedAtMs = item.lastUsedAtMs,
                totalTimeInForegroundMs = item.totalTimeInForegroundMs,
                isRecentlyActive = item.isRecentlyActive,
                isProtected = item.isProtected || item.packageName in keepPackages,
                icon = appIconLoader.getCachedIcon(item.packageName),
            )
        }
        history to uiRecent
    }

    private val shizukuSectionFlow = combine(
        appPreferencesRepository.observeShizukuModeEnabled(),
        shizukuGateway.availability,
        isShizukuSetupExpanded,
        combine(
            isLoadingTopMemoryUsers,
            rawTopMemoryUsers,
            topMemoryUsersError,
            shizukuActionMessage,
            closingPackages,
        ) { loading, rawList, error, actionMsg, closing ->
            ShizukuDynamicState(
                isLoadingTopUsers = loading,
                rawUsers = rawList,
                error = error,
                actionMessage = actionMsg,
                closingPackages = closing,
            )
        },
        appIconLoader.observeCacheUpdates(),
    ) { enabled, availability, expanded, dynamic, _ ->
        val uiItems = dynamic.rawUsers.map { item ->
            TopMemoryUserUiItem(
                packageName = item.packageName,
                appName = item.appName,
                memoryMb = item.memoryMb,
                icon = appIconLoader.getCachedIcon(item.packageName),
                isClosing = item.packageName in dynamic.closingPackages,
            )
        }
        ShizukuSectionHolder(
            modeEnabled = enabled,
            availability = availability,
            setupExpanded = expanded,
            isLoadingTopUsers = dynamic.isLoadingTopUsers,
            topUsers = uiItems,
            error = dynamic.error,
            actionMessage = dynamic.actionMessage,
        )
    }

    val uiState: StateFlow<MemoryUiState> = combine(
        baseEnvironmentFlow,
        cleanupInteractionFlow,
        recentAppsUiFlow,
        shizukuSectionFlow,
    ) { env, interaction, (history, recentAppsUi), shizuku ->
        MemoryUiState(
            snapshot = env.snapshot,
            selectedAggressiveness = env.aggressiveness,
            usageAccessGranted = env.usageAccessGranted,
            protectedAppsCount = history.protectedCount,
            isCleaning = interaction.isCleaning,
            cooldownSecondsRemaining = interaction.cooldownSeconds,
            cooldownMessage = interaction.cooldownMessage,
            cleanupErrorMessage = interaction.errorMessage,
            lastCleanupResult = interaction.lastResult,
            recentCleanups = history.recentCleanups,
            lastSessionSamples = history.sessionSamples,
            isLoadingRecentApps = history.isLoadingRecentApps,
            recentAppUsages = recentAppsUi,
            shizukuModeEnabled = shizuku.modeEnabled,
            shizukuAvailability = shizuku.availability,
            isShizukuSetupExpanded = shizuku.setupExpanded,
            isLoadingTopMemoryUsers = shizuku.isLoadingTopUsers,
            topMemoryUsers = shizuku.topUsers,
            topMemoryUsersError = shizuku.error,
            shizukuActionMessage = shizuku.actionMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = MemoryUiState(
            snapshot = snapshotState.value,
            usageAccessGranted = usageAccessGranted.value,
            shizukuAvailability = shizukuGateway.availability.value,
        ),
    )

    init {
        observeVisibleMemory()
        observeShizukuTopUsersRefresh()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeVisibleMemory() {
        viewModelScope.launch {
            isScreenVisible.flatMapLatest { visible ->
                if (!visible) {
                    emptyFlow()
                } else {
                    memoryRepository.observeMemory(MemorySamplingSource.MEMORY_SCREEN)
                }
            }.collect { snapshot ->
                snapshotState.value = snapshot
            }
        }
    }

    private fun observeShizukuTopUsersRefresh() {
        viewModelScope.launch {
            combine(
                isScreenVisible,
                appPreferencesRepository.observeShizukuModeEnabled(),
                shizukuGateway.availability,
            ) { visible, enabled, availability ->
                Triple(visible, enabled, availability)
            }
                .distinctUntilChanged()
                .collect { (visible, enabled, availability) ->
                    if (!enabled || availability != ShizukuAvailability.READY) {
                        rawTopMemoryUsers.value = emptyList()
                        topMemoryUsersError.value = null
                        isLoadingTopMemoryUsers.value = false
                    } else if (visible) {
                        loadTopMemoryUsersInternal()
                    }
                }
        }
    }

    fun setScreenVisible(visible: Boolean) {
        isScreenVisible.value = visible
        if (visible) {
            val prevUsage = usageAccessGranted.value
            val currentUsage = usageAccessChecker.hasUsageStatsAccess()
            usageAccessGranted.value = currentUsage
            if (!prevUsage && currentUsage) {
                analyticsTracker.logPermissionResult(
                    permissionName = "usage_access",
                    granted = true,
                    surface = "memory_screen",
                )
            }
            shizukuGateway.refreshAvailability()
            if (currentUsage) {
                loadRecentAppsUsageInternal()
            } else {
                rawRecentApps.value = emptyList()
            }
            viewModelScope.launch {
                val remaining = memoryCleaner.remainingCooldownSeconds()
                updateCooldownTicker(remaining)
            }
        } else {
            cooldownTickerJob?.cancel()
            cooldownTickerJob = null
        }
    }

    fun onSelectAggressiveness(level: CleanupAggressiveness) {
        viewModelScope.launch {
            val currentDefault = profileRepository.getDefaultProfile()
            if (currentDefault.cleanupAggressiveness != level) {
                profileRepository.saveProfile(
                    currentDefault.copy(cleanupAggressiveness = level),
                )
                analyticsTracker.logFeatureUsed("cleanup_aggressiveness_changed", level.name)
            }
        }
    }

    fun onCleanNowClick() {
        if (isCleaning.value) return
        cleanupErrorMessage.value = null
        viewModelScope.launch {
            isCleaning.value = true
            val selected = uiState.value.selectedAggressiveness
            val activeGamePkg = activeSessionHolder.sessionState.value
                .takeIf { it.isActive }
                ?.packageName
            val outcome = runCatching {
                memoryCleaner(
                    aggressiveness = selected,
                    trigger = CleanupTrigger.MANUAL,
                    targetGamePackageName = activeGamePkg,
                )
            }.getOrElse { error ->
                isCleaning.value = false
                cleanupErrorMessage.value = "Memory cleanup could not complete. Try again."
                analyticsTracker.logNonFatalError("memory_cleaner", error::class.java.simpleName)
                return@launch
            }
            isCleaning.value = false

            when (outcome) {
                is CleanupOutcome.Completed -> {
                    lastCleanupResult.value = outcome.result
                    snapshotState.value = outcome.result.after
                    cooldownMessage.value = null
                    updateCooldownTicker(memoryCleaner.remainingCooldownSeconds())
                    if (usageAccessGranted.value) {
                        loadRecentAppsUsageInternal()
                    }
                    if (
                        uiState.value.shizukuModeEnabled &&
                        uiState.value.shizukuAvailability == ShizukuAvailability.READY
                    ) {
                        loadTopMemoryUsersInternal()
                    }
                }
                is CleanupOutcome.Cooldown -> {
                    cooldownMessage.value = outcome.message
                    updateCooldownTicker(outcome.remainingSeconds)
                }
                is CleanupOutcome.AlreadyCleanedForSession -> Unit
            }
        }
    }

    fun onSetupShizukuClick() {
        isShizukuSetupExpanded.value = true
        shizukuActionMessage.value = null
        val availability = shizukuGateway.refreshAvailability()
        viewModelScope.launch {
            appPreferencesRepository.setShizukuModeEnabled(true)
            analyticsTracker.logAdvancedModeEnabled(availability)
            if (availability == ShizukuAvailability.PERMISSION_NOT_GRANTED) {
                requestShizukuPermissionInternal()
            } else if (availability == ShizukuAvailability.READY) {
                loadTopMemoryUsersInternal()
            }
        }
    }

    fun onToggleShizukuMode(enabled: Boolean) {
        shizukuActionMessage.value = null
        isShizukuSetupExpanded.value = enabled
        viewModelScope.launch {
            appPreferencesRepository.setShizukuModeEnabled(enabled)
            if (!enabled) {
                rawTopMemoryUsers.value = emptyList()
                topMemoryUsersError.value = null
                analyticsTracker.logFeatureUsed("shizuku_mode_disabled")
            } else {
                val availability = shizukuGateway.refreshAvailability()
                analyticsTracker.logAdvancedModeEnabled(availability)
                if (availability == ShizukuAvailability.PERMISSION_NOT_GRANTED) {
                    requestShizukuPermissionInternal()
                } else if (availability == ShizukuAvailability.READY) {
                    loadTopMemoryUsersInternal()
                }
            }
        }
    }

    fun onRequestShizukuPermission() {
        requestShizukuPermissionInternal()
    }

    private fun requestShizukuPermissionInternal() {
        if (shizukuGateway.shouldShowPermissionRationale()) {
            shizukuActionMessage.value =
                "Permission was denied earlier. Open Shizuku → Authorized applications to allow BoostX."
            return
        }
        shizukuGateway.requestPermission()
    }

    fun onOpenShizukuApp() {
        shizukuGateway.openShizukuAppOrStore()
    }

    fun onRefreshShizukuAndTopUsers() {
        shizukuActionMessage.value = null
        val prevUsage = usageAccessGranted.value
        val currentUsage = usageAccessChecker.hasUsageStatsAccess()
        usageAccessGranted.value = currentUsage
        if (!prevUsage && currentUsage) {
            analyticsTracker.logPermissionResult("usage_access", true, "memory_screen")
        }
        if (currentUsage) {
            loadRecentAppsUsageInternal()
        }

        val prevAvailability = shizukuGateway.availability.value
        val availability = shizukuGateway.refreshAvailability()
        if (
            availability == ShizukuAvailability.READY &&
            uiState.value.shizukuModeEnabled &&
            prevAvailability == ShizukuAvailability.READY
        ) {
            loadTopMemoryUsersInternal()
        }
    }

    fun onRefreshRecentApps() {
        val currentUsage = usageAccessChecker.hasUsageStatsAccess()
        usageAccessGranted.value = currentUsage
        if (currentUsage) {
            loadRecentAppsUsageInternal()
        } else {
            rawRecentApps.value = emptyList()
        }
    }

    fun onToggleKeepApp(packageName: String, keep: Boolean) {
        viewModelScope.launch {
            memoryRepository.setAppKept(packageName = packageName, kept = keep)
            analyticsTracker.logFeatureUsed("keep_running_toggled", if (keep) "keep" else "unkeep")
        }
    }

    fun onCloseTopMemoryUser(packageName: String) {
        if (packageName in closingPackages.value) return
        viewModelScope.launch {
            closingPackages.update { it + packageName }
            val result = runCatching {
                memoryCleaner.closeAppFromTopList(packageName)
            }.getOrNull()
            closingPackages.update { it - packageName }

            if (result != null) {
                shizukuActionMessage.value = result.message
                snapshotState.value = memoryRepository.snapshots.value
                analyticsTracker.logFeatureUsed(
                    featureName = "top_memory_close_app",
                    detail = if (result.closed) "closed" else "not_closed",
                )
                if (result.closed) {
                    rawTopMemoryUsers.update { list ->
                        list.filterNot { it.packageName == packageName }
                    }
                    loadTopMemoryUsersInternal()
                }
            }
        }
    }

    private fun loadRecentAppsUsageInternal() {
        recentAppsJob?.cancel()
        recentAppsJob = viewModelScope.launch {
            if (rawRecentApps.value.isEmpty()) {
                isLoadingRecentApps.value = true
            }
            val result = runCatching {
                memoryCleaner.loadRecentAppsUsage(limit = 12)
            }.getOrNull()
            isLoadingRecentApps.value = false
            if (result != null) {
                usageAccessGranted.value = result.usageAccessGranted
                rawRecentApps.value = result.items
                appIconLoader.preloadIcons(result.items.map { it.packageName })
            }
        }
    }

    private fun loadTopMemoryUsersInternal() {
        topUsersJob?.cancel()
        topUsersJob = viewModelScope.launch {
            isLoadingTopMemoryUsers.value = true
            topMemoryUsersError.value = null
            val result = runCatching {
                memoryCleaner.loadTopMemoryUsers()
            }.getOrNull()
            isLoadingTopMemoryUsers.value = false

            if (result == null) {
                topMemoryUsersError.value = "Could not read app memory right now."
                return@launch
            }
            rawTopMemoryUsers.value = result.items
            topMemoryUsersError.value = result.errorMessage
            appIconLoader.preloadIcons(result.items.map { it.packageName })
        }
    }

    private fun updateCooldownTicker(initialRemainingSeconds: Int) {
        cooldownTickerJob?.cancel()
        if (initialRemainingSeconds <= 0) {
            cooldownSecondsRemaining.value = 0
            cooldownMessage.value = null
            return
        }

        cooldownSecondsRemaining.value = initialRemainingSeconds
        cooldownMessage.value = "Just cleaned. Try again in $initialRemainingSeconds s"

        if (!isScreenVisible.value) return

        cooldownTickerJob = viewModelScope.launch {
            while (isActive && isScreenVisible.value) {
                delay(1_000L)
                val next = memoryCleaner.remainingCooldownSeconds()
                cooldownSecondsRemaining.value = next
                if (next <= 0) {
                    cooldownMessage.value = null
                    break
                } else {
                    cooldownMessage.value = "Just cleaned. Try again in $next s"
                }
            }
        }
    }

    private data class BaseEnvironmentHolder(
        val snapshot: MemorySnapshot,
        val aggressiveness: CleanupAggressiveness,
        val usageAccessGranted: Boolean,
    )

    private data class CleanupInteractionHolder(
        val isCleaning: Boolean,
        val cooldownSeconds: Int,
        val cooldownMessage: String?,
        val errorMessage: String?,
        val lastResult: CleanupResult?,
    )

    private data class HistoryHolder(
        val protectedCount: Int,
        val recentCleanups: List<CleanupRun>,
        val sessionSamples: List<SessionMemorySample>,
        val isLoadingRecentApps: Boolean,
        val recentApps: List<RecentAppUsageItem>,
    )

    private data class ShizukuDynamicState(
        val isLoadingTopUsers: Boolean,
        val rawUsers: List<AppMemoryUsageItem>,
        val error: String?,
        val actionMessage: String?,
        val closingPackages: Set<String>,
    )

    private data class ShizukuSectionHolder(
        val modeEnabled: Boolean,
        val availability: ShizukuAvailability,
        val setupExpanded: Boolean,
        val isLoadingTopUsers: Boolean,
        val topUsers: List<TopMemoryUserUiItem>,
        val error: String?,
        val actionMessage: String?,
    )
}
