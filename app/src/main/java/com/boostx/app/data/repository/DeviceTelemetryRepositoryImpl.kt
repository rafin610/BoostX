package com.boostx.app.data.repository

import com.boostx.app.data.source.BatteryInfoSource
import com.boostx.app.data.source.MemoryInfoSource
import com.boostx.app.data.source.NetworkInfoSource
import com.boostx.app.data.source.ThermalInfoSource
import com.boostx.app.domain.model.BatterySnapshot
import com.boostx.app.domain.model.ConnectionTestResult
import com.boostx.app.domain.model.ConnectionType
import com.boostx.app.domain.model.LiveNetworkStats
import com.boostx.app.domain.model.MemoryCleanupResult
import com.boostx.app.domain.model.MemorySnapshot
import com.boostx.app.domain.model.PingResult
import com.boostx.app.domain.model.ThermalSnapshot
import com.boostx.app.domain.repository.DeviceTelemetryRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class DeviceTelemetryRepositoryImpl @Inject constructor(
    private val memoryInfoSource: MemoryInfoSource,
    private val batteryInfoSource: BatteryInfoSource,
    private val thermalInfoSource: ThermalInfoSource,
    private val networkInfoSource: NetworkInfoSource,
) : DeviceTelemetryRepository {
    override fun readMemory(): MemorySnapshot =
        memoryInfoSource.readSnapshot()

    override suspend fun freeBackgroundMemory(
        excludedPackages: Set<String>,
    ): MemoryCleanupResult =
        memoryInfoSource.freeBackgroundMemory(excludedPackages)

    override fun observeMemory(intervalMs: Long): Flow<MemorySnapshot> =
        memoryInfoSource.observeMemory(intervalMs)

    override fun readBattery(): BatterySnapshot =
        batteryInfoSource.readSnapshot()

    override fun observeBattery(): Flow<BatterySnapshot> =
        batteryInfoSource.observeBattery()

    override fun readThermal(): ThermalSnapshot =
        thermalInfoSource.readThermal()

    override fun observeThermal(): Flow<ThermalSnapshot> =
        thermalInfoSource.observeThermal()

    override fun currentConnectionType(): ConnectionType =
        networkInfoSource.currentConnectionType()

    override fun observeConnectionType(): Flow<ConnectionType> =
        networkInfoSource.observeConnectionType()

    override suspend fun measurePing(host: String, timeoutMs: Int): PingResult =
        networkInfoSource.measurePing(host = host, timeoutMs = timeoutMs)

    override suspend fun runConnectionTest(host: String, samples: Int): ConnectionTestResult =
        networkInfoSource.runConnectionTest(host = host, samples = samples)

    override fun observeLiveNetwork(
        hostFlow: Flow<String>,
        intervalMs: Long,
    ): Flow<LiveNetworkStats> =
        networkInfoSource.observeLiveNetwork(hostFlow = hostFlow, intervalMs = intervalMs)
}
