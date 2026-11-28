package com.boostx.app.ui.screens.stats

import androidx.compose.ui.graphics.ImageBitmap
import com.boostx.app.data.source.AppIconLoader
import com.boostx.app.domain.model.CleanupRun
import com.boostx.app.domain.model.Game
import com.boostx.app.domain.model.KeepApp
import com.boostx.app.domain.model.MemorySamplingSource
import com.boostx.app.domain.model.MemorySnapshot
import com.boostx.app.domain.model.Session
import com.boostx.app.domain.model.SessionMemorySample
import com.boostx.app.domain.repository.GameRepository
import com.boostx.app.domain.repository.MemoryRepository
import com.boostx.app.domain.repository.SessionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModelTest {

    @Test
    fun uiState_exposesRecentSessionsMemoryFreedAndGroupedMemoryTrends() {
        val scheduler = TestCoroutineScheduler()
        val dispatcher = StandardTestDispatcher(scheduler)
        Dispatchers.setMain(dispatcher)
        try {
            runTest(dispatcher) {
            val sessionRepo = FakeSessionRepository(
                listOf(
                    Session(
                        id = 1L,
                        packageName = "com.example.apex",
                        startedAt = 1_000_000L,
                        endedAt = 2_800_000L,
                        avgTempC = 39.5f,
                        batteryDropPercent = 6,
                        memoryFreedMb = -40L,
                    ),
                    Session(
                        id = 2L,
                        packageName = "com.example.genshin",
                        startedAt = 5_000_000L,
                        endedAt = 6_200_000L,
                        avgTempC = 41.2f,
                        batteryDropPercent = 4,
                        memoryFreedMb = 900L,
                    ),
                ),
            )
            val gameRepo = FakeGameRepository(
                listOf(
                    Game(packageName = "com.example.apex", name = "Apex Legends"),
                    Game(packageName = "com.example.genshin", name = "Genshin Impact"),
                ),
            )
            val memoryRepo = FakeStatsMemoryRepository(
                listOf(
                    SessionMemorySample(sessionId = 1L, tOffsetSec = 20, availableMb = 2100L),
                    SessionMemorySample(sessionId = 1L, tOffsetSec = 0, availableMb = 2250L),
                    SessionMemorySample(sessionId = 2L, tOffsetSec = 10, availableMb = 3100L),
                    SessionMemorySample(sessionId = 2L, tOffsetSec = 0, availableMb = 3200L),
                ),
            )

            val viewModel = StatsViewModel(
                sessionRepository = sessionRepo,
                gameRepository = gameRepo,
                memoryRepository = memoryRepo,
                appIconLoader = FakeIconLoader,
            )

            val collector = viewModel.uiState.launchIn(backgroundScope)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(2, state.sessionCount)
            assertEquals(430L, state.averageMemoryFreedMb)
            assertEquals(2, state.recentSessions.size)

            // Ordered most recent first
            val latest = state.recentSessions[0]
            assertEquals(2L, latest.id)
            assertEquals("Genshin Impact", latest.gameName)
            assertEquals(900L, latest.memoryFreedMb)
            assertEquals(listOf(0, 10), latest.memorySamples.map { it.tOffsetSec })
            assertEquals(listOf(3200L, 3100L), latest.memorySamples.map { it.availableMb })

            // Preserves negative delta and sorts trend samples by offset
            val older = state.recentSessions[1]
            assertEquals(1L, older.id)
            assertEquals("Apex Legends", older.gameName)
            assertEquals(-40L, older.memoryFreedMb)
            assertEquals(listOf(0, 20), older.memorySamples.map { it.tOffsetSec })

                collector.cancel()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    private object FakeIconLoader : AppIconLoader {
        override fun getCachedIcon(packageName: String): ImageBitmap? = null
        override suspend fun loadIcon(packageName: String): ImageBitmap? = null
    }

    private class FakeSessionRepository(
        sessions: List<Session>,
    ) : SessionRepository {
        private val flow = MutableStateFlow(sessions)

        override fun observeAllSessions(): Flow<List<Session>> = flow
        override fun observeSessionsSince(sinceEpochMs: Long): Flow<List<Session>> =
            flow.map { list -> list.filter { it.startedAt >= sinceEpochMs } }
        override fun observeSessionsForGame(packageName: String): Flow<List<Session>> =
            flow.map { list -> list.filter { it.packageName == packageName } }
        override suspend fun recordSession(session: Session): Long = session.id
        override suspend fun clearAllSessions() {
            flow.value = emptyList()
        }
    }

    private class FakeGameRepository(
        games: List<Game>,
    ) : GameRepository {
        private val flow = MutableStateFlow(games)

        override fun observeGames(): Flow<List<Game>> = flow
        override fun observeMostRecentGame(): Flow<Game?> = flow.map { it.firstOrNull() }
        override suspend fun getGame(packageName: String): Game? =
            flow.value.firstOrNull { it.packageName == packageName }
        override suspend fun getAllGames(): List<Game> = flow.value
        override suspend fun upsertGame(game: Game) = Unit
        override suspend fun upsertGames(games: List<Game>) = Unit
        override suspend fun assignProfile(packageName: String, profileId: Long) = Unit
        override suspend fun recordSessionPlayed(packageName: String, endedAt: Long, durationMs: Long) = Unit
        override suspend fun deleteGame(packageName: String) = Unit
    }

    private class FakeStatsMemoryRepository(
        samples: List<SessionMemorySample>,
    ) : MemoryRepository {
        private val samplesFlow = MutableStateFlow(samples)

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
        override fun observeAllSessionMemorySamples(): Flow<List<SessionMemorySample>> = samplesFlow
        override fun observeSessionMemorySamples(sessionId: Long): Flow<List<SessionMemorySample>> =
            samplesFlow.map { list -> list.filter { it.sessionId == sessionId } }
        override suspend fun saveSessionMemorySamples(sessionId: Long, samples: List<SessionMemorySample>) = Unit
    }
}
