package com.boostx.app.domain.repository

import com.boostx.app.domain.model.CleanupRun
import com.boostx.app.domain.model.KeepApp
import com.boostx.app.domain.model.MemorySamplingSource
import com.boostx.app.domain.model.MemorySnapshot
import com.boostx.app.domain.model.SessionMemorySample
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface MemoryRepository {
    val snapshots: StateFlow<MemorySnapshot>
    val isSamplingActive: StateFlow<Boolean>

    fun observeMemory(source: MemorySamplingSource): Flow<MemorySnapshot>
    fun setSamplingActive(source: MemorySamplingSource, active: Boolean)
    suspend fun readSnapshot(): MemorySnapshot
    suspend fun readOwnFootprintMb(): Long?
    fun onTrimMemory(level: Int)
    fun onUiForegrounded()

    fun observeRecentCleanups(limit: Int = 30): Flow<List<CleanupRun>>
    fun observeLatestCleanup(): Flow<CleanupRun?>
    suspend fun getLatestCleanup(): CleanupRun?
    suspend fun getRecentCleanups(limit: Int = 2): List<CleanupRun>
    suspend fun recordCleanupRun(run: CleanupRun): Long

    fun observeKeepApps(): Flow<List<KeepApp>>
    fun observeKeepPackageNames(): Flow<Set<String>>
    fun observeKeepCount(): Flow<Int>
    suspend fun getKeepPackageNames(): Set<String>
    suspend fun setAppKept(packageName: String, kept: Boolean)
    suspend fun seedKeepListIfNeeded(defaultPackages: Collection<String>)

    fun observeLatestSessionMemorySamples(): Flow<List<SessionMemorySample>>
    fun observeAllSessionMemorySamples(): Flow<List<SessionMemorySample>>
    fun observeSessionMemorySamples(sessionId: Long): Flow<List<SessionMemorySample>>
    suspend fun saveSessionMemorySamples(sessionId: Long, samples: List<SessionMemorySample>)

    companion object {
        const val DEFAULT_SAMPLE_INTERVAL_MS = 2_000L
    }
}
