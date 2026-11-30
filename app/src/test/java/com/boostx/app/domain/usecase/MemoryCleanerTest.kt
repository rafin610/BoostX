package com.boostx.app.domain.usecase

import com.boostx.app.domain.analytics.AnalyticsTracker
import com.boostx.app.domain.analytics.NoOpAnalyticsTracker
import com.boostx.app.domain.model.CleanableAppCandidate
import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.CleanupMode
import com.boostx.app.domain.model.CleanupOutcome
import com.boostx.app.domain.model.CleanupResult
import com.boostx.app.domain.model.CleanupRun
import com.boostx.app.domain.model.CleanupTrigger
import com.boostx.app.domain.model.KeepApp
import com.boostx.app.domain.model.MemorySamplingSource
import com.boostx.app.domain.model.MemorySnapshot
import com.boostx.app.domain.model.SessionMemorySample
import com.boostx.app.domain.model.ShizukuAvailability
import com.boostx.app.domain.model.ShizukuProcessMemoryInfo
import com.boostx.app.domain.model.UsageTimestampsResult
import com.boostx.app.domain.repository.MemoryCleanupGateway
import com.boostx.app.domain.repository.MemoryRepository
import com.boostx.app.domain.repository.NoOpShizukuMemoryGateway
import com.boostx.app.domain.repository.ShizukuMemoryGateway
import com.boostx.app.domain.repository.TimeProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MemoryCleanerTest {

    @Test
    fun computeMedian_handlesOddEvenAndSingleValues() {
        assertEquals(2100L, MemoryCleaner.computeMedian(listOf(2400L, 1800L, 2100L)))
        assertEquals(2150L, MemoryCleaner.computeMedian(listOf(2000L, 2100L, 2200L, 2500L)))
        assertEquals(1500L, MemoryCleaner.computeMedian(listOf(1500L)))
        assertEquals(0L, MemoryCleaner.computeMedian(emptyList()))
    }

    @Test
    fun clean_usesMedianBaselineAndMedianAfterSamplesAndSavesCleanupRun() = runTest {
        // 3 baseline samples -> median 2100 MB; 3 after samples -> median 2500 MB => freed = 400 MB
        val memoryRepo = FakeMemoryRepository(
            snapshotSequence = listOf(1800L, 2400L, 2100L, 2200L, 2900L, 2500L),
        )
        val gateway = FakeMemoryCleanupGateway(
            apps = listOf(
                app("com.example.social"),
                app("com.example.shop"),
            ),
        )
        val cleaner = createCleaner(memoryRepo = memoryRepo, gateway = gateway)

        val outcome = cleaner(aggressiveness = CleanupAggressiveness.STRONG)

        assertTrue(outcome is CleanupOutcome.Completed)
        val result = (outcome as CleanupOutcome.Completed).result
        assertEquals(2100L, result.availableBeforeMb)
        assertEquals(2500L, result.availableAfterMb)
        assertEquals(400L, result.freedMb)
        assertEquals(2, result.killedCount)
        assertEquals(CleanupMode.NORMAL, result.mode)
        assertEquals(CleanupAggressiveness.STRONG, result.effectiveAggressiveness)
        assertEquals(listOf("com.example.social", "com.example.shop"), gateway.killedPackages)
        // Baseline 600ms + 1 kill delay 15ms + settle 1500ms + after 600ms = 2715ms
        assertEquals(2715L, result.durationMs)
        assertEquals(1, memoryRepo.recordedRuns.size)
        assertEquals(400L, memoryRepo.recordedRuns.single().freedMb)
        assertEquals("Freed 400 MB across 2 background apps.", result.verdict)
    }

    @Test
    fun clean_reportsZeroAndNegativeFreedMbHonestlyWithoutClamping() = runTest {
        val zeroRepo = FakeMemoryRepository(
            snapshotSequence = listOf(2200L, 2200L, 2200L, 2200L, 2200L, 2200L),
        )
        val zeroCleaner = createCleaner(
            memoryRepo = zeroRepo,
            gateway = FakeMemoryCleanupGateway(apps = listOf(app("com.example.a"))),
        )

        val zeroOutcome = zeroCleaner(aggressiveness = CleanupAggressiveness.STRONG) as CleanupOutcome.Completed
        assertEquals(0L, zeroOutcome.result.freedMb)
        assertEquals(0L, zeroRepo.recordedRuns.single().freedMb)
        assertEquals("Your phone was already running lean. Freed 0 MB.", zeroOutcome.result.verdict)

        val negativeRepo = FakeMemoryRepository(
            snapshotSequence = listOf(2400L, 2400L, 2400L, 2280L, 2280L, 2280L),
        )
        val negativeCleaner = createCleaner(
            memoryRepo = negativeRepo,
            gateway = FakeMemoryCleanupGateway(apps = listOf(app("com.example.a"))),
        )

        val negativeOutcome =
            negativeCleaner(aggressiveness = CleanupAggressiveness.STRONG) as CleanupOutcome.Completed
        assertEquals(-120L, negativeOutcome.result.freedMb)
        assertEquals(-120L, negativeRepo.recordedRuns.single().freedMb)
        assertTrue(negativeOutcome.result.verdict.contains("120 MB"))
    }

    @Test
    fun clean_reportsPlainLeanVerdictWhenSmallAmountFreed() = runTest {
        val repo = FakeMemoryRepository(
            snapshotSequence = listOf(2000L, 2000L, 2000L, 2120L, 2120L, 2120L),
        )
        val cleaner = createCleaner(
            memoryRepo = repo,
            gateway = FakeMemoryCleanupGateway(apps = listOf(app("com.example.a"))),
        )

        val outcome = cleaner(aggressiveness = CleanupAggressiveness.STRONG) as CleanupOutcome.Completed
        assertEquals(120L, outcome.result.freedMb)
        assertEquals("Your phone was already running lean. Freed 120 MB.", outcome.result.verdict)
    }

    @Test
    fun clean_neverKillsProtectedKeepForegroundTargetGameOrSystemApps() = runTest {
        val memoryRepo = FakeMemoryRepository(
            initialKeepPackages = setOf("com.user.kept.app", "com.user.kept.messenger"),
            snapshotSequence = listOf(2000L, 2000L, 2000L, 2300L, 2300L, 2300L),
        )
        val gateway = FakeMemoryCleanupGateway(
            apps = listOf(
                app("com.boostx.app"),
                app("com.android.launcher3"),
                app("com.google.android.inputmethod.latin"),
                app("com.google.android.dialer"),
                app("com.google.android.apps.messaging"),
                app("com.google.android.deskclock"),
                app("com.system.vendor.service", isSystemApp = true),
                app("com.nonlaunchable.helper", isLaunchable = false),
                app("com.user.kept.app"),
                app("com.user.kept.messenger"),
                app("com.current.foreground"),
                app("com.target.game"),
                app("com.eligible.user.one"),
                app("com.eligible.user.two"),
            ),
            builtInProtected = setOf(
                "com.boostx.app",
                "com.android.launcher3",
                "com.google.android.inputmethod.latin",
                "com.google.android.dialer",
                "com.google.android.apps.messaging",
                "com.google.android.deskclock",
            ),
            foregroundPackage = "com.current.foreground",
        )
        val cleaner = createCleaner(memoryRepo = memoryRepo, gateway = gateway)

        val outcome = cleaner(
            aggressiveness = CleanupAggressiveness.STRONG,
            targetGamePackageName = "com.target.game",
        ) as CleanupOutcome.Completed

        assertEquals(listOf("com.eligible.user.one", "com.eligible.user.two"), gateway.killedPackages)
        assertEquals(2, outcome.result.killedCount)
    }

    @Test
    fun clean_appliesLightBalancedStrongAggressivenessFilters() = runTest {
        val nowWall = 10_000_000_000L
        val minute = 60_000L
        val hour = 60L * minute
        val candidates = listOf(
            app("com.used.2m"),
            app("com.used.14m"),
            app("com.used.16m"),
            app("com.used.23h"),
            app("com.used.25h"),
            app("com.never.used"),
        )
        val timestamps = mapOf(
            "com.used.2m" to (nowWall - 2 * minute),
            "com.used.14m" to (nowWall - 14 * minute),
            "com.used.16m" to (nowWall - 16 * minute),
            "com.used.23h" to (nowWall - 23 * hour),
            "com.used.25h" to (nowWall - 25 * hour),
        )

        val lightTargets = MemoryCleaner.filterTargets(
            candidates = candidates,
            builtInProtected = emptySet(),
            keepPackages = emptySet(),
            foregroundPackage = null,
            targetGamePackage = null,
            effectiveAggressiveness = CleanupAggressiveness.LIGHT,
            lastUsedByPackageMs = timestamps,
            nowWallMs = nowWall,
        ).map { it.packageName }
        assertEquals(listOf("com.used.25h", "com.never.used"), lightTargets)

        val balancedTargets = MemoryCleaner.filterTargets(
            candidates = candidates,
            builtInProtected = emptySet(),
            keepPackages = emptySet(),
            foregroundPackage = null,
            targetGamePackage = null,
            effectiveAggressiveness = CleanupAggressiveness.BALANCED,
            lastUsedByPackageMs = timestamps,
            nowWallMs = nowWall,
        ).map { it.packageName }
        assertEquals(
            listOf("com.used.16m", "com.used.23h", "com.used.25h", "com.never.used"),
            balancedTargets,
        )

        val strongTargets = MemoryCleaner.filterTargets(
            candidates = candidates,
            builtInProtected = emptySet(),
            keepPackages = emptySet(),
            foregroundPackage = null,
            targetGamePackage = null,
            effectiveAggressiveness = CleanupAggressiveness.STRONG,
            lastUsedByPackageMs = timestamps,
            nowWallMs = nowWall,
        ).map { it.packageName }
        assertEquals(candidates.map { it.packageName }, strongTargets)
    }

    @Test
    fun clean_fallsBackToStrongWhenUsageAccessMissingForLightOrBalanced() = runTest {
        val memoryRepo = FakeMemoryRepository()
        val gateway = FakeMemoryCleanupGateway(
            apps = listOf(app("com.recent.app")),
            usageAccessGranted = false,
            lastUsedByPackageMs = mapOf("com.recent.app" to 9_999_990_000L),
        )
        val cleaner = createCleaner(memoryRepo = memoryRepo, gateway = gateway)

        val outcome = cleaner(aggressiveness = CleanupAggressiveness.LIGHT) as CleanupOutcome.Completed

        assertEquals(CleanupAggressiveness.LIGHT, outcome.result.requestedAggressiveness)
        assertEquals(CleanupAggressiveness.STRONG, outcome.result.effectiveAggressiveness)
        assertTrue(outcome.result.usageAccessMissingFallback)
        assertEquals(listOf("com.recent.app"), gateway.killedPackages)
    }

    @Test
    fun clean_enforces60SecondCooldownAndAllowsAfterCooldownExpires() = runTest {
        val memoryRepo = FakeMemoryRepository()
        val gateway = FakeMemoryCleanupGateway(apps = listOf(app("com.example.a")))
        val cleaner = createCleaner(memoryRepo = memoryRepo, gateway = gateway)

        val first = cleaner(aggressiveness = CleanupAggressiveness.STRONG)
        assertTrue(first is CleanupOutcome.Completed)
        assertEquals(1, memoryRepo.recordedRuns.size)

        advanceTimeBy(15_000L)
        val cooldown = cleaner(aggressiveness = CleanupAggressiveness.STRONG)
        assertTrue(cooldown is CleanupOutcome.Cooldown)
        val cooldownState = cooldown as CleanupOutcome.Cooldown
        assertEquals(45, cooldownState.remainingSeconds)
        assertEquals("Just cleaned. Try again in 45 s", cooldownState.message)
        assertEquals(1, memoryRepo.recordedRuns.size)

        advanceTimeBy(45_000L)
        val second = cleaner(aggressiveness = CleanupAggressiveness.STRONG)
        assertTrue(second is CleanupOutcome.Completed)
        assertEquals(2, memoryRepo.recordedRuns.size)
    }

    @Test
    fun clean_allowsAtMostOneAutomaticPreLaunchCleanupPerSessionWhileManualRemainsAvailable() = runTest {
        val memoryRepo = FakeMemoryRepository()
        val gateway = FakeMemoryCleanupGateway(apps = listOf(app("com.example.a")))
        val cleaner = createCleaner(memoryRepo = memoryRepo, gateway = gateway)

        val firstPreLaunch = cleaner(
            aggressiveness = CleanupAggressiveness.STRONG,
            trigger = CleanupTrigger.PRE_LAUNCH,
            targetGamePackageName = "com.game.one",
            sessionGuardKey = "session-1",
        )
        assertTrue(firstPreLaunch is CleanupOutcome.Completed)

        advanceTimeBy(61_000L)

        // Same session pre-launch is skipped even after cooldown expires.
        val duplicatePreLaunch = cleaner(
            aggressiveness = CleanupAggressiveness.STRONG,
            trigger = CleanupTrigger.PRE_LAUNCH,
            targetGamePackageName = "com.game.one",
            sessionGuardKey = "session-1",
        )
        assertTrue(duplicatePreLaunch is CleanupOutcome.AlreadyCleanedForSession)
        assertEquals(1, memoryRepo.recordedRuns.size)

        // Manual cleanup still works after cooldown.
        val manual = cleaner(
            aggressiveness = CleanupAggressiveness.STRONG,
            trigger = CleanupTrigger.MANUAL,
        )
        assertTrue(manual is CleanupOutcome.Completed)
        assertEquals(2, memoryRepo.recordedRuns.size)
    }

    @Test
    fun clean_showsHintOnlyWhenTwoConsecutiveRunsFreeNothing() = runTest {
        val memoryRepo = FakeMemoryRepository(
            snapshotSequence = listOf(
                // Run 1: 0 MB freed -> no hint
                2000L, 2000L, 2000L, 2000L, 2000L, 2000L,
                // Run 2: -10 MB freed -> hint shown!
                2000L, 2000L, 2000L, 1990L, 1990L, 1990L,
                // Run 3: 300 MB freed -> no hint
                2000L, 2000L, 2000L, 2300L, 2300L, 2300L,
                // Run 4: 0 MB freed -> no hint (not consecutive!)
                2300L, 2300L, 2300L, 2300L, 2300L, 2300L,
            ),
        )
        val gateway = FakeMemoryCleanupGateway(apps = listOf(app("com.example.a")))
        val cleaner = createCleaner(memoryRepo = memoryRepo, gateway = gateway)

        val run1 = cleaner(CleanupAggressiveness.STRONG) as CleanupOutcome.Completed
        assertNull(run1.result.hint)

        advanceTimeBy(60_000L)
        val run2 = cleaner(CleanupAggressiveness.STRONG) as CleanupOutcome.Completed
        assertEquals(MemoryCleaner.HINT_NOT_HELPING, run2.result.hint)

        advanceTimeBy(60_000L)
        val run3 = cleaner(CleanupAggressiveness.STRONG) as CleanupOutcome.Completed
        assertNull(run3.result.hint)

        advanceTimeBy(60_000L)
        val run4 = cleaner(CleanupAggressiveness.STRONG) as CleanupOutcome.Completed
        assertNull(run4.result.hint)
    }

    @Test
    fun clean_seedsKeepListDefaultsOnlyOnceBeforeFiltering() = runTest {
        val memoryRepo = FakeMemoryRepository()
        val gateway = FakeMemoryCleanupGateway(
            apps = listOf(
                app("com.spotify.music", isKeepDefault = true),
                app("com.example.other", isKeepDefault = false),
            ),
        )
        val cleaner = createCleaner(memoryRepo = memoryRepo, gateway = gateway)

        cleaner(CleanupAggressiveness.STRONG)

        assertFalse(gateway.killedPackages.contains("com.spotify.music"))
        assertEquals(listOf("com.example.other"), gateway.killedPackages)
        assertTrue(memoryRepo.seededOnce)
    }

    @Test
    fun clean_usesShizukuForceStopAndRecordsShizukuMode_whenReadyAndEnabled() = runTest {
        val memoryRepo = FakeMemoryRepository(
            initialKeepPackages = setOf("com.keep.music"),
            snapshotSequence = listOf(2000L, 2000L, 2000L, 2700L, 2700L, 2700L),
        )
        val gateway = FakeMemoryCleanupGateway(
            apps = listOf(
                app("com.keep.music"),
                app("com.example.bg1"),
                app("com.example.bg2"),
            ),
        )
        val shizuku = FakeShizukuGateway(readyAndEnabled = true)
        val cleaner = createCleaner(
            memoryRepo = memoryRepo,
            gateway = gateway,
            shizukuGateway = shizuku,
        )

        val outcome = cleaner(CleanupAggressiveness.STRONG) as CleanupOutcome.Completed

        assertEquals(CleanupMode.SHIZUKU, outcome.result.mode)
        assertEquals(CleanupMode.SHIZUKU, memoryRepo.recordedRuns.single().mode)
        assertEquals(listOf("com.example.bg1", "com.example.bg2"), shizuku.forceStoppedPackages)
        assertTrue(gateway.killedPackages.isEmpty())
        assertEquals(700L, outcome.result.freedMb)
    }

    @Test
    fun clean_fallsBackToNormalKillAndRecordsNormalMode_whenShizukuFailsOrTimesOut() = runTest {
        val memoryRepo = FakeMemoryRepository()
        val gateway = FakeMemoryCleanupGateway(
            apps = listOf(app("com.example.bg1")),
        )
        val shizuku = FakeShizukuGateway(
            readyAndEnabled = true,
            forceStopResult = Result.failure(RuntimeException("Shizuku timeout")),
        )
        val cleaner = createCleaner(
            memoryRepo = memoryRepo,
            gateway = gateway,
            shizukuGateway = shizuku,
        )

        val outcome = cleaner(CleanupAggressiveness.STRONG) as CleanupOutcome.Completed

        assertEquals(CleanupMode.NORMAL, outcome.result.mode)
        assertEquals(listOf("com.example.bg1"), shizuku.forceStoppedPackages)
        assertEquals(listOf("com.example.bg1"), shizuku.trimmedPackages)
        assertEquals(listOf("com.example.bg1"), gateway.killedPackages)
    }

    @Test
    fun closeAppFromTopList_refusesKeepAndProtectedAppsEvenWithShizuku() = runTest {
        val memoryRepo = FakeMemoryRepository(initialKeepPackages = setOf("com.keep.chat"))
        val gateway = FakeMemoryCleanupGateway(
            apps = listOf(
                app("com.keep.chat"),
                app("com.android.launcher"),
                app("com.example.heavy"),
            ),
            builtInProtected = setOf("com.android.launcher"),
        )
        val shizuku = FakeShizukuGateway(readyAndEnabled = true)
        val cleaner = createCleaner(
            memoryRepo = memoryRepo,
            gateway = gateway,
            shizukuGateway = shizuku,
        )

        val keepResult = cleaner.closeAppFromTopList("com.keep.chat")
        val protectedResult = cleaner.closeAppFromTopList("com.android.launcher")
        val allowedResult = cleaner.closeAppFromTopList("com.example.heavy")

        assertFalse(keepResult.closed)
        assertFalse(protectedResult.closed)
        assertTrue(allowedResult.closed)
        assertTrue(allowedResult.usedShizuku)
        assertEquals(listOf("com.example.heavy"), shizuku.forceStoppedPackages)
    }

    @Test
    fun clean_reportsAndroid14PlatformRestrictionHonestlyWithoutKillingOrFakeCount() = runTest {
        val memoryRepo = FakeMemoryRepository(
            snapshotSequence = listOf(2200L, 2200L, 2200L, 2200L, 2200L, 2200L),
        )
        val gateway = FakeMemoryCleanupGateway(
            apps = listOf(
                app("com.example.social"),
                app("com.example.shop"),
            ),
            backgroundKillRestricted = true,
        )
        val cleaner = createCleaner(memoryRepo = memoryRepo, gateway = gateway)

        val outcome = cleaner(aggressiveness = CleanupAggressiveness.STRONG) as CleanupOutcome.Completed
        val result = outcome.result

        assertTrue(gateway.killedPackages.isEmpty())
        assertEquals(0, result.killedCount)
        assertTrue(result.androidBackgroundKillRestricted)
        assertEquals(CleanupMode.NORMAL, result.mode)
        assertTrue(result.hint?.contains("Android 14+", ignoreCase = true) == true)
        assertTrue(result.verdict.contains("Android", ignoreCase = true))
    }

    @Test
    fun clean_withShizukuPrefiltersNonRunningCandidatesUsingDumpsysEntries() = runTest {
        val memoryRepo = FakeMemoryRepository(
            snapshotSequence = listOf(2000L, 2000L, 2000L, 2400L, 2400L, 2400L),
        )
        val gateway = FakeMemoryCleanupGateway(
            apps = listOf(
                app("com.example.running"),
                app("com.example.notrunning"),
            ),
        )
        val shizuku = FakeShizukuGateway(
            readyAndEnabled = true,
            processEntries = listOf(
                ShizukuProcessMemoryInfo(processName = "com.example.running:service", memoryKb = 150_000L),
            ),
        )
        val cleaner = createCleaner(
            memoryRepo = memoryRepo,
            gateway = gateway,
            shizukuGateway = shizuku,
        )

        val outcome = cleaner(aggressiveness = CleanupAggressiveness.STRONG) as CleanupOutcome.Completed

        assertEquals(CleanupMode.SHIZUKU, outcome.result.mode)
        assertEquals(listOf("com.example.running"), shizuku.forceStoppedPackages)
        assertEquals(1, outcome.result.killedCount)
    }

    @Test
    fun clean_logsStartedCompletedAndFailedEventsToAnalyticsTracker() = runTest {
        val events = mutableListOf<String>()
        val recordingTracker = object : AnalyticsTracker by NoOpAnalyticsTracker {
            override fun logCleanupStarted(
                trigger: CleanupTrigger,
                aggressiveness: CleanupAggressiveness,
                mode: CleanupMode,
            ) {
                events += "started:${trigger.name}:${mode.name}"
            }

            override fun logCleanupCompleted(result: CleanupResult) {
                events += "completed:${result.killedCount}:${result.androidBackgroundKillRestricted}"
            }

            override fun logCleanupFailed(
                trigger: CleanupTrigger,
                aggressiveness: CleanupAggressiveness,
                mode: CleanupMode,
                reason: String,
            ) {
                events += "failed:$reason"
            }
        }

        val successCleaner = createCleaner(
            gateway = FakeMemoryCleanupGateway(apps = listOf(app("com.example.bg"))),
            analyticsTracker = recordingTracker,
        )
        successCleaner(CleanupAggressiveness.STRONG)
        assertEquals(listOf("started:MANUAL:NORMAL", "completed:1:false"), events)

        events.clear()
        val failingGateway = object : MemoryCleanupGateway {
            override suspend fun getLaunchableApps(): List<CleanableAppCandidate> =
                error("boom")
            override suspend fun getBuiltInProtectedPackages(): Set<String> = emptySet()
            override suspend fun getForegroundPackage(nowWallMs: Long): String? = null
            override suspend fun getUsageTimestamps(nowWallMs: Long): UsageTimestampsResult =
                UsageTimestampsResult(false, emptyMap())
            override suspend fun killBackgroundPackage(packageName: String): Boolean = false
        }
        val dispatcher = StandardTestDispatcher(testScheduler)
        val failingCleaner = MemoryCleaner(
            memoryRepository = FakeMemoryRepository(),
            cleanupGateway = failingGateway,
            shizukuGateway = NoOpShizukuMemoryGateway,
            timeProvider = object : TimeProvider {
                override fun nowWallMs(): Long = 10_000_000_000L
                override fun elapsedRealtimeMs(): Long = 0L
            },
            workerDispatcher = dispatcher,
            analyticsTracker = recordingTracker,
        )
        runCatching { failingCleaner(CleanupAggressiveness.BALANCED) }
        assertEquals(listOf("started:MANUAL:NORMAL", "failed:IllegalStateException"), events)
    }

    private fun TestScope.createCleaner(
        memoryRepo: FakeMemoryRepository = FakeMemoryRepository(),
        gateway: FakeMemoryCleanupGateway = FakeMemoryCleanupGateway(),
        shizukuGateway: ShizukuMemoryGateway = NoOpShizukuMemoryGateway,
        analyticsTracker: AnalyticsTracker = NoOpAnalyticsTracker,
    ): MemoryCleaner {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val timeProvider = object : TimeProvider {
            override fun nowWallMs(): Long = 10_000_000_000L + testScheduler.currentTime
            override fun elapsedRealtimeMs(): Long = testScheduler.currentTime
        }
        return MemoryCleaner(
            memoryRepository = memoryRepo,
            cleanupGateway = gateway,
            shizukuGateway = shizukuGateway,
            timeProvider = timeProvider,
            workerDispatcher = dispatcher,
            analyticsTracker = analyticsTracker,
        )
    }

    private fun app(
        pkg: String,
        isSystemApp: Boolean = false,
        isLaunchable: Boolean = true,
        isKeepDefault: Boolean = false,
    ): CleanableAppCandidate = CleanableAppCandidate(
        packageName = pkg,
        name = pkg,
        isSystemApp = isSystemApp,
        isLaunchable = isLaunchable,
        isKeepDefaultCategory = isKeepDefault,
    )

    private class FakeMemoryCleanupGateway(
        private val apps: List<CleanableAppCandidate> = emptyList(),
        private val builtInProtected: Set<String> = emptySet(),
        private val foregroundPackage: String? = null,
        private val usageAccessGranted: Boolean = true,
        private val lastUsedByPackageMs: Map<String, Long> = emptyMap(),
        private val backgroundKillRestricted: Boolean = false,
    ) : MemoryCleanupGateway {
        val killedPackages = mutableListOf<String>()

        override suspend fun getLaunchableApps(): List<CleanableAppCandidate> = apps
        override suspend fun getBuiltInProtectedPackages(): Set<String> = builtInProtected
        override suspend fun getForegroundPackage(nowWallMs: Long): String? = foregroundPackage
        override fun isBackgroundKillRestrictedByPlatform(): Boolean = backgroundKillRestricted
        override suspend fun getUsageTimestamps(nowWallMs: Long): UsageTimestampsResult =
            UsageTimestampsResult(
                usageAccessGranted = usageAccessGranted,
                lastUsedByPackageMs = lastUsedByPackageMs,
            )

        override suspend fun killBackgroundPackage(packageName: String): Boolean {
            killedPackages += packageName
            return true
        }
    }

    private class FakeMemoryRepository(
        initialKeepPackages: Set<String> = emptySet(),
        private val snapshotSequence: List<Long> = listOf(2000L, 2000L, 2000L, 2300L, 2300L, 2300L),
    ) : MemoryRepository {
        private val keepPackages = LinkedHashSet<String>(initialKeepPackages)
        private val keepFlow = MutableStateFlow(keepPackages.toSet())
        val recordedRuns = mutableListOf<CleanupRun>()
        private val runsFlow = MutableStateFlow<List<CleanupRun>>(emptyList())
        private var readIndex = 0
        var seededOnce = false
            private set

        private val _snapshots = MutableStateFlow(MemorySnapshot.fromMb(8192L, 2000L))
        override val snapshots: StateFlow<MemorySnapshot> = _snapshots.asStateFlow()
        override val isSamplingActive: StateFlow<Boolean> = MutableStateFlow(false).asStateFlow()

        override fun observeMemory(source: MemorySamplingSource): Flow<MemorySnapshot> = emptyFlow()
        override fun setSamplingActive(source: MemorySamplingSource, active: Boolean) = Unit

        override suspend fun readSnapshot(): MemorySnapshot {
            val avail = snapshotSequence.getOrElse(readIndex) {
                snapshotSequence.lastOrNull() ?: 2000L
            }
            readIndex++
            return MemorySnapshot.fromMb(totalMb = 8192L, availableMb = avail).also {
                _snapshots.value = it
            }
        }

        override suspend fun readOwnFootprintMb(): Long? = 48L
        override fun onTrimMemory(level: Int) = Unit
        override fun onUiForegrounded() = Unit

        override fun observeRecentCleanups(limit: Int): Flow<List<CleanupRun>> =
            runsFlow.map { it.take(limit) }

        override fun observeLatestCleanup(): Flow<CleanupRun?> =
            runsFlow.map { it.firstOrNull() }

        override suspend fun getLatestCleanup(): CleanupRun? = recordedRuns.lastOrNull()
        override suspend fun getRecentCleanups(limit: Int): List<CleanupRun> =
            recordedRuns.asReversed().take(limit)

        override suspend fun recordCleanupRun(run: CleanupRun): Long {
            val id = recordedRuns.size + 1L
            recordedRuns += run.copy(id = id)
            runsFlow.value = recordedRuns.asReversed()
            return id
        }

        override fun observeKeepApps(): Flow<List<KeepApp>> =
            keepFlow.map { set -> set.sorted().map { KeepApp(it) } }

        override fun observeKeepPackageNames(): Flow<Set<String>> = keepFlow
        override fun observeKeepCount(): Flow<Int> = keepFlow.map { it.size }
        override suspend fun getKeepPackageNames(): Set<String> = keepPackages.toSet()

        override suspend fun setAppKept(packageName: String, kept: Boolean) {
            if (kept) keepPackages += packageName else keepPackages -= packageName
            keepFlow.value = keepPackages.toSet()
        }

        override suspend fun seedKeepListIfNeeded(defaultPackages: Collection<String>) {
            if (seededOnce) return
            seededOnce = true
            keepPackages.addAll(defaultPackages)
            keepFlow.value = keepPackages.toSet()
        }

        override fun observeLatestSessionMemorySamples(): Flow<List<SessionMemorySample>> = emptyFlow()
        override fun observeAllSessionMemorySamples(): Flow<List<SessionMemorySample>> = emptyFlow()
        override fun observeSessionMemorySamples(sessionId: Long): Flow<List<SessionMemorySample>> =
            emptyFlow()

        override suspend fun saveSessionMemorySamples(
            sessionId: Long,
            samples: List<SessionMemorySample>,
        ) = Unit
    }

    private class FakeShizukuGateway(
        private val readyAndEnabled: Boolean = false,
        private val forceStopResult: Result<Boolean> = Result.success(true),
        private val processEntries: List<ShizukuProcessMemoryInfo> = emptyList(),
    ) : ShizukuMemoryGateway {
        val forceStoppedPackages = mutableListOf<String>()
        val trimmedPackages = mutableListOf<String>()

        override val availability: StateFlow<ShizukuAvailability> =
            MutableStateFlow(
                if (readyAndEnabled) ShizukuAvailability.READY else ShizukuAvailability.NOT_INSTALLED,
            ).asStateFlow()

        override fun refreshAvailability(): ShizukuAvailability = availability.value
        override fun requestPermission() = Unit
        override fun openShizukuAppOrStore(): Boolean = false
        override suspend fun isReadyAndEnabled(): Boolean = readyAndEnabled
        override suspend fun queryProcessMemory(): Result<List<ShizukuProcessMemoryInfo>> =
            Result.success(processEntries)

        override suspend fun forceStopPackage(packageName: String): Result<Boolean> {
            forceStoppedPackages += packageName
            return forceStopResult
        }

        override suspend fun trimMemory(packageName: String, level: String): Result<Boolean> {
            trimmedPackages += packageName
            return Result.success(false)
        }
    }
}
