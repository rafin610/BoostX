package com.boostx.app.domain.repository

import com.boostx.app.domain.model.BatterySnapshot
import com.boostx.app.domain.model.ConnectionTestResult
import com.boostx.app.domain.model.ConnectionType
import com.boostx.app.domain.model.LiveNetworkStats
import com.boostx.app.domain.model.MemoryCleanupResult
import com.boostx.app.domain.model.MemorySnapshot
import com.boostx.app.domain.model.PingResult
import com.boostx.app.domain.model.ThermalSnapshot
import kotlinx.coroutines.flow.Flow

interface DeviceTelemetryRepository {
    fun readMemory(): MemorySnapshot
    suspend fun freeBackgroundMemory(excludedPackages: Set<String> = emptySet()): MemoryCleanupResult
    fun observeMemory(intervalMs: Long = 2_000L): Flow<MemorySnapshot>

    fun readBattery(): BatterySnapshot
    fun observeBattery(): Flow<BatterySnapshot>

    fun readThermal(): ThermalSnapshot
    fun observeThermal(): Flow<ThermalSnapshot>

    fun currentConnectionType(): ConnectionType
    fun observeConnectionType(): Flow<ConnectionType>

    suspend fun measurePing(host: String, timeoutMs: Int = 2_000): PingResult
    suspend fun runConnectionTest(host: String, samples: Int = 5): ConnectionTestResult
    fun observeLiveNetwork(hostFlow: Flow<String>, intervalMs: Long = 3_000L): Flow<LiveNetworkStats>
}
