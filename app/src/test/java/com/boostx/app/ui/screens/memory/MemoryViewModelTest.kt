package com.boostx.app.ui.screens.memory

import androidx.compose.ui.graphics.ImageBitmap
import com.boostx.app.data.source.AppIconLoader
import com.boostx.app.domain.analytics.AnalyticsTracker
import com.boostx.app.domain.analytics.NoOpAnalyticsTracker
import com.boostx.app.domain.model.ActiveSessionState
import com.boostx.app.domain.model.CleanableAppCandidate
import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.CleanupRun
import com.boostx.app.domain.model.KeepApp
import com.boostx.app.domain.model.LastBoostStats
import com.boostx.app.domain.model.MemorySamplingSource
import com.boostx.app.domain.model.MemorySnapshot
import com.boostx.app.domain.model.OverlayConfig
import com.boostx.app.domain.model.Profile
import com.boostx.app.domain.model.RecentAppUsageItem
import com.boostx.app.domain.model.RecentAppsUsageResult
import com.boostx.app.domain.model.SavedSystemSettingsSnapshot
import com.boostx.app.domain.model.SessionMemorySample
import com.boostx.app.domain.model.ShizukuAvailability
import com.boostx.app.domain.model.ShizukuProcessMemoryInfo
import com.boostx.app.domain.model.UsageTimestampsResult
import com.boostx.app.domain.repository.AppPreferencesRepository
import com.boostx.app.domain.repository.MemoryCleanupGateway
import com.boostx.app.domain.repository.MemoryRepository
import com.boostx.app.domain.repository.ShizukuMemoryGateway
import com.boostx.app.domain.repository.ProfileRepository
import com.boostx.app.domain.repository.TimeProvider
import com.boostx.app.domain.repository.UsageAccessChecker
import com.boostx.app.domain.usecase.MemoryCleaner
import com.boostx.app.service.ActiveSessionHolder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MemoryViewModelTest {

    @Test
    fun visibility_startsMemoryObserverOnlyWhileVisibleAndStopsWhenHidden() {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        try {
            runTest(dispatcher) {
                val repo = FakeViewModelMemoryRepo()
                val vm = createViewModel(memoryRepo = repo, dispatcher = dispatcher)
                val collectJob = launch { vm.uiState.collect {} }
                runCurrent()

                assertEquals(0, repo.activeMemoryObservers)

                vm.setScreenVisible(true)
                runCurrent()
                assertEquals(1, repo.activeMemoryObservers)

                vm.setScreenVisible(false)
                runCurrent()
                assertEquals(0, repo.activeMemoryObservers)

                collectJob.cancel()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun cleanNow_runsCleanerUpdatesResultAndTicksDownCooldownOnlyWhileVisible() {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        try {
            runTest(dispatcher) {
                val repo = FakeViewModelMemoryRepo(
                    snapshotSequence = listOf(2000L, 2000L, 2000L, 2450L, 2450L, 2450L),
                )
                val vm = createViewModel(memoryRepo = repo, dispatcher = dispatcher)
                val collectJob = launch { vm.uiState.collect {} }
                vm.setScreenVisible(true)
                runCurrent()

                vm.onCleanNowClick()
                runCurrent()
                assertTrue(vm.uiState.value.isCleaning)

                advanceTimeBy(3_000L)
                runCurrent()

                val stateAfter = vm.uiState.value
                assertFalse(stateAfter.isCleaning)
                assertNotNull(stateAfter.lastCleanupResult)
                assertEquals(450L, stateAfter.lastCleanupResult?.freedMb)
                assertEquals(1, stateAfter.recentCleanups.size)
                assertTrue(stateAfter.cooldownSecondsRemaining in 58..60)

                advanceTimeBy(60_000L)
                runCurrent()
                assertEquals(0, vm.uiState.value.cooldownSecondsRemaining)
                assertNull(vm.uiState.value.cooldownMessage)

                collectJob.cancel()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun selectAggressiveness_persistsToDefaultProfile() {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        try {
            runTest(dispatcher) {
                val profileRepo = FakeProfileRepository()
                val vm = createViewModel(profileRepo = profileRepo, dispatcher = dispatcher)
                val collectJob = launch { vm.uiState.collect {} }
                runCurrent()

                assertEquals(CleanupAggressiveness.BALANCED, vm.uiState.value.selectedAggressiveness)

                vm.onSelectAggressiveness(CleanupAggressiveness.STRONG)
                runCurrent()

                assertEquals(CleanupAggressiveness.STRONG, vm.uiState.value.selectedAggressiveness)
                assertEquals(CleanupAggressiveness.STRONG, profileRepo.getDefaultProfile().cleanupAggressiveness)

                collectJob.cancel()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun shizukuMode_offByDefaultThenSetupListsTopUsersExcludesProtectedAndClosesApp() {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        try {
            runTest(dispatcher) {
                val prefs = FakePrefsRepo()
                val shizuku = FakeShizukuGateway(
                    initialAvailability = ShizukuAvailability.READY,
                    shizukuModeFlow = prefs.shizukuModeFlow,
                    initialProcesses = listOf(
                        ShizukuProcessMemoryInfo("com.spotify.music", 400_000L),
                        ShizukuProcessMemoryInfo("com.example.heavy", 307_200L),
                    ),
                )
                val gateway = FakeGateway(
                    apps = listOf(
                        CleanableAppCandidate("com.spotify.music", "Spotify", false, true),
                        CleanableAppCandidate("com.example.heavy", "Heavy App", false, true),
                    ),
                )
                val vm = createViewModel(
                    prefsRepo = prefs,
                    cleanupGateway = gateway,
                    shizukuGateway = shizuku,
                    dispatcher = dispatcher,
                )
                val collectJob = launch { vm.uiState.collect {} }
                vm.setScreenVisible(true)
                runCurrent()

                // Off by default: locked state with empty top list
                assertFalse(vm.uiState.value.shizukuModeEnabled)
                assertTrue(vm.uiState.value.topMemoryUsers.isEmpty())

                // Setup unlocks and loads ranked list excluding protected keep-list app
                vm.onSetupShizukuClick()
                runCurrent()

                assertTrue(vm.uiState.value.shizukuModeEnabled)
                assertEquals(1, vm.uiState.value.topMemoryUsers.size)
                assertEquals("com.example.heavy", vm.uiState.value.topMemoryUsers[0].packageName)
                assertEquals(300L, vm.uiState.value.topMemoryUsers[0].memoryMb)

                // Closing removes app and calls force-stop
                vm.onCloseTopMemoryUser("com.example.heavy")
                runCurrent()

                assertEquals(listOf("com.example.heavy"), shizuku.forceStoppedPackages)
                assertTrue(vm.uiState.value.topMemoryUsers.isEmpty())
                assertEquals("Closed Heavy App via Shizuku.", vm.uiState.value.shizukuActionMessage)

                collectJob.cancel()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun cleanNow_protectsCurrentlyActiveGamePackageDuringActiveSession() {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        try {
            runTest(dispatcher) {
                val gateway = FakeGateway(
                    apps = listOf(
                        CleanableAppCandidate("com.game.active", "Active Game", isSystemApp = false, isLaunchable = true),
                        CleanableAppCandidate("com.example.bg", "Other App", isSystemApp = false, isLaunchable = true),
                    ),
                )
                val sessionHolder = ActiveSessionHolder().apply {
                    setSession(
                        ActiveSessionState(
                            isActive = true,
                            packageName = "com.game.active",
                            gameName = "Active Game",
                        ),
                    )
                }
                val vm = createViewModel(
                    cleanupGateway = gateway,
                    activeSessionHolder = sessionHolder,
                    dispatcher = dispatcher,
                )
                val collectJob = launch { vm.uiState.collect {} }
                vm.onSelectAggressiveness(CleanupAggressiveness.STRONG)
                vm.setScreenVisible(true)
                runCurrent()

                vm.onCleanNowClick()
                runCurrent()
                advanceTimeBy(3_000L)
                runCurrent()

                assertFalse("com.game.active" in gateway.killedPackages)
                assertTrue("com.example.bg" in gateway.killedPackages)
                collectJob.cancel()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun recentApps_loadsUsageAndTogglesKeepProtection() {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        try {
            runTest(dispatcher) {
                val repo = FakeViewModelMemoryRepo()
                val recentItems = listOf(
                    RecentAppUsageItem(
                        packageName = "com.example.chat",
                        appName = "ChatApp",
                        lastUsedAtMs = 9_999_900_000L,
                        totalTimeInForegroundMs = 1_200_000L,
                        isRecentlyActive = true,
                        isProtected = false,
                    ),
                )
                val gateway = FakeGateway(recentItems = recentItems)
                val events = mutableListOf<String>()
                val tracker = object : AnalyticsTracker by NoOpAnalyticsTracker {
                    override fun logFeatureUsed(featureName: String, detail: String?) {
                        events += "$featureName:${detail.orEmpty()}"
                    }
                }
                val vm = createViewModel(
                    memoryRepo = repo,
                    cleanupGateway = gateway,
                    usageGranted = true,
                    analyticsTracker = tracker,
                    dispatcher = dispatcher,
                )
                val collectJob = launch { vm.uiState.collect {} }
                vm.setScreenVisible(true)
                runCurrent()

                assertEquals(1, vm.uiState.value.recentAppUsages.size)
                assertFalse(vm.uiState.value.recentAppUsages[0].isProtected)

                vm.onToggleKeepApp("com.example.chat", true)
                runCurrent()

                assertTrue(vm.uiState.value.recentAppUsages[0].isProtected)
                assertTrue("keep_running_toggled:keep" in events)
                collectJob.cancel()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun TestScope.createViewModel(
        memoryRepo: FakeViewModelMemoryRepo = FakeViewModelMemoryRepo(),
        profileRepo: FakeProfileRepository = FakeProfileRepository(),
        prefsRepo: FakePrefsRepo = FakePrefsRepo(),
        cleanupGateway: FakeGateway = FakeGateway(),
        shizukuGateway: FakeShizukuGateway = FakeShizukuGateway(shizukuModeFlow = prefsRepo.shizukuModeFlow),
        usageGranted: Boolean = true,
        activeSessionHolder: ActiveSessionHolder = ActiveSessionHolder(),
        analyticsTracker: AnalyticsTracker = NoOpAnalyticsTracker,
        dispatcher: kotlinx.coroutines.CoroutineDispatcher,
    ): MemoryViewModel {
        val timeProvider = object : TimeProvider {
            override fun nowWallMs(): Long = 10_000_000_000L + testScheduler.currentTime
            override fun elapsedRealtimeMs(): Long = testScheduler.currentTime
        }
        val cleaner = MemoryCleaner(
            memoryRepository = memoryRepo,
            cleanupGateway = cleanupGateway,
            shizukuGateway = shizukuGateway,
            timeProvider = timeProvider,
            workerDispatcher = dispatcher,
            analyticsTracker = analyticsTracker,
        )
        return MemoryViewModel(
            memoryRepository = memoryRepo,
            profileRepository = profileRepo,
            appPreferencesRepository = prefsRepo,
            memoryCleaner = cleaner,
            shizukuGateway = shizukuGateway,
            usageAccessChecker = object : UsageAccessChecker {
                override fun hasUsageStatsAccess(): Boolean = usageGranted
            },
            appIconLoader = FakeIconLoader,
            activeSessionHolder = activeSessionHolder,
            analyticsTracker = analyticsTracker,
        )
    }

    private object FakeIconLoader : AppIconLoader {
        override fun getCachedIcon(packageName: String): ImageBitmap? = null
        override suspend fun loadIcon(packageName: String): ImageBitmap? = null
    }

    private class FakePrefsRepo : AppPreferencesRepository {
        val shizukuModeFlow = MutableStateFlow(false)
        override fun observeOnboardingCompleted(): Flow<Boolean> = MutableStateFlow(true)
        override suspend fun setOnboardingCompleted(completed: Boolean) = Unit
        override fun observeOverlayConfig(): Flow<OverlayConfig> = MutableStateFlow(OverlayConfig())
        override suspend fun getOverlayConfig(): OverlayConfig = OverlayConfig()
        override suspend fun updateOverlayPosition(xDp: Float, yDp: Float) = Unit
        override suspend fun updateOverlayAppearance(scale: Float, alpha: Float) = Unit
        override suspend fun setOverlayCollapsed(collapsed: Boolean) = Unit
        override fun observeLastBoostStats(): Flow<LastBoostStats?> = MutableStateFlow(null)
        override suspend fun saveLastBoostStats(stats: LastBoostStats) = Unit
        override fun observeSavedSettingsSnapshot(): Flow<SavedSystemSettingsSnapshot> =
            MutableStateFlow(SavedSystemSettingsSnapshot())
        override suspend fun getSavedSettingsSnapshot(): SavedSystemSettingsSnapshot =
            SavedSystemSettingsSnapshot()
        override suspend fun saveSettingsSnapshot(snapshot: SavedSystemSettingsSnapshot) = Unit
        override suspend fun clearSettingsSnapshot() = Unit
        override fun observeShizukuModeEnabled(): Flow<Boolean> = shizukuModeFlow
        override suspend fun isShizukuModeEnabled(): Boolean = shizukuModeFlow.value
        override suspend fun setShizukuModeEnabled(enabled: Boolean) {
            shizukuModeFlow.value = enabled
        }
    }

    private class FakeShizukuGateway(
        initialAvailability: ShizukuAvailability = ShizukuAvailability.NOT_INSTALLED,
        private val shizukuModeFlow: StateFlow<Boolean>,
        initialProcesses: List<ShizukuProcessMemoryInfo> = emptyList(),
    ) : ShizukuMemoryGateway {
        private val _availability = MutableStateFlow(initialAvailability)
        override val availability: StateFlow<ShizukuAvailability> = _availability.asStateFlow()

        private var processes = initialProcesses.toMutableList()
        val forceStoppedPackages = mutableListOf<String>()

        override fun refreshAvailability(): ShizukuAvailability = _availability.value
        override fun requestPermission() = Unit
        override fun openShizukuAppOrStore(): Boolean = true
        override suspend fun isReadyAndEnabled(): Boolean =
            shizukuModeFlow.value && _availability.value == ShizukuAvailability.READY

        override suspend fun queryProcessMemory(): Result<List<ShizukuProcessMemoryInfo>> =
            Result.success(processes.toList())

        override suspend fun forceStopPackage(packageName: String): Result<Boolean> {
            forceStoppedPackages += packageName
            processes.removeAll { it.processName.substringBefore(':') == packageName }
            return Result.success(true)
        }

        override suspend fun trimMemory(packageName: String, level: String): Result<Boolean> =
            Result.success(false)
    }

    private class FakeGateway(
        private val apps: List<CleanableAppCandidate> = listOf(
            CleanableAppCandidate("com.example.a", "App A", isSystemApp = false, isLaunchable = true),
        ),
        private val recentItems: List<RecentAppUsageItem> = emptyList(),
    ) : MemoryCleanupGateway {
        val killedPackages = mutableListOf<String>()

        override suspend fun getLaunchableApps(): List<CleanableAppCandidate> = apps
        override suspend fun getBuiltInProtectedPackages(): Set<String> = emptySet()
        override suspend fun getForegroundPackage(nowWallMs: Long): String? = null
        override suspend fun getUsageTimestamps(nowWallMs: Long): UsageTimestampsResult =
            UsageTimestampsResult(true, emptyMap())
        override suspend fun killBackgroundPackage(packageName: String): Boolean {
            killedPackages += packageName
            return true
        }
        override suspend fun getRecentAppsUsage(
            nowWallMs: Long,
            protectedPackages: Set<String>,
            limit: Int,
        ): RecentAppsUsageResult = RecentAppsUsageResult(
            usageAccessGranted = true,
            items = recentItems.map { item ->
                item.copy(isProtected = item.packageName in protectedPackages)
            },
        )
    }

    private class FakeProfileRepository : ProfileRepository {
        private val profileFlow = MutableStateFlow(Profile.createDefault())
        override fun observeProfiles(): Flow<List<Profile>> = profileFlow.map { listOf(it) }
        override fun observeProfile(profileId: Long): Flow<Profile?> = profileFlow
        override suspend fun ensureDefaultProfile(): Profile = profileFlow.value
        override suspend fun getDefaultProfile(): Profile = profileFlow.value
        override suspend fun getProfile(profileId: Long): Profile? = profileFlow.value
        override suspend fun getProfileForGame(packageName: String): Profile = profileFlow.value
        override suspend fun saveProfile(profile: Profile): Long {
            profileFlow.value = profile
            return profile.id
        }
        override suspend fun saveGameCustomProfile(packageName: String, gameName: String, profile: Profile): Long = 2L
        override suspend fun deleteCustomProfile(profileId: Long) = Unit
    }

    private class FakeViewModelMemoryRepo(
        private val snapshotSequence: List<Long> = listOf(2000L, 2000L, 2000L, 2300L, 2300L, 2300L),
    ) : MemoryRepository {
        var activeMemoryObservers = 0
            private set

        private var readIdx = 0
        private val _snapshots = MutableStateFlow(MemorySnapshot.fromMb(8192L, 2400L, ownFootprintMb = 48L))
        override val snapshots: StateFlow<MemorySnapshot> = _snapshots.asStateFlow()
        override val isSamplingActive: StateFlow<Boolean> = MutableStateFlow(false).asStateFlow()

        private val runsFlow = MutableStateFlow<List<CleanupRun>>(emptyList())
        private val keepSet = MutableStateFlow(setOf("com.spotify.music"))
        private val samplesFlow = MutableStateFlow<List<SessionMemorySample>>(emptyList())

        override fun observeMemory(source: MemorySamplingSource): Flow<MemorySnapshot> = flow {
            activeMemoryObservers++
            try {
                _snapshots.collect { emit(it) }
            } finally {
                activeMemoryObservers--
            }
        }

        override fun setSamplingActive(source: MemorySamplingSource, active: Boolean) = Unit

        override suspend fun readSnapshot(): MemorySnapshot {
            val avail = snapshotSequence.getOrElse(readIdx) { snapshotSequence.lastOrNull() ?: 2000L }
            readIdx++
            return MemorySnapshot.fromMb(8192L, avail, ownFootprintMb = 48L).also {
                _snapshots.value = it
            }
        }

        override suspend fun readOwnFootprintMb(): Long? = 48L
        override fun onTrimMemory(level: Int) = Unit
        override fun onUiForegrounded() = Unit
        override fun observeRecentCleanups(limit: Int): Flow<List<CleanupRun>> = runsFlow.map { it.take(limit) }
        override fun observeLatestCleanup(): Flow<CleanupRun?> = runsFlow.map { it.firstOrNull() }
        override suspend fun getLatestCleanup(): CleanupRun? = runsFlow.value.firstOrNull()
        override suspend fun getRecentCleanups(limit: Int): List<CleanupRun> = runsFlow.value.take(limit)

        override suspend fun recordCleanupRun(run: CleanupRun): Long {
            val id = runsFlow.value.size + 1L
            runsFlow.value = listOf(run.copy(id = id)) + runsFlow.value
            return id
        }

        override fun observeKeepApps(): Flow<List<KeepApp>> = keepSet.map { it.map(::KeepApp) }
        override fun observeKeepPackageNames(): Flow<Set<String>> = keepSet
        override fun observeKeepCount(): Flow<Int> = keepSet.map { it.size }
        override suspend fun getKeepPackageNames(): Set<String> = keepSet.value
        override suspend fun setAppKept(packageName: String, kept: Boolean) {
            keepSet.value = if (kept) {
                keepSet.value + packageName
            } else {
                keepSet.value - packageName
            }
        }
        override suspend fun seedKeepListIfNeeded(defaultPackages: Collection<String>) = Unit
        override fun observeLatestSessionMemorySamples(): Flow<List<SessionMemorySample>> = samplesFlow
        override fun observeAllSessionMemorySamples(): Flow<List<SessionMemorySample>> = samplesFlow
        override fun observeSessionMemorySamples(sessionId: Long): Flow<List<SessionMemorySample>> = samplesFlow
        override suspend fun saveSessionMemorySamples(sessionId: Long, samples: List<SessionMemorySample>) = Unit
    }
}
