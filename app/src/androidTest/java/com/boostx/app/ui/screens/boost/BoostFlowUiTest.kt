package com.boostx.app.ui.screens.boost

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.platform.app.InstrumentationRegistry
import com.boostx.app.domain.analytics.NoOpAnalyticsTracker
import com.boostx.app.domain.model.CleanableAppCandidate
import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.CleanupMode
import com.boostx.app.domain.model.CleanupOutcome
import com.boostx.app.domain.model.CleanupResult
import com.boostx.app.domain.model.CleanupRun
import com.boostx.app.domain.model.CleanupTrigger
import com.boostx.app.domain.model.InstalledAppInfo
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
import com.boostx.app.domain.repository.InstalledAppsRepository
import com.boostx.app.domain.repository.MemoryCleanupGateway
import com.boostx.app.domain.repository.MemoryRepository
import com.boostx.app.domain.repository.NoOpShizukuMemoryGateway
import com.boostx.app.domain.repository.ProfileRepository
import com.boostx.app.domain.repository.SystemSettingsController
import com.boostx.app.domain.repository.TimeProvider
import com.boostx.app.domain.usecase.MemoryCleaner
import com.boostx.app.domain.usecase.PrepareBoostSessionUseCase
import com.boostx.app.domain.usecase.RestoreSystemSettingsUseCase
import com.boostx.app.service.ActiveSessionHolder
import com.boostx.app.ui.theme.BoostXTheme
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class BoostFlowUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun boostFlow_waitsForCleanerCompletionThenShowsRealFreedGbAndEnablesLaunch() = runTest {
        val gate = CompletableDeferred<Unit>()
        val mockedOutcome = CleanupOutcome.Completed(
            CleanupResult(
                before = MemorySnapshot.fromMb(8192L, 2000L),
                after = MemorySnapshot.fromMb(8192L, 3433L),
                availableBeforeMb = 2000L,
                availableAfterMb = 3433L,
                freedMb = 1433L,
                killedCount = 12,
                durationMs = 2600L,
                mode = CleanupMode.NORMAL,
                requestedAggressiveness = CleanupAggressiveness.BALANCED,
                effectiveAggressiveness = CleanupAggressiveness.BALANCED,
                trigger = CleanupTrigger.PRE_LAUNCH,
                verdict = "Freed 1.4 GB across 12 background apps.",
            ),
        )
        val viewModel = createViewModel(
            cleaner = MockedMemoryCleaner(gate = gate, nextOutcome = mockedOutcome),
            profile = Profile.createDefault().copy(
                dnd = false,
                freeMemory = true,
                keepScreenOn = false,
                lockBrightness = false,
                floatingStats = false,
            ),
        )

        composeRule.setContent {
            BoostXTheme(reduceMotionOverride = true) {
                val state by viewModel.sheetState.collectAsState()
                Column {
                    BoostBottomSheetContent(
                        state = state,
                        onOpenPermissionSettings = {},
                        onLaunchClick = {},
                    )
                }
            }
        }

        composeRule.runOnUiThread {
            viewModel.startBoost(
                packageName = "com.example.apex",
                gameName = "Apex Legends",
            )
        }

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithText("Freeing background memory…")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithText("Freeing background memory…").assertIsDisplayed()
        composeRule.onNodeWithText("Preparing…").assertIsDisplayed().assertIsNotEnabled()

        gate.complete(Unit)

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithText("Freed 1.4 GB of memory")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithText("Freed 1.4 GB of memory").assertIsDisplayed()
        composeRule.onNodeWithText("Launch Apex Legends").assertIsDisplayed().assertIsEnabled()
    }

    @Test
    fun boostFlow_showsHonestAlreadyLeanResultForSmallFreedMemory() = runTest {
        val gate = CompletableDeferred<Unit>().apply { complete(Unit) }
        val mockedOutcome = CleanupOutcome.Completed(
            CleanupResult(
                before = MemorySnapshot.fromMb(8192L, 3000L),
                after = MemorySnapshot.fromMb(8192L, 3090L),
                availableBeforeMb = 3000L,
                availableAfterMb = 3090L,
                freedMb = 90L,
                killedCount = 2,
                durationMs = 2600L,
                mode = CleanupMode.NORMAL,
                requestedAggressiveness = CleanupAggressiveness.BALANCED,
                effectiveAggressiveness = CleanupAggressiveness.BALANCED,
                trigger = CleanupTrigger.PRE_LAUNCH,
                verdict = "Your phone was already running lean. Freed 90 MB.",
            ),
        )
        val viewModel = createViewModel(
            cleaner = MockedMemoryCleaner(gate = gate, nextOutcome = mockedOutcome),
            profile = Profile.createDefault().copy(
                dnd = false,
                freeMemory = true,
                keepScreenOn = false,
                lockBrightness = false,
                floatingStats = false,
            ),
        )

        composeRule.setContent {
            BoostXTheme(reduceMotionOverride = true) {
                val state by viewModel.sheetState.collectAsState()
                Column {
                    BoostBottomSheetContent(
                        state = state,
                        onOpenPermissionSettings = {},
                        onLaunchClick = {},
                    )
                }
            }
        }

        composeRule.runOnUiThread {
            viewModel.startBoost(
                packageName = "com.example.apex",
                gameName = "Apex Legends",
            )
        }

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithText("Already lean · freed 90 MB")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithText("Already lean · freed 90 MB").assertIsDisplayed()
        composeRule.onNodeWithText("Launch Apex Legends").assertIsDisplayed().assertIsEnabled()
    }

    private fun createViewModel(
        cleaner: MemoryCleaner,
        profile: Profile,
    ): BoostViewModel {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val settingsController = FakeSystemSettingsController()
        val prepareUseCase = PrepareBoostSessionUseCase(
            systemSettingsController = settingsController,
            memoryCleaner = cleaner,
            preferencesRepository = FakePreferencesRepo(),
        )
        return BoostViewModel(
            context = context,
            profileRepository = FakeProfileRepo(profile),
            installedAppsRepository = FakeInstalledAppsRepo(),
            prepareBoostSessionUseCase = prepareUseCase,
            restoreSystemSettingsUseCase = RestoreSystemSettingsUseCase(settingsController),
            activeSessionHolder = ActiveSessionHolder(),
            analyticsTracker = NoOpAnalyticsTracker,
        )
    }

    private class MockedMemoryCleaner(
        private val gate: CompletableDeferred<Unit>,
        private val nextOutcome: CleanupOutcome,
    ) : MemoryCleaner(
        memoryRepository = StubMemoryRepository,
        cleanupGateway = StubCleanupGateway,
        shizukuGateway = NoOpShizukuMemoryGateway,
        timeProvider = StubTimeProvider,
        workerDispatcher = Dispatchers.Default,
    ) {
        override suspend fun invoke(
            aggressiveness: CleanupAggressiveness,
            trigger: CleanupTrigger,
            targetGamePackageName: String?,
            sessionGuardKey: String?,
        ): CleanupOutcome {
            gate.await()
            return nextOutcome
        }
    }

    private class FakeProfileRepo(private val profile: Profile) : ProfileRepository {
        override fun observeProfiles(): Flow<List<Profile>> = MutableStateFlow(listOf(profile))
        override fun observeProfile(profileId: Long): Flow<Profile?> = MutableStateFlow(profile)
        override suspend fun ensureDefaultProfile(): Profile = profile
        override suspend fun getDefaultProfile(): Profile = profile
        override suspend fun getProfile(profileId: Long): Profile? = profile
        override suspend fun getProfileForGame(packageName: String): Profile = profile
        override suspend fun saveProfile(profile: Profile): Long = profile.id
        override suspend fun saveGameCustomProfile(packageName: String, gameName: String, profile: Profile): Long = 1L
        override suspend fun deleteCustomProfile(profileId: Long) = Unit
    }

    private class FakeInstalledAppsRepo : InstalledAppsRepository {
        override suspend fun getLaunchableApps(): List<InstalledAppInfo> = emptyList()
        override suspend fun scanInstalledGames(): List<InstalledAppInfo> = emptyList()
        override fun isPackageInstalled(packageName: String): Boolean = true
        override fun launchApp(packageName: String): Boolean = true
    }

    private class FakeSystemSettingsController : SystemSettingsController {
        override suspend fun applyDoNotDisturb(): ApplySettingOutcome = ApplySettingOutcome(applied = true)
        override suspend fun applyScreenSettings(
            lockBrightness: Boolean,
            brightnessPercent: Int,
            orientation: ScreenOrientation,
        ): ApplySettingOutcome = ApplySettingOutcome(applied = true)
        override suspend fun restoreSavedSettings(): Boolean = true
    }

    private class FakePreferencesRepo : AppPreferencesRepository {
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
        override fun observeShizukuModeEnabled(): Flow<Boolean> = MutableStateFlow(false)
        override suspend fun isShizukuModeEnabled(): Boolean = false
        override suspend fun setShizukuModeEnabled(enabled: Boolean) = Unit
    }

    private object StubTimeProvider : TimeProvider {
        override fun nowWallMs(): Long = 1_700_000_000_000L
        override fun elapsedRealtimeMs(): Long = 1000L
    }

    private object StubCleanupGateway : MemoryCleanupGateway {
        override suspend fun getLaunchableApps(): List<CleanableAppCandidate> = emptyList()
        override suspend fun getBuiltInProtectedPackages(): Set<String> = emptySet()
        override suspend fun getForegroundPackage(nowWallMs: Long): String? = null
        override suspend fun getUsageTimestamps(nowWallMs: Long): UsageTimestampsResult =
            UsageTimestampsResult(usageAccessGranted = false, lastUsedByPackageMs = emptyMap())
        override suspend fun killBackgroundPackage(packageName: String): Boolean = true
    }

    private object StubMemoryRepository : MemoryRepository {
        override val snapshots: StateFlow<MemorySnapshot> =
            MutableStateFlow(MemorySnapshot.Empty).asStateFlow()
        override val isSamplingActive: StateFlow<Boolean> =
            MutableStateFlow(false).asStateFlow()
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
        override fun observeKeepApps(): Flow<List<KeepApp>> = emptyFlow()
        override fun observeKeepPackageNames(): Flow<Set<String>> = emptyFlow()
        override fun observeKeepCount(): Flow<Int> = emptyFlow()
        override suspend fun getKeepPackageNames(): Set<String> = emptySet()
        override suspend fun setAppKept(packageName: String, kept: Boolean) = Unit
        override suspend fun seedKeepListIfNeeded(defaultPackages: Collection<String>) = Unit
        override fun observeLatestSessionMemorySamples(): Flow<List<SessionMemorySample>> = emptyFlow()
        override fun observeAllSessionMemorySamples(): Flow<List<SessionMemorySample>> = emptyFlow()
        override fun observeSessionMemorySamples(sessionId: Long): Flow<List<SessionMemorySample>> = emptyFlow()
        override suspend fun saveSessionMemorySamples(sessionId: Long, samples: List<SessionMemorySample>) = Unit
    }
}
