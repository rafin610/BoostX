package com.boostx.app.domain.model

data class MemorySnapshot(
    val totalBytes: Long,
    val availableBytes: Long,
    val usedBytes: Long,
    val usedPercent: Float,
    val lowMemory: Boolean,
    val thresholdBytes: Long = 0L,
    val cachedMb: Long? = null,
    val swapTotalMb: Long? = null,
    val swapFreeMb: Long? = null,
    val ownFootprintMb: Long? = null,
    val fromProcMemInfo: Boolean = false,
) {
    val totalMb: Long get() = totalBytes / BYTES_PER_MB
    val availableMb: Long get() = availableBytes / BYTES_PER_MB
    val usedMb: Long get() = usedBytes / BYTES_PER_MB
    val thresholdMb: Long get() = thresholdBytes / BYTES_PER_MB
    val swapUsedMb: Long?
        get() = if (swapTotalMb != null && swapFreeMb != null) {
            (swapTotalMb - swapFreeMb).coerceAtLeast(0L)
        } else {
            null
        }
    val hasSwap: Boolean get() = (swapTotalMb ?: 0L) > 0L
    val totalGb: Float get() = totalBytes.toFloat() / BYTES_PER_GB
    val usedGb: Float get() = usedBytes.toFloat() / BYTES_PER_GB
    val availableGb: Float get() = availableBytes.toFloat() / BYTES_PER_GB
    val pressure: MemoryPressure
        get() = MemoryPressure.from(
            totalBytes = totalBytes,
            availableBytes = availableBytes,
            lowMemory = lowMemory,
        )

    companion object {
        private const val BYTES_PER_MB = 1024L * 1024L
        private const val BYTES_PER_GB = 1024f * 1024f * 1024f

        val Empty = MemorySnapshot(
            totalBytes = 0L,
            availableBytes = 0L,
            usedBytes = 0L,
            usedPercent = 0f,
            lowMemory = false,
        )

        fun fromMb(
            totalMb: Long,
            availableMb: Long,
            lowMemory: Boolean = false,
            thresholdMb: Long = 0L,
            cachedMb: Long? = null,
            swapTotalMb: Long? = null,
            swapFreeMb: Long? = null,
            ownFootprintMb: Long? = null,
            fromProcMemInfo: Boolean = false,
        ): MemorySnapshot {
            val safeTotalMb = totalMb.coerceAtLeast(0L)
            val safeAvailMb = availableMb.coerceIn(0L, safeTotalMb)
            val safeUsedMb = (safeTotalMb - safeAvailMb).coerceAtLeast(0L)
            val usedPct = if (safeTotalMb > 0L) {
                (safeUsedMb.toFloat() / safeTotalMb.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            return MemorySnapshot(
                totalBytes = safeTotalMb * BYTES_PER_MB,
                availableBytes = safeAvailMb * BYTES_PER_MB,
                usedBytes = safeUsedMb * BYTES_PER_MB,
                usedPercent = usedPct,
                lowMemory = lowMemory,
                thresholdBytes = thresholdMb.coerceAtLeast(0L) * BYTES_PER_MB,
                cachedMb = cachedMb,
                swapTotalMb = swapTotalMb,
                swapFreeMb = swapFreeMb,
                ownFootprintMb = ownFootprintMb,
                fromProcMemInfo = fromProcMemInfo,
            )
        }
    }
}

data class MemoryCleanupResult(
    val before: MemorySnapshot,
    val after: MemorySnapshot,
    val freedBytes: Long,
    val freedMb: Long,
    val processesSignaled: Int,
) {
    val nothingFreed: Boolean get() = freedMb <= 0L
}

data class BatterySnapshot(
    val percent: Int,
    val temperatureC: Float,
    val isCharging: Boolean,
    val voltageMv: Int,
) {
    companion object {
        val Empty = BatterySnapshot(
            percent = 0,
            temperatureC = 0f,
            isCharging = false,
            voltageMv = 0,
        )
    }
}

enum class ThermalLevel(val label: String) {
    NOMINAL("Normal"),
    LIGHT("Warm"),
    MODERATE("Moderate"),
    SEVERE("Hot"),
    CRITICAL("Critical"),
}

data class ThermalSnapshot(
    val level: ThermalLevel,
    val batteryTempC: Float,
    val headroom: Float? = null,
    val usesPlatformThermalApi: Boolean = false,
) {
    companion object {
        val Empty = ThermalSnapshot(
            level = ThermalLevel.NOMINAL,
            batteryTempC = 0f,
            headroom = null,
            usesPlatformThermalApi = false,
        )
    }
}

enum class ConnectionType(val label: String) {
    WIFI("Wi-Fi"),
    MOBILE("Mobile"),
    ETHERNET("Ethernet"),
    VPN("VPN"),
    OFFLINE("Offline"),
}

data class PingResult(
    val host: String,
    val latencyMs: Int?,
    val errorMessage: String? = null,
) {
    val isReachable: Boolean get() = latencyMs != null
}

data class ConnectionTestResult(
    val host: String,
    val avgLatencyMs: Int?,
    val minLatencyMs: Int?,
    val maxLatencyMs: Int?,
    val jitterMs: Int?,
    val packetLossPercent: Int,
    val samplesSucceeded: Int,
    val totalSamples: Int,
    val errorMessage: String? = null,
)

data class LiveNetworkStats(
    val connectionType: ConnectionType,
    val host: String,
    val pingMs: Int?,
    val jitterMs: Int?,
    val errorMessage: String? = null,
) {
    companion object {
        val Empty = LiveNetworkStats(
            connectionType = ConnectionType.OFFLINE,
            host = Profile.DEFAULT_PING_HOST,
            pingMs = null,
            jitterMs = null,
            errorMessage = null,
        )
    }
}
