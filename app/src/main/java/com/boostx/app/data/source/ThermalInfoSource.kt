package com.boostx.app.data.source

import android.content.Context
import android.os.Build
import android.os.PowerManager
import androidx.annotation.RequiresApi
import com.boostx.app.domain.model.ThermalLevel
import com.boostx.app.domain.model.ThermalSnapshot
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.Executor
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Singleton
class ThermalInfoSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val batteryInfoSource: BatteryInfoSource,
) {
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager

    fun readThermal(): ThermalSnapshot {
        val battery = batteryInfoSource.readSnapshot()
        return buildSnapshot(
            batteryTempC = battery.temperatureC,
            platformStatus = readPlatformThermalStatus(),
        )
    }

    fun observeThermal(): Flow<ThermalSnapshot> {
        val batteryFlow = batteryInfoSource.observeBattery()
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && powerManager != null) {
            combine(
                observePlatformThermalStatusApi29(powerManager),
                batteryFlow,
            ) { status, battery ->
                buildSnapshot(
                    batteryTempC = battery.temperatureC,
                    platformStatus = status,
                )
            }.distinctUntilChanged()
        } else {
            batteryFlow.map { battery ->
                buildSnapshot(
                    batteryTempC = battery.temperatureC,
                    platformStatus = null,
                )
            }.distinctUntilChanged()
        }
    }

    private fun readPlatformThermalStatus(): Int? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val pm = powerManager ?: return null
        return runCatching { pm.currentThermalStatus }.getOrNull()
    }

    private fun readThermalHeadroom(): Float? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        val pm = powerManager ?: return null
        val headroom = runCatching { pm.getThermalHeadroom(10) }.getOrNull() ?: return null
        return if (headroom.isFinite() && headroom >= 0f) headroom else null
    }

    private fun buildSnapshot(
        batteryTempC: Float,
        platformStatus: Int?,
    ): ThermalSnapshot {
        val usesPlatform = platformStatus != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
        val level = if (usesPlatform) {
            mapPlatformThermalStatus(platformStatus)
        } else {
            deriveThermalLevelFromBatteryTemp(batteryTempC)
        }
        return ThermalSnapshot(
            level = level,
            batteryTempC = batteryTempC,
            headroom = readThermalHeadroom(),
            usesPlatformThermalApi = usesPlatform,
        )
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun observePlatformThermalStatusApi29(pm: PowerManager): Flow<Int> = callbackFlow {
        trySend(runCatching { pm.currentThermalStatus }.getOrDefault(PowerManager.THERMAL_STATUS_NONE))

        val listener = PowerManager.OnThermalStatusChangedListener { status ->
            trySend(status)
        }
        val directExecutor = Executor { runnable -> runnable.run() }
        val registered = runCatching {
            pm.addThermalStatusListener(directExecutor, listener)
        }.isSuccess

        awaitClose {
            if (registered) {
                runCatching { pm.removeThermalStatusListener(listener) }
            }
        }
    }.distinctUntilChanged()

    private fun mapPlatformThermalStatus(status: Int): ThermalLevel = when (status) {
        PowerManager.THERMAL_STATUS_NONE -> ThermalLevel.NOMINAL
        PowerManager.THERMAL_STATUS_LIGHT -> ThermalLevel.LIGHT
        PowerManager.THERMAL_STATUS_MODERATE -> ThermalLevel.MODERATE
        PowerManager.THERMAL_STATUS_SEVERE -> ThermalLevel.SEVERE
        PowerManager.THERMAL_STATUS_CRITICAL,
        PowerManager.THERMAL_STATUS_EMERGENCY,
        PowerManager.THERMAL_STATUS_SHUTDOWN,
        -> ThermalLevel.CRITICAL
        else -> ThermalLevel.NOMINAL
    }

    private fun deriveThermalLevelFromBatteryTemp(tempC: Float): ThermalLevel = when {
        tempC >= 45f -> ThermalLevel.CRITICAL
        tempC >= 42f -> ThermalLevel.SEVERE
        tempC >= 40f -> ThermalLevel.MODERATE
        tempC >= 37f -> ThermalLevel.LIGHT
        else -> ThermalLevel.NOMINAL
    }
}
