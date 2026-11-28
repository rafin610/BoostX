package com.boostx.app.domain.usecase

import com.boostx.app.domain.model.BoostStepStatus
import com.boostx.app.domain.model.BoostStepType
import com.boostx.app.domain.model.CleanableAppCandidate
import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.CleanupRun
import com.boostx.app.domain.model.KeepApp
import com.boostx.app.domain.model.LastBoostStats
import com.boostx.app.domain.model.MemorySamplingSource
import com.boostx.app.domain.model.MemorySnapshot
import com.boostx.app.domain.model.OverlayConfig
import com.boostx.app.domain.model.Profile
import com.boostx.app.domain.model.SavedSystemSettingsSnapshot
import com.boostx.app.domain.model.ScreenOrientation
import com.boostx.app.domain.model.SessionMemorySample
import com.boostx.app.domain.model.UsageTimestampsResult
import com.boostx.app.domain.repository.AppPreferencesRepository
import com.boostx.app.domain.repository.ApplySettingOutcome
import com.boostx.app.domain.repository.MemoryCleanupGateway
import com.boostx.app.domain.repository.MemoryRepository
import com.boostx.app.domain.repository.NoOpShizukuMemoryGateway
import com.boostx.app.domain.repository.SystemSettingsController
import com.boostx.app.domain.repository.TimeProvider
import com.boostx.app.util.BoostXPermission
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PrepareBoostSessionUseCaseTest {

    @Test
    fun buildPlannedSteps_includesOnlyEnabledProfileFeatures() {
        runTest {
            val useCase = createUseCase(this)
            val profile = Profile.createDefault().copy(
                dnd = true,
                freeMemory = false,
                keepScreenOn = false,
                lockBrightness = true,
                floatingStats = true,
            )

            val steps = useCase.buildPlannedSteps(profile)

            assertEquals(
                listOf(BoostStepType.DND, BoostStepType.SCREEN, BoostStepType.OVERLAY),
                steps.map { it.type },
            )
        }
    }

    @Test
    fun buildPlannedSteps_fallsBackToSessionPrepWhenAllTogglesOff() {
        runTest {
            val useCase = createUseCase(this)
            val profile = Profile.createDefault().copy(
                dnd = false,
                freeMemory = false,
                keepScreenOn = false,
                lockBrightness = false,
                floatingStats = false,
            )

            val steps = useCase.buildPlannedSteps(profile)

            assertEquals(listOf(BoostStepType.SESSION_PREP), steps.map { it.type })
        }
    }

    @Test
    fun executeStep_memoryHonesty_reportsNothingFreedWhenDeltaIsZero() = runTest {
        val prefs = FakePreferencesRepo()
        val memoryRepo = FakeMemoryRepository(
            snapshotSequence = listOf(2000L, 2000L, 2000L, 2000L, 2000L, 2000L),
        )
        val useCase = createUseCase(
            testScope = this,
            memoryRepository = memoryRepo,
            preferences = prefs,
        )
        val profile = Profile.createDefault()

        val result = useCase.executeStep(
            stepType = BoostStepType.MEMORY,
            gamePackageName = "com.example.game",
            profile = profile,
            overlayPermissionGranted = true,
            sessionGuardKey = "session-1",
        )

        assertEquals(BoostStepStatus.COMPLETED, result.step.status)
        assertEquals("Already lean · nothing freed", result.step.label)
        assertEquals(0L, result.memoryFreedMb)
        assertEquals(0L, prefs.savedLastBoost?.freedMb)
        assertEquals(1, memoryRepo.recordedRuns.size)
    }

    @Test
    fun executeStep_memorySmallFreed_reportsAlreadyLeanWithMeasuredMb() = runTest {
        val prefs = FakePreferencesRepo()
        val memoryRepo = FakeMemoryRepository(
            snapshotSequence = listOf(2000L, 2000L, 2000L, 2090L, 2090L, 2090L),
        )
        val useCase = createUseCase(
            testScope = this,
            memoryRepository = memoryRepo,
            preferences = prefs,
        )
        val profile = Profile.createDefault()

        val result = useCase.executeStep(
            stepType = BoostStepType.MEMORY,
            gamePackageName = "com.example.game",
            profile = profile,
            overlayPermissionGranted = true,
            sessionGuardKey = "session-2",
        )

        assertEquals(BoostStepStatus.COMPLETED, result.step.status)
        assertEquals("Already lean · freed 90 MB", result.step.label)
        assertEquals(90L, result.memoryFreedMb)
    }

    @Test
    fun executeStep_memoryMeasured_formatsGbExcludesTargetGameAndPersistsStats() = runTest {
        val prefs = FakePreferencesRepo()
        val memoryRepo = FakeMemoryRepository(
            snapshotSequence = listOf(2000L, 2000L, 2000L, 3433L, 3433L, 3433L),
        )
        val gateway = FakeMemoryCleanupGateway(
            apps = listOf(
                CleanableAppCandidate("com.example.game", "Example Game", isSystemApp = false, isLaunchable = true),
                CleanableAppCandidate("com.bg.app", "Background App", isSystemApp = false, isLaunchable = true),
            ),
        )
        val useCase = createUseCase(
            testScope = this,
            memoryRepository = memoryRepo,
            gateway = gateway,
            preferences = prefs,
        )
        val profile = Profile.createDefault().copy(
            cleanupAggressiveness = CleanupAggressiveness.STRONG,
        )

        val result = useCase.executeStep(
            stepType = BoostStepType.MEMORY,
            gamePackageName = "com.example.game",
            profile = profile,
            overlayPermissionGranted = true,
            sessionGuardKey = "session-3",
        )

        assertEquals(BoostStepStatus.COMPLETED, result.step.status)
        assertEquals("Freed 1.4 GB of memory", result.step.label)
        assertEquals(1433L, result.memoryFreedMb)
        assertEquals(1433L, prefs.savedLastBoost?.freedMb)
        assertEquals(listOf("com.bg.app"), gateway.killedPackages)
    }

    @Test
    fun executeStep_memoryNegativeDelta_reportsCheckedWithNegativeMb() = runTest {
        val memoryRepo = FakeMemoryRepository(
            snapshotSequence = listOf(2200L, 2200L, 2200L, 2150L, 2150L, 2150L),
        )
        val useCase = createUseCase(
            testScope = this,
            memoryRepository = memoryRepo,
        )

        val result = useCase.executeStep(
            stepType = BoostStepType.MEMORY,
            gamePackageName = "com.example.game",
            profile = Profile.createDefault(),
            overlayPermissionGranted = true,
            sessionGuardKey = "session-neg",
        )

        assertEquals(BoostStepStatus.COMPLETED, result.step.status)
        assertEquals("Memory checked · -50 MB", result.step.label)
        assertEquals(-50L, result.memoryFreedMb)
    }

    @Test
    fun executeStep_memoryRespectsCooldownAndOncePerSessionGuard() = runTest {
        val useCase = createUseCase(this)
        val profile = Profile.createDefault()

        val first = useCase.executeStep(
            stepType = BoostStepType.MEMORY,
            gamePackageName = "com.example.game",
            profile = profile,
            overlayPermissionGranted = true,
            sessionGuardKey = "session-guard",
        )
        assertEquals(BoostStepStatus.COMPLETED, first.step.status)

        val cooldownHit = useCase.executeStep(
            stepType = BoostStepType.MEMORY,
            gamePackageName = "com.example.game",
            profile = profile,
            overlayPermissionGranted = true,
            sessionGuardKey = "session-guard-2",
        )
        assertEquals(BoostStepStatus.SKIPPED, cooldownHit.step.status)
        assertEquals("Just cleaned. Try again in 60 s", cooldownHit.step.label)

        delay(61_000L)

        val secondAfterCooldown = useCase.executeStep(
            stepType = BoostStepType.MEMORY,
            gamePackageName = "com.example.game",
            profile = profile,
            overlayPermissionGranted = true,
            sessionGuardKey = "session-guard",
        )
        assertEquals(BoostStepStatus.COMPLETED, secondAfterCooldown.step.status)
        assertEquals("Memory already cleaned for this session", secondAfterCooldown.step.label)
        assertEquals(0L, secondAfterCooldown.memoryFreedMb)
    }

    @Test
    fun executeStep_skippedDndAndOverlay_exposeMissingPermissionsOnlyForThoseSteps() = runTest {
        val controller = FakeSettingsController(
            dndOutcome = ApplySettingOutcome(applied = false, missingPermission = true),
            screenOutcome = ApplySettingOutcome(applied = false, missingPermission = true),
        )
        val useCase = createUseCase(this, controller = controller)
        val profile = Profile.createDefault().copy(
            keepScreenOn = false,
            lockBrightness = true,
            floatingStats = true,
        )

        val dndResult = useCase.executeStep(
            stepType = BoostStepType.DND,
            gamePackageName = "com.example.game",
            profile = profile,
            overlayPermissionGranted = false,
        )
        val screenResult = useCase.executeStep(
            stepType = BoostStepType.SCREEN,
            gamePackageName = "com.example.game",
            profile = profile,
            overlayPermissionGranted = false,
        )
        val overlayResult = useCase.executeStep(
            stepType = BoostStepType.OVERLAY,
            gamePackageName = "com.example.game",
            profile = profile,
            overlayPermissionGranted = false,
        )

        assertEquals(BoostStepStatus.SKIPPED, dndResult.step.status)
        assertEquals(BoostXPermission.DND_ACCESS, dndResult.step.missingPermission)

        assertEquals(BoostStepStatus.SKIPPED, screenResult.step.status)
        assertEquals(BoostXPermission.WRITE_SETTINGS, screenResult.step.missingPermission)

        assertEquals(BoostStepStatus.SKIPPED, overlayResult.step.status)
        assertEquals(BoostXPermission.OVERLAY, overlayResult.step.missingPermission)
    }

    @Test
    fun executeStep_screenKeepAwakeCompletedEvenWhenBrightnessPermissionMissing() = runTest {
        val controller = FakeSettingsController(
            screenOutcome = ApplySettingOutcome(applied = false, missingPermission = true),
        )
        val useCase = createUseCase(this, controller = controller)
        val profile = Profile.createDefault().copy(
            keepScreenOn = true,
            lockBrightness = true,
        )

        val result = useCase.executeStep(
            stepType = BoostStepType.SCREEN,
            gamePackageName = "com.example.game",
            profile = profile,
            overlayPermissionGranted = true,
        )

        assertEquals(BoostStepStatus.COMPLETED, result.step.status)
        assertEquals(BoostXPermission.WRITE_SETTINGS, result.step.missingPermission)
        assertNull(result.step.missingPermission.takeIf { it != BoostXPermission.WRITE_SETTINGS })
    }

    private fun createUseCase(
        testScope: TestScope,
        controller: SystemSettingsController = FakeSettingsController(),
        memoryRepository: MemoryRepository = FakeMemoryRepository(),
        gateway: MemoryCleanupGateway = FakeMemoryCleanupGateway(),
        preferences: AppPreferencesRepository = FakePreferencesRepo(),
    ): PrepareBoostSessionUseCase {
        val cleaner = MemoryCleaner(
            memoryRepository = memoryRepository,
            cleanupGateway = gateway,
            shizukuGateway = NoOpShizukuMemoryGateway,
            timeProvider = FakeTimeProvider(testScope.testScheduler),
            workerDispatcher = UnconfinedTestDispatcher(testScope.testScheduler),
        )
        return PrepareBoostSessionUseCase(
            systemSettingsController = controller,
            memoryCleaner = cleaner,
            preferencesRepository = preferences,
        )
    }

    private class FakeSettingsController(
        private val dndOutcome: ApplySettingOutcome = ApplySettingOutcome(applied = true),
        private val screenOutcome: ApplySettingOutcome = ApplySettingOutcome(applied = true),
    ) : SystemSettingsController {
        override suspend fun applyDoNotDisturb(): ApplySettingOutcome = dndOutcome
        override suspend fun applyScreenSettings(
            lockBrightness: Boolean,
            brightnessPercent: Int,
            orientation: ScreenOrientation,
        ): ApplySettingOutcome = screenOutcome
        override suspend fun restoreSavedSettings(): Boolean = true
    }

    private class FakeTimeProvider(
        private val scheduler: TestCoroutineScheduler,
    ) : TimeProvider {
        override fun nowWallMs(): Long = 1_700_000_000_000L + scheduler.currentTime
        override fun elapsedRealtimeMs(): Long = scheduler.currentTime
    }

    private class FakeMemoryCleanupGateway(
        private val apps: List<CleanableAppCandidate> = listOf(
            CleanableAppCandidate("com.bg.app", "Background App", isSystemApp = false, isLaunchable = true),
        ),
    ) : MemoryCleanupGateway {
        val killedPackages = mutableListOf<String>()

        override suspend fun getLaunchableApps(): List<CleanableAppCandidate> = apps
        override suspend fun getBuiltInProtectedPackages(): Set<String> = emptySet()
        override suspend fun getForegroundPackage(nowWallMs: Long): String? = null
        override suspend fun getUsageTimestamps(nowWallMs: Long): UsageTimestampsResult =
            UsageTimestampsResult(
                usageAccessGranted = true,
                lastUsedByPackageMs = emptyMap(),
            )
        override suspend fun killBackgroundPackage(packageName: String): Boolean {
            killedPackages += packageName
            return true
        }
    }

    private class FakeMemoryRepository(
        private val snapshotSequence: List<Long> = listOf(2000L, 2000L, 2000L, 2300L, 2300L, 2300L),
    ) : MemoryRepository {
        val recordedRuns = mutableListOf<CleanupRun>()
        private val runsFlow = MutableStateFlow<List<CleanupRun>>(emptyList())
        private val keepFlow = MutableStateFlow<Set<String>>(emptySet())
        private val _snapshots = MutableStateFlow(MemorySnapshot.fromMb(8192L, 2000L))
        private var readIdx = 0

        override val snapshots: StateFlow<MemorySnapshot> = _snapshots.asStateFlow()
        override val isSamplingActive: StateFlow<Boolean> = MutableStateFlow(false).asStateFlow()

        override fun observeMemory(source: MemorySamplingSource): Flow<MemorySnapshot> = emptyFlow()
        override fun setSamplingActive(source: MemorySamplingSource, active: Boolean) = Unit

        override suspend fun readSnapshot(): MemorySnapshot {
            val avail = snapshotSequence.getOrElse(readIdx) { snapshotSequence.lastOrNull() ?: 2000L }
            readIdx++
            return MemorySnapshot.fromMb(totalMb = 8192L, availableMb = avail).also {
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
            val id = recordedRuns.size + 1L
            recordedRuns += run.copy(id = id)
            runsFlow.value = recordedRuns.asReversed()
            return id
        }

        override fun observeKeepApps(): Flow<List<KeepApp>> = emptyFlow()
        override fun observeKeepPackageNames(): Flow<Set<String>> = keepFlow
        override fun observeKeepCount(): Flow<Int> = keepFlow.map { it.size }
        override suspend fun getKeepPackageNames(): Set<String> = keepFlow.value
        override suspend fun setAppKept(packageName: String, kept: Boolean) = Unit
        override suspend fun seedKeepListIfNeeded(defaultPackages: Collection<String>) = Unit
        override fun observeLatestSessionMemorySamples(): Flow<List<SessionMemorySample>> = emptyFlow()
        override fun observeAllSessionMemorySamples(): Flow<List<SessionMemorySample>> = emptyFlow()
        override fun observeSessionMemorySamples(sessionId: Long): Flow<List<SessionMemorySample>> = emptyFlow()
        override suspend fun saveSessionMemorySamples(sessionId: Long, samples: List<SessionMemorySample>) = Unit
    }

    private class FakePreferencesRepo : AppPreferencesRepository {
        var savedLastBoost: LastBoostStats? = null

        override fun observeOnboardingCompleted(): Flow<Boolean> = MutableStateFlow(true)
        override suspend fun setOnboardingCompleted(completed: Boolean) = Unit
        override fun observeOverlayConfig(): Flow<OverlayConfig> = MutableStateFlow(OverlayConfig())
        override suspend fun getOverlayConfig(): OverlayConfig = OverlayConfig()
        override suspend fun updateOverlayPosition(xDp: Float, yDp: Float) = Unit
        override suspend fun updateOverlayAppearance(scale: Float, alpha: Float) = Unit
        override suspend fun setOverlayCollapsed(collapsed: Boolean) = Unit
        override fun observeLastBoostStats(): Flow<LastBoostStats?> = MutableStateFlow(savedLastBoost)
        override suspend fun saveLastBoostStats(stats: LastBoostStats) {
            savedLastBoost = stats
        }
        override fun observeSavedSettingsSnapshot(): Flow<SavedSystemSettingsSnapshot> =
            MutableStateFlow(SavedSystemSettingsSnapshot())
        override suspend fun getSavedSettingsSnapshot(): SavedSystemSettingsSnapshot =
            SavedSystemSettingsSnapshot()
        override suspend fun saveSettingsSnapshot(snapshot: SavedSystemSettingsSnapshot) = Unit
        override suspend fun clearSettingsSnapshot() = Unit
        override fun observeShizukuModeEnabled(): Flow<Boolean> = MutableStateFlow(false)
        override suspend fun isShizukuModeEnabled(): Boolean = false
        override suspend fun setShizukuModeEnabled(enabled: Boolean) = Unit
    }
}
