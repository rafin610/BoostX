package com.boostx.app.ui.screens.memory

import androidx.compose.ui.graphics.ImageBitmap
import com.boostx.app.BuildConfig
import com.boostx.app.data.source.AppIconLoader
import com.boostx.app.domain.model.CleanableAppCandidate
import com.boostx.app.domain.model.CleanupRun
import com.boostx.app.domain.model.KeepApp
import com.boostx.app.domain.model.MemorySamplingSource
import com.boostx.app.domain.model.MemorySnapshot
import com.boostx.app.domain.model.SessionMemorySample
import com.boostx.app.domain.model.UsageTimestampsResult
import com.boostx.app.domain.repository.MemoryCleanupGateway
import com.boostx.app.domain.repository.MemoryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class KeepAppsViewModelTest {

    @Test
    fun init_prefillsDefaultKeepAppsFiltersSystemAppsAndCountsProtected() {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        try {
            runTest(dispatcher) {
                val repo = FakeKeepMemoryRepository(
                    initialKeepPackages = setOf("com.stale.uninstalled"),
                )
                val gateway = FakeGateway(
                    apps = listOf(
                        CleanableAppCandidate(BuildConfig.APPLICATION_ID, "BoostX", isSystemApp = false, isLaunchable = true),
                        CleanableAppCandidate("com.android.settings", "Settings", isSystemApp = true, isLaunchable = true),
                        CleanableAppCandidate("com.spotify.music", "Spotify", isSystemApp = false, isLaunchable = true, isKeepDefaultCategory = true),
                        CleanableAppCandidate("com.whatsapp", "WhatsApp", isSystemApp = false, isLaunchable = true, isKeepDefaultCategory = true),
                        CleanableAppCandidate("com.example.shop", "ShopApp", isSystemApp = false, isLaunchable = true, isKeepDefaultCategory = false),
                    ),
                )
                val vm = KeepAppsViewModel(repo, gateway, FakeIconLoader())
                val collectJob = launch { vm.uiState.collect {} }

                advanceUntilIdle()

                val state = vm.uiState.value
                assertFalse(state.isLoading)
                assertEquals(listOf("ShopApp", "Spotify", "WhatsApp"), state.apps.map { it.name })
                assertEquals(2, state.protectedCount)
                assertTrue(state.apps.first { it.packageName == "com.spotify.music" }.isProtected)
                assertTrue(state.apps.first { it.packageName == "com.whatsapp" }.isProtected)
                assertFalse(state.apps.first { it.packageName == "com.example.shop" }.isProtected)
                assertFalse("com.stale.uninstalled" in repo.getKeepPackageNames())

                collectJob.cancel()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun toggleAndSearch_updatesPersistenceProtectedCountAndFilteredApps() {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        try {
            runTest(dispatcher) {
                val repo = FakeKeepMemoryRepository()
                val gateway = FakeGateway(
                    apps = listOf(
                        CleanableAppCandidate("com.spotify.music", "Spotify", isSystemApp = false, isLaunchable = true, isKeepDefaultCategory = true),
                        CleanableAppCandidate("com.google.android.apps.maps", "Maps", isSystemApp = false, isLaunchable = true, isKeepDefaultCategory = true),
                        CleanableAppCandidate("com.example.reader", "Reader", isSystemApp = false, isLaunchable = true, isKeepDefaultCategory = false),
                    ),
                )
                val vm = KeepAppsViewModel(repo, gateway, FakeIconLoader())
                val collectJob = launch { vm.uiState.collect {} }
                advanceUntilIdle()

                assertEquals(2, vm.uiState.value.protectedCount)

                vm.onToggleApp("com.example.reader", true)
                advanceUntilIdle()
                assertEquals(3, vm.uiState.value.protectedCount)

                vm.onToggleApp("com.spotify.music", false)
                advanceUntilIdle()
                assertEquals(2, vm.uiState.value.protectedCount)

                vm.onSearchQueryChange("map")
                advanceUntilIdle()
                assertEquals(listOf("Maps"), vm.uiState.value.filteredApps.map { it.name })

                collectJob.cancel()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun init_excludesBuiltInProtectedUserAppsSuchAsAccessibilityOrLauncher() {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        try {
            runTest(dispatcher) {
                val repo = FakeKeepMemoryRepository()
                val gateway = FakeGateway(
                    apps = listOf(
                        CleanableAppCandidate("com.thirdparty.launcher", "Nova", isSystemApp = false, isLaunchable = true),
                        CleanableAppCandidate("com.thirdparty.a11y", "AccessHelper", isSystemApp = false, isLaunchable = true),
                        CleanableAppCandidate("com.example.shop", "ShopApp", isSystemApp = false, isLaunchable = true),
                    ),
                    builtInProtected = setOf("com.thirdparty.launcher", "com.thirdparty.a11y"),
                )
                val vm = KeepAppsViewModel(repo, gateway, FakeIconLoader())
                val collectJob = launch { vm.uiState.collect {} }

                advanceUntilIdle()

                assertEquals(listOf("ShopApp"), vm.uiState.value.apps.map { it.name })
                collectJob.cancel()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class FakeIconLoader : AppIconLoader {
        override fun getCachedIcon(packageName: String): ImageBitmap? = null
        override suspend fun loadIcon(packageName: String): ImageBitmap? = null
    }

    private class FakeGateway(
        private val apps: List<CleanableAppCandidate>,
        private val builtInProtected: Set<String> = emptySet(),
    ) : MemoryCleanupGateway {
        override suspend fun getLaunchableApps(): List<CleanableAppCandidate> = apps
        override suspend fun getBuiltInProtectedPackages(): Set<String> = builtInProtected
        override suspend fun getForegroundPackage(nowWallMs: Long): String? = null
        override suspend fun getUsageTimestamps(nowWallMs: Long): UsageTimestampsResult =
            UsageTimestampsResult(true, emptyMap())
        override suspend fun killBackgroundPackage(packageName: String): Boolean = true
    }

    private class FakeKeepMemoryRepository(
        initialKeepPackages: Set<String> = emptySet(),
    ) : MemoryRepository {
        private val keepSet = LinkedHashSet<String>(initialKeepPackages)
        private val keepFlow = MutableStateFlow(keepSet.toSet())
        private var seeded = false

        override val snapshots: StateFlow<MemorySnapshot> = MutableStateFlow(MemorySnapshot.Empty).asStateFlow()
        override val isSamplingActive: StateFlow<Boolean> = MutableStateFlow(false).asStateFlow()
        override fun observeMemory(source: MemorySamplingSource): Flow<MemorySnapshot> = emptyFlow()
        override fun setSamplingActive(source: MemorySamplingSource, active: Boolean) = Unit
        override suspend fun readSnapshot(): MemorySnapshot = MemorySnapshot.Empty
        override suspend fun readOwnFootprintMb(): Long? = null
        override fun onTrimMemory(level: Int) = Unit
        override fun onUiForegrounded() = Unit
        override fun observeRecentCleanups(limit: Int): Flow<List<CleanupRun>> = emptyFlow()
        override fun observeLatestCleanup(): Flow<CleanupRun?> = emptyFlow()
        override suspend fun getLatestCleanup(): CleanupRun? = null
        override suspend fun getRecentCleanups(limit: Int): List<CleanupRun> = emptyList()
        override suspend fun recordCleanupRun(run: CleanupRun): Long = 1L
        override fun observeKeepApps(): Flow<List<KeepApp>> =
            keepFlow.map { set -> set.sorted().map { KeepApp(it) } }
        override fun observeKeepPackageNames(): Flow<Set<String>> = keepFlow
        override fun observeKeepCount(): Flow<Int> = keepFlow.map { it.size }
        override suspend fun getKeepPackageNames(): Set<String> = keepSet.toSet()
        override suspend fun setAppKept(packageName: String, kept: Boolean) {
            if (kept) keepSet += packageName else keepSet -= packageName
            keepFlow.value = keepSet.toSet()
        }
        override suspend fun seedKeepListIfNeeded(defaultPackages: Collection<String>) {
            if (seeded) return
            seeded = true
            keepSet += defaultPackages
            keepFlow.value = keepSet.toSet()
        }
        override fun observeLatestSessionMemorySamples(): Flow<List<SessionMemorySample>> = emptyFlow()
        override fun observeAllSessionMemorySamples(): Flow<List<SessionMemorySample>> = emptyFlow()
        override fun observeSessionMemorySamples(sessionId: Long): Flow<List<SessionMemorySample>> = emptyFlow()
        override suspend fun saveSessionMemorySamples(sessionId: Long, samples: List<SessionMemorySample>) = Unit
    }
}
