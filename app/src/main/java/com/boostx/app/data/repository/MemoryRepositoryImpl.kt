package com.boostx.app.data.repository

import android.content.ComponentCallbacks2
import com.boostx.app.data.di.ApplicationScope
import com.boostx.app.data.di.IoDispatcher
import com.boostx.app.data.local.dao.CleanupRunDao
import com.boostx.app.data.local.dao.KeepAppDao
import com.boostx.app.data.local.dao.SessionMemorySampleDao
import com.boostx.app.data.local.datastore.KeepListSeedStore
import com.boostx.app.data.local.entity.CleanupRunEntity
import com.boostx.app.data.local.entity.KeepAppEntity
import com.boostx.app.data.local.entity.SessionMemorySampleEntity
import com.boostx.app.data.source.MemoryDataSource
import com.boostx.app.domain.model.CleanupRun
import com.boostx.app.domain.model.KeepApp
import com.boostx.app.domain.model.MemorySamplingSource
import com.boostx.app.domain.model.MemorySnapshot
import com.boostx.app.domain.model.SessionMemoryDownsampler
import com.boostx.app.domain.model.SessionMemorySample
import com.boostx.app.domain.repository.MemoryRepository
import java.util.EnumMap
import java.util.EnumSet
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Singleton
class MemoryRepositoryImpl @Inject constructor(
    private val memoryDataSource: MemoryDataSource,
    private val cleanupRunDao: CleanupRunDao,
    private val keepAppDao: KeepAppDao,
    private val sessionMemorySampleDao: SessionMemorySampleDao,
    private val keepListSeedStore: KeepListSeedStore,
    @ApplicationScope private val samplingScope: CoroutineScope,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : MemoryRepository {

    internal var samplingIntervalMs: Long = MemoryRepository.DEFAULT_SAMPLE_INTERVAL_MS

    private val lock = Any()
    private val seedMutex = Mutex()
    private val collectorCounts = EnumMap<MemorySamplingSource, Int>(MemorySamplingSource::class.java)
    private val explicitActive = EnumSet.noneOf(MemorySamplingSource::class.java)
    private var uiPollingSuppressed = false
    private var nonOverlayPollingSuppressed = false
    private var samplingJob: Job? = null

    private val _snapshots = MutableStateFlow(memoryDataSource.readFastSnapshot())
    override val snapshots: StateFlow<MemorySnapshot> = _snapshots.asStateFlow()

    private val _isSamplingActive = MutableStateFlow(false)
    override val isSamplingActive: StateFlow<Boolean> = _isSamplingActive.asStateFlow()

    override fun observeMemory(source: MemorySamplingSource): Flow<MemorySnapshot> = flow {
        incrementCollector(source)
        try {
            _snapshots.collect { emit(it) }
        } finally {
            decrementCollector(source)
        }
    }

    override fun setSamplingActive(source: MemorySamplingSource, active: Boolean) {
        synchronized(lock) {
            if (active) {
                explicitActive.add(source)
                clearSuppressionFor(source)
            } else {
                explicitActive.remove(source)
            }
            reconcileSamplingLocked()
        }
    }

    override suspend fun readSnapshot(): MemorySnapshot = withContext(ioDispatcher) {
        val snapshot = memoryDataSource.readDetailedSnapshot()
        _snapshots.value = snapshot
        snapshot
    }

    override suspend fun readOwnFootprintMb(): Long? = withContext(ioDispatcher) {
        memoryDataSource.readOwnFootprintMb()
    }

    @Suppress("DEPRECATION")
    override fun onTrimMemory(level: Int) {
        synchronized(lock) {
            val isUiHiddenOrBg = level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN
            val isRunningCritical = level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL
            val isModerateOrComplete = level >= ComponentCallbacks2.TRIM_MEMORY_MODERATE

            if (isUiHiddenOrBg || isRunningCritical) {
                uiPollingSuppressed = true
            }
            if (isModerateOrComplete) {
                nonOverlayPollingSuppressed = true
            }
            reconcileSamplingLocked()
        }
    }

    override fun onUiForegrounded() {
        synchronized(lock) {
            uiPollingSuppressed = false
            nonOverlayPollingSuppressed = false
            reconcileSamplingLocked()
        }
    }

    override fun observeRecentCleanups(limit: Int): Flow<List<CleanupRun>> =
        cleanupRunDao.observeRecent(limit).map { entities -> entities.map { it.toDomain() } }

    override fun observeLatestCleanup(): Flow<CleanupRun?> =
        cleanupRunDao.observeLatest().map { it?.toDomain() }

    override suspend fun getLatestCleanup(): CleanupRun? = withContext(ioDispatcher) {
        cleanupRunDao.getLatest()?.toDomain()
    }

    override suspend fun getRecentCleanups(limit: Int): List<CleanupRun> = withContext(ioDispatcher) {
        cleanupRunDao.getRecent(limit).map { it.toDomain() }
    }

    override suspend fun recordCleanupRun(run: CleanupRun): Long = withContext(ioDispatcher) {
        cleanupRunDao.insert(CleanupRunEntity.fromDomain(run))
    }

    override fun observeKeepApps(): Flow<List<KeepApp>> =
        keepAppDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeKeepPackageNames(): Flow<Set<String>> =
        keepAppDao.observePackageNames().map { it.toSet() }

    override fun observeKeepCount(): Flow<Int> =
        keepAppDao.observeCount()

    override suspend fun getKeepPackageNames(): Set<String> = withContext(ioDispatcher) {
        keepAppDao.getAllPackageNames().toSet()
    }

    override suspend fun setAppKept(packageName: String, kept: Boolean) = withContext(ioDispatcher) {
        if (kept) {
            keepAppDao.insert(KeepAppEntity(packageName = packageName))
        } else {
            keepAppDao.deleteByPackageName(packageName)
        }
    }

    override suspend fun seedKeepListIfNeeded(defaultPackages: Collection<String>) {
        seedMutex.withLock {
            withContext(ioDispatcher) {
                if (keepListSeedStore.isKeepListSeeded()) return@withContext
                val entities = defaultPackages
                    .asSequence()
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .map { KeepAppEntity(packageName = it) }
                    .toList()
                if (entities.isNotEmpty()) {
                    keepAppDao.insertAll(entities)
                }
                keepListSeedStore.setKeepListSeeded(true)
            }
        }
    }

    override fun observeLatestSessionMemorySamples(): Flow<List<SessionMemorySample>> =
        sessionMemorySampleDao.observeLatestSessionSamples().map { list ->
            list.map { it.toDomain() }
        }

    override fun observeAllSessionMemorySamples(): Flow<List<SessionMemorySample>> =
        sessionMemorySampleDao.observeAllSamples().map { list ->
            list.map { it.toDomain() }
        }

    override fun observeSessionMemorySamples(sessionId: Long): Flow<List<SessionMemorySample>> =
        sessionMemorySampleDao.observeForSession(sessionId).map { list ->
            list.map { it.toDomain() }
        }

    override suspend fun saveSessionMemorySamples(
        sessionId: Long,
        samples: List<SessionMemorySample>,
    ) = withContext(ioDispatcher) {
        val downsampled = SessionMemoryDownsampler.downsample(samples)
        sessionMemorySampleDao.deleteForSession(sessionId)
        if (downsampled.isNotEmpty()) {
            val entities = downsampled.map { sample ->
                SessionMemorySampleEntity(
                    sessionId = sessionId,
                    tOffsetSec = sample.tOffsetSec,
                    availableMb = sample.availableMb,
                )
            }
            sessionMemorySampleDao.insertAll(entities)
        }
    }

    private fun incrementCollector(source: MemorySamplingSource) {
        synchronized(lock) {
            val next = (collectorCounts[source] ?: 0) + 1
            collectorCounts[source] = next
            clearSuppressionFor(source)
            reconcileSamplingLocked()
        }
    }

    private fun decrementCollector(source: MemorySamplingSource) {
        synchronized(lock) {
            val current = collectorCounts[source] ?: 0
            if (current <= 1) {
                collectorCounts.remove(source)
            } else {
                collectorCounts[source] = current - 1
            }
            reconcileSamplingLocked()
        }
    }

    private fun clearSuppressionFor(source: MemorySamplingSource) {
        if (source.isUiOnly) {
            uiPollingSuppressed = false
        } else {
            nonOverlayPollingSuppressed = false
        }
    }

    private fun hasActiveEffectiveConsumerLocked(): Boolean {
        for (source in MemorySamplingSource.entries) {
            val held = (collectorCounts[source] ?: 0) > 0 || source in explicitActive
            if (!held) continue

            if (source.isUiOnly && uiPollingSuppressed) continue
            if (source == MemorySamplingSource.ACTIVE_SESSION && nonOverlayPollingSuppressed) continue
            return true
        }
        return false
    }

    private fun reconcileSamplingLocked() {
        val shouldSample = hasActiveEffectiveConsumerLocked()
        if (shouldSample && samplingJob == null) {
            _isSamplingActive.value = true
            samplingJob = samplingScope.launch(ioDispatcher) {
                while (isActive) {
                    val snapshot = runCatching {
                        memoryDataSource.readDetailedSnapshot()
                    }.getOrNull()
                    if (snapshot != null) {
                        _snapshots.value = snapshot
                    }
                    delay(samplingIntervalMs)
                }
            }
        } else if (!shouldSample && samplingJob != null) {
            samplingJob?.cancel()
            samplingJob = null
            _isSamplingActive.value = false
        }
    }
}
