package com.boostx.app.data.repository

import android.content.ComponentCallbacks2
import com.boostx.app.data.local.dao.CleanupRunDao
import com.boostx.app.data.local.dao.KeepAppDao
import com.boostx.app.data.local.dao.SessionMemorySampleDao
import com.boostx.app.data.local.datastore.KeepListSeedStore
import com.boostx.app.data.local.entity.CleanupRunEntity
import com.boostx.app.data.local.entity.KeepAppEntity
import com.boostx.app.data.local.entity.SessionMemorySampleEntity
import com.boostx.app.data.source.MemoryDataSource
import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.CleanupMode
import com.boostx.app.domain.model.CleanupRun
import com.boostx.app.domain.model.CleanupTrigger
import com.boostx.app.domain.model.MemoryPressure
import com.boostx.app.domain.model.MemorySamplingSource
import com.boostx.app.domain.model.MemorySnapshot
import com.boostx.app.domain.model.SessionMemorySample
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MemoryRepositoryImplTest {

    @Test
    fun sampling_doesNotPollWhenNothingIsVisibleOrActive() = runTest {
        val dataSource = FakeMemoryDataSource()
        val repo = createRepository(dataSource = dataSource)

        advanceTimeBy(30_000L)
        runCurrent()

        assertFalse(repo.isSamplingActive.value)
        assertEquals(0, dataSource.detailedReads)
    }

    @Test
    fun sampling_pollsEvery2SecondsWhileObserverActiveAndStopsOnCancel() = runTest {
        val dataSource = FakeMemoryDataSource()
        val repo = createRepository(dataSource = dataSource)

        val collectorJob = launch {
            repo.observeMemory(MemorySamplingSource.MEMORY_SCREEN).collect {}
        }
        runCurrent()

        assertTrue(repo.isSamplingActive.value)
        assertEquals(1, dataSource.detailedReads)

        advanceTimeBy(2_000L)
        runCurrent()
        assertEquals(2, dataSource.detailedReads)

        advanceTimeBy(2_000L)
        runCurrent()
        assertEquals(3, dataSource.detailedReads)

        collectorJob.cancel()
        runCurrent()

        assertFalse(repo.isSamplingActive.value)
        advanceTimeBy(20_000L)
        runCurrent()
        assertEquals(3, dataSource.detailedReads)
    }

    @Test
    fun sampling_sharesSinglePollerAcrossMultipleActiveSources() = runTest {
        val dataSource = FakeMemoryDataSource()
        val repo = createRepository(dataSource = dataSource)

        val screenJob = launch {
            repo.observeMemory(MemorySamplingSource.MEMORY_SCREEN).collect {}
        }
        repo.setSamplingActive(MemorySamplingSource.OVERLAY, true)
        runCurrent()
        assertEquals(1, dataSource.detailedReads)

        advanceTimeBy(4_000L)
        runCurrent()
        assertEquals(3, dataSource.detailedReads)

        screenJob.cancel()
        runCurrent()
        assertTrue(repo.isSamplingActive.value)

        advanceTimeBy(2_000L)
        runCurrent()
        assertEquals(4, dataSource.detailedReads)

        repo.setSamplingActive(MemorySamplingSource.OVERLAY, false)
        runCurrent()
        assertFalse(repo.isSamplingActive.value)
    }

    @Test
    fun onTrimMemory_stopsUiOnlyPollingOnUiHiddenWhilePreservingOverlay() = runTest {
        val dataSource = FakeMemoryDataSource()
        val repo = createRepository(dataSource = dataSource)

        val libraryJob = launch {
            repo.observeMemory(MemorySamplingSource.LIBRARY_CARD).collect {}
        }
        runCurrent()
        assertEquals(1, dataSource.detailedReads)

        repo.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN)
        runCurrent()
        assertFalse(repo.isSamplingActive.value)

        advanceTimeBy(10_000L)
        runCurrent()
        assertEquals(1, dataSource.detailedReads)

        // Overlay still runs even when UI is hidden.
        repo.setSamplingActive(MemorySamplingSource.OVERLAY, true)
        runCurrent()
        assertTrue(repo.isSamplingActive.value)
        assertEquals(2, dataSource.detailedReads)

        repo.setSamplingActive(MemorySamplingSource.OVERLAY, false)
        libraryJob.cancel()
        runCurrent()
        assertFalse(repo.isSamplingActive.value)
    }

    @Test
    fun onTrimMemory_criticalPressureStopsUiPollingUntilForegrounded() = runTest {
        val dataSource = FakeMemoryDataSource()
        val repo = createRepository(dataSource = dataSource)

        val screenJob = launch {
            repo.observeMemory(MemorySamplingSource.MEMORY_SCREEN).collect {}
        }
        runCurrent()
        assertEquals(1, dataSource.detailedReads)

        @Suppress("DEPRECATION")
        repo.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL)
        runCurrent()
        assertFalse(repo.isSamplingActive.value)

        advanceTimeBy(6_000L)
        runCurrent()
        assertEquals(1, dataSource.detailedReads)

        repo.onUiForegrounded()
        runCurrent()
        assertTrue(repo.isSamplingActive.value)
        assertEquals(2, dataSource.detailedReads)

        screenJob.cancel()
        runCurrent()
    }

    @Test
    fun readSnapshot_exposesFallbackValuesWhenProcMemInfoUnavailable() = runTest {
        val fallbackSnapshot = MemorySnapshot.fromMb(
            totalMb = 8000L,
            availableMb = 1600L,
            lowMemory = false,
            thresholdMb = 216L,
            cachedMb = null,
            swapTotalMb = null,
            swapFreeMb = null,
            ownFootprintMb = 48L,
            fromProcMemInfo = false,
        )
        val dataSource = FakeMemoryDataSource(nextDetailed = fallbackSnapshot)
        val repo = createRepository(dataSource = dataSource)

        val measured = repo.readSnapshot()

        assertEquals(8000L, measured.totalMb)
        assertEquals(1600L, measured.availableMb)
        assertEquals(216L, measured.thresholdMb)
        assertEquals(null, measured.cachedMb)
        assertEquals(null, measured.swapTotalMb)
        assertEquals(48L, measured.ownFootprintMb)
        assertEquals(MemoryPressure.TIGHT, measured.pressure)
    }

    @Test
    fun saveSessionMemorySamples_downsamplesOver360PointsAndReplacesPriorSessionRows() = runTest {
        val sampleDao = FakeSessionMemorySampleDao()
        val repo = createRepository(sampleDao = sampleDao)

        val rawSamples = (0 until 500).map { idx ->
            SessionMemorySample(sessionId = 42L, tOffsetSec = idx * 10, availableMb = 2000L + idx)
        }
        repo.saveSessionMemorySamples(sessionId = 42L, samples = rawSamples)

        val stored = sampleDao.getForSession(42L)
        assertEquals(360, stored.size)
        assertEquals(0, stored.first().tOffsetSec)
        assertEquals(4990, stored.last().tOffsetSec)
    }

    @Test
    fun seedKeepListIfNeeded_seedsOnlyOnceEvenIfUserClearsAppsLater() = runTest {
        val keepDao = FakeKeepAppDao()
        val seedStore = FakeKeepListSeedStore()
        val repo = createRepository(keepDao = keepDao, seedStore = seedStore)

        repo.seedKeepListIfNeeded(listOf("com.music.app", "com.maps.app", "com.music.app"))
        assertEquals(setOf("com.music.app", "com.maps.app"), repo.getKeepPackageNames())
        assertTrue(seedStore.seeded)

        repo.setAppKept("com.music.app", false)
        repo.setAppKept("com.maps.app", false)
        assertTrue(repo.getKeepPackageNames().isEmpty())

        repo.seedKeepListIfNeeded(listOf("com.music.app", "com.maps.app"))
        assertTrue(repo.getKeepPackageNames().isEmpty())
    }

    @Test
    fun recordCleanupRun_persistsAndReadsNegativeOrZeroFreedMb() = runTest {
        val cleanupDao = FakeCleanupRunDao()
        val repo = createRepository(cleanupDao = cleanupDao)

        val run = CleanupRun(
            startedAt = 1_750_000_000_000L,
            availableBeforeMb = 2500L,
            availableAfterMb = 2460L,
            freedMb = -40L,
            killedCount = 3,
            durationMs = 2150L,
            mode = CleanupMode.NORMAL,
            aggressiveness = CleanupAggressiveness.BALANCED,
            trigger = CleanupTrigger.MANUAL,
        )
        repo.recordCleanupRun(run)

        val latest = repo.getLatestCleanup()
        assertEquals(-40L, latest?.freedMb)
        assertEquals(3, latest?.killedCount)
    }

    private fun TestScope.createRepository(
        dataSource: FakeMemoryDataSource = FakeMemoryDataSource(),
        cleanupDao: FakeCleanupRunDao = FakeCleanupRunDao(),
        keepDao: FakeKeepAppDao = FakeKeepAppDao(),
        sampleDao: FakeSessionMemorySampleDao = FakeSessionMemorySampleDao(),
        seedStore: FakeKeepListSeedStore = FakeKeepListSeedStore(),
    ): MemoryRepositoryImpl {
        val dispatcher = StandardTestDispatcher(testScheduler)
        return MemoryRepositoryImpl(
            memoryDataSource = dataSource,
            cleanupRunDao = cleanupDao,
            keepAppDao = keepDao,
            sessionMemorySampleDao = sampleDao,
            keepListSeedStore = seedStore,
            samplingScope = backgroundScope,
            ioDispatcher = dispatcher,
        )
    }

    private class FakeMemoryDataSource(
        private val nextDetailed: MemorySnapshot = MemorySnapshot.fromMb(
            totalMb = 8192L,
            availableMb = 3072L,
            lowMemory = false,
            thresholdMb = 216L,
            cachedMb = 1024L,
            swapTotalMb = 4096L,
            swapFreeMb = 3500L,
            ownFootprintMb = 48L,
            fromProcMemInfo = true,
        ),
    ) : MemoryDataSource {
        var detailedReads = 0
            private set

        override fun readFastSnapshot(): MemorySnapshot = MemorySnapshot.Empty

        override suspend fun readDetailedSnapshot(): MemorySnapshot {
            detailedReads++
            return nextDetailed
        }

        override suspend fun readOwnFootprintMb(): Long? = nextDetailed.ownFootprintMb
    }

    private class FakeCleanupRunDao : CleanupRunDao {
        private val items = mutableListOf<CleanupRunEntity>()
        private val flow = MutableStateFlow<List<CleanupRunEntity>>(emptyList())
        private var nextId = 1L

        override fun observeRecent(limit: Int): Flow<List<CleanupRunEntity>> =
            flow.map { it.sortedByDescending { r -> r.startedAt }.take(limit) }

        override fun observeLatest(): Flow<CleanupRunEntity?> =
            flow.map { it.maxByOrNull { r -> r.startedAt } }

        override suspend fun getLatest(): CleanupRunEntity? =
            items.maxByOrNull { it.startedAt }

        override suspend fun getRecent(limit: Int): List<CleanupRunEntity> =
            items.sortedByDescending { it.startedAt }.take(limit)

        override suspend fun insert(run: CleanupRunEntity): Long {
            val id = if (run.id == 0L) nextId++ else run.id
            items.add(run.copy(id = id))
            flow.value = items.toList()
            return id
        }

        override suspend fun clearAll() {
            items.clear()
            flow.value = emptyList()
        }
    }

    private class FakeKeepAppDao : KeepAppDao {
        private val packages = LinkedHashSet<String>()
        private val flow = MutableStateFlow<List<KeepAppEntity>>(emptyList())

        override fun observeAll(): Flow<List<KeepAppEntity>> = flow
        override fun observePackageNames(): Flow<List<String>> = flow.map { list -> list.map { it.packageName } }
        override fun observeCount(): Flow<Int> = flow.map { it.size }
        override suspend fun getAllPackageNames(): List<String> = packages.sorted()

        override suspend fun insert(app: KeepAppEntity) {
            packages.add(app.packageName)
            emitSorted()
        }

        override suspend fun insertAll(apps: List<KeepAppEntity>) {
            apps.forEach { packages.add(it.packageName) }
            emitSorted()
        }

        override suspend fun deleteByPackageName(packageName: String) {
            packages.remove(packageName)
            emitSorted()
        }

        override suspend fun clearAll() {
            packages.clear()
            emitSorted()
        }

        private fun emitSorted() {
            flow.value = packages.sorted().map { KeepAppEntity(it) }
        }
    }

    private class FakeSessionMemorySampleDao : SessionMemorySampleDao {
        private val rows = mutableListOf<SessionMemorySampleEntity>()
        private val flow = MutableStateFlow<List<SessionMemorySampleEntity>>(emptyList())
        private var nextId = 1L

        override fun observeForSession(sessionId: Long): Flow<List<SessionMemorySampleEntity>> =
            flow.map { list -> list.filter { it.sessionId == sessionId }.sortedBy { it.tOffsetSec } }

        override suspend fun getForSession(sessionId: Long): List<SessionMemorySampleEntity> =
            rows.filter { it.sessionId == sessionId }.sortedBy { it.tOffsetSec }

        override fun observeLatestSessionSamples(): Flow<List<SessionMemorySampleEntity>> = flow

        override fun observeAllSamples(): Flow<List<SessionMemorySampleEntity>> = flow

        override suspend fun insertAll(samples: List<SessionMemorySampleEntity>) {
            samples.forEach { sample ->
                rows.add(sample.copy(id = nextId++))
            }
            flow.value = rows.toList()
        }

        override suspend fun deleteForSession(sessionId: Long) {
            rows.removeAll { it.sessionId == sessionId }
            flow.value = rows.toList()
        }

        override suspend fun clearAll() {
            rows.clear()
            flow.value = emptyList()
        }
    }

    private class FakeKeepListSeedStore : KeepListSeedStore {
        var seeded = false
        override suspend fun isKeepListSeeded(): Boolean = seeded
        override suspend fun setKeepListSeeded(seeded: Boolean) {
            this.seeded = seeded
        }
    }
}
