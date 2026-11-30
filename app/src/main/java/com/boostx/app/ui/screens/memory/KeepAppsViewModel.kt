package com.boostx.app.ui.screens.memory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boostx.app.BuildConfig
import com.boostx.app.data.source.AppIconLoader
import com.boostx.app.domain.analytics.AnalyticsTracker
import com.boostx.app.domain.analytics.NoOpAnalyticsTracker
import com.boostx.app.domain.model.CleanableAppCandidate
import com.boostx.app.domain.repository.MemoryCleanupGateway
import com.boostx.app.domain.repository.MemoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class KeepAppsViewModel @Inject constructor(
    private val memoryRepository: MemoryRepository,
    private val cleanupGateway: MemoryCleanupGateway,
    private val appIconLoader: AppIconLoader,
    private val analyticsTracker: AnalyticsTracker,
) : ViewModel() {

    constructor(
        memoryRepository: MemoryRepository,
        cleanupGateway: MemoryCleanupGateway,
        appIconLoader: AppIconLoader,
    ) : this(
        memoryRepository = memoryRepository,
        cleanupGateway = cleanupGateway,
        appIconLoader = appIconLoader,
        analyticsTracker = NoOpAnalyticsTracker,
    )

    private val userApps = MutableStateFlow<List<CleanableAppCandidate>>(emptyList())
    private val searchQuery = MutableStateFlow("")
    private val isLoading = MutableStateFlow(true)

    val uiState: StateFlow<KeepAppsUiState> = combine(
        userApps,
        memoryRepository.observeKeepPackageNames(),
        searchQuery,
        appIconLoader.observeCacheUpdates(),
        isLoading,
    ) { candidates, keepPackages, query, _, loading ->
        val items = candidates.map { candidate ->
            KeepAppItem(
                packageName = candidate.packageName,
                name = candidate.name,
                isProtected = candidate.packageName in keepPackages,
                isDefaultCategory = candidate.isKeepDefaultCategory,
                icon = appIconLoader.getCachedIcon(candidate.packageName),
            )
        }
        KeepAppsUiState(
            apps = items,
            searchQuery = query,
            protectedCount = items.count { it.isProtected },
            isLoading = loading,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = KeepAppsUiState(),
    )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            if (userApps.value.isEmpty()) {
                isLoading.value = true
            }

            val allLaunchable = runCatching {
                cleanupGateway.getLaunchableApps()
            }.getOrDefault(emptyList())
            val builtInProtected = runCatching {
                cleanupGateway.getBuiltInProtectedPackages()
            }.getOrDefault(emptySet())

            val installedUserApps = allLaunchable
                .asSequence()
                .filter {
                    it.isLaunchable &&
                        !it.isSystemApp &&
                        it.packageName != BuildConfig.APPLICATION_ID &&
                        it.packageName !in builtInProtected
                }
                .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
                .toList()

            val defaultPackages = installedUserApps
                .asSequence()
                .filter { it.isKeepDefaultCategory }
                .map { it.packageName }
                .toList()
            memoryRepository.seedKeepListIfNeeded(defaultPackages)

            if (installedUserApps.isNotEmpty()) {
                val installedPackageSet = installedUserApps.map { it.packageName }.toSet()
                val stalePackages = memoryRepository.getKeepPackageNames()
                    .filter { it !in installedPackageSet }
                for (stalePkg in stalePackages) {
                    memoryRepository.setAppKept(stalePkg, false)
                }
            }

            userApps.value = installedUserApps
            isLoading.value = false
            appIconLoader.preloadIcons(installedUserApps.map { it.packageName })
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onToggleApp(packageName: String, keep: Boolean) {
        viewModelScope.launch {
            memoryRepository.setAppKept(packageName = packageName, kept = keep)
            analyticsTracker.logFeatureUsed("keep_running_toggled", if (keep) "keep" else "unkeep")
        }
    }
}
