package com.boostx.app.ui.screens.memory

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boostx.app.data.source.AppIconLoader
import com.boostx.app.domain.model.AppMemoryUsageItem
import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.CleanupOutcome
import com.boostx.app.domain.model.CleanupResult
import com.boostx.app.domain.model.CleanupRun
import com.boostx.app.domain.model.CleanupTrigger
import com.boostx.app.domain.model.MemorySamplingSource
import com.boostx.app.domain.model.MemorySnapshot
import com.boostx.app.domain.model.Profile
import com.boostx.app.domain.model.SessionMemorySample
import com.boostx.app.domain.model.ShizukuAvailability
import com.boostx.app.domain.repository.AppPreferencesRepository
import com.boostx.app.domain.repository.MemoryRepository
import com.boostx.app.domain.repository.ProfileRepository
import com.boostx.app.domain.repository.ShizukuMemoryGateway
import com.boostx.app.domain.repository.UsageAccessChecker
import com.boostx.app.domain.usecase.MemoryCleaner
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
) : ViewModel() {

    private val isScreenVisible = MutableStateFlow(false)
    private val snapshotState = MutableStateFlow(memoryRepository.snapshots.value)
    private val usageAccessGranted = MutableStateFlow(usageAccessChecker.hasUsageStatsAccess())
    private val isCleaning = MutableStateFlow(false)
    private val cooldownSecondsRemaining = MutableStateFlow(0)
    private val cooldownMessage = MutableStateFlow<String?>(null)
    private val lastCleanupResult = MutableStateFlow<CleanupResult?>(null)

    private val isShizukuSetupExpanded = MutableStateFlow(false)
    private val isLoadingTopMemoryUsers = MutableStateFlow(false)
    private val rawTopMemoryUsers = MutableStateFlow<List<AppMemoryUsageItem>>(emptyList())
    private val topMemoryUsersError = MutableStateFlow<String?>(null)
    private val shizukuActionMessage = MutableStateFlow<String?>(null)
    private val closingPackages = MutableStateFlow<Set<String>>(emptySet())
    private val appIcons = MutableStateFlow<Map<String, ImageBitmap>>(emptyMap())

    private var cooldownTickerJob: Job? = null
    private var topUsersJob: Job? = null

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
        lastCleanupResult,
    ) { cleaning, cooldownSec, cooldownMsg, lastResult ->
        CleanupInteractionHolder(
            isCleaning = cleaning,
            cooldownSeconds = cooldownSec,
            cooldownMessage = cooldownMsg,
            lastResult = lastResult,
        )
    }

    private val historyFlow = combine(
        memoryRepository.observeKeepCount(),
        memoryRepository.observeRecentCleanups(limit = 20),
        memoryRepository.observeLatestSessionMemorySamples(),
    ) { keepCount, cleanups, sessionSamples ->
        HistoryHolder(
            protectedCount = keepCount,
            recentCleanups = cleanups,
            sessionSamples = sessionSamples,
        )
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
        appIcons,
    ) { enabled, availability, expanded, dynamic, icons ->
        val uiItems = dynamic.rawUsers.map { item ->
            TopMemoryUserUiItem(
                packageName = item.packageName,
                appName = item.appName,
                memoryMb = item.memoryMb,
                icon = icons[item.packageName] ?: appIconLoader.getCachedIcon(item.packageName),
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
        historyFlow,
        shizukuSectionFlow,
    ) { env, interaction, history, shizuku ->
        MemoryUiState(
            snapshot = env.snapshot,
            selectedAggressiveness = env.aggressiveness,
            usageAccessGranted = env.usageAccessGranted,
            protectedAppsCount = history.protectedCount,
            isCleaning = interaction.isCleaning,
            cooldownSecondsRemaining = interaction.cooldownSeconds,
            cooldownMessage = interaction.cooldownMessage,
            lastCleanupResult = interaction.lastResult,
            recentCleanups = history.recentCleanups,
            lastSessionSamples = history.sessionSamples,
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
            usageAccessGranted.value = usageAccessChecker.hasUsageStatsAccess()
            shizukuGateway.refreshAvailability()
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
            }
        }
    }

    fun onCleanNowClick() {
        if (isCleaning.value) return
        viewModelScope.launch {
            isCleaning.value = true
            val selected = uiState.value.selectedAggressiveness
            val outcome = runCatching {
                memoryCleaner(
                    aggressiveness = selected,
                    trigger = CleanupTrigger.MANUAL,
                )
            }.getOrNull()
            isCleaning.value = false

            when (outcome) {
                is CleanupOutcome.Completed -> {
                    lastCleanupResult.value = outcome.result
                    snapshotState.value = outcome.result.after
                    cooldownMessage.value = null
                    updateCooldownTicker(memoryCleaner.remainingCooldownSeconds())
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
                is CleanupOutcome.AlreadyCleanedForSession, null -> Unit
            }
        }
    }

    fun onSetupShizukuClick() {
        isShizukuSetupExpanded.value = true
        shizukuActionMessage.value = null
        val availability = shizukuGateway.refreshAvailability()
        viewModelScope.launch {
            appPreferencesRepository.setShizukuModeEnabled(true)
            if (availability == ShizukuAvailability.PERMISSION_NOT_GRANTED) {
                shizukuGateway.requestPermission()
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
            } else {
                val availability = shizukuGateway.refreshAvailability()
                if (availability == ShizukuAvailability.PERMISSION_NOT_GRANTED) {
                    shizukuGateway.requestPermission()
                } else if (availability == ShizukuAvailability.READY) {
                    loadTopMemoryUsersInternal()
                }
            }
        }
    }

    fun onRequestShizukuPermission() {
        shizukuGateway.requestPermission()
    }

    fun onOpenShizukuApp() {
        shizukuGateway.openShizukuAppOrStore()
    }

    fun onRefreshShizukuAndTopUsers() {
        shizukuActionMessage.value = null
        val availability = shizukuGateway.refreshAvailability()
        if (availability == ShizukuAvailability.READY && uiState.value.shizukuModeEnabled) {
            loadTopMemoryUsersInternal()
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
                if (result.closed) {
                    rawTopMemoryUsers.update { list ->
                        list.filterNot { it.packageName == packageName }
                    }
                    loadTopMemoryUsersInternal()
                }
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

            val currentIcons = appIcons.value
            result.items.forEach { item ->
                if (item.packageName !in currentIcons) {
                    appIconLoader.loadIcon(item.packageName)?.let { bitmap ->
                        appIcons.update { existing -> existing + (item.packageName to bitmap) }
                    }
                }
            }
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
        val lastResult: CleanupResult?,
    )

    private data class HistoryHolder(
        val protectedCount: Int,
        val recentCleanups: List<CleanupRun>,
        val sessionSamples: List<SessionMemorySample>,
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
