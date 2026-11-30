package com.boostx.app.data.source

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.PowerManager
import androidx.core.content.ContextCompat
import com.boostx.app.domain.model.BatterySnapshot
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

@Singleton
class BatteryInfoSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager

    fun readSnapshot(): BatterySnapshot {
        val stickyIntent = runCatching {
            ContextCompat.registerReceiver(
                context,
                null,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                ContextCompat.RECEIVER_EXPORTED,
            )
        }.getOrNull()
        return parseIntent(stickyIntent)
    }

    fun observeBattery(): Flow<BatterySnapshot> = callbackFlow {
        var lastBatteryIntent: Intent? = runCatching {
            ContextCompat.registerReceiver(
                context,
                null,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                ContextCompat.RECEIVER_EXPORTED,
            )
        }.getOrNull()

        trySend(parseIntent(lastBatteryIntent))

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent?.action == Intent.ACTION_BATTERY_CHANGED) {
                    lastBatteryIntent = intent
                    trySend(parseIntent(intent))
                } else if (intent?.action == PowerManager.ACTION_POWER_SAVE_MODE_CHANGED) {
                    val refreshed = lastBatteryIntent ?: runCatching {
                        ContextCompat.registerReceiver(
                            context,
                            null,
                            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                            ContextCompat.RECEIVER_EXPORTED,
                        )
                    }.getOrNull()
                    trySend(parseIntent(refreshed))
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
        }
        val registered = runCatching {
            ContextCompat.registerReceiver(
                context,
                receiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED,
            )
        }.isSuccess

        awaitClose {
            if (registered) {
                runCatching { context.unregisterReceiver(receiver) }
            }
        }
    }.distinctUntilChanged()

    private fun parseIntent(intent: Intent?): BatterySnapshot {
        val powerSave = runCatching { powerManager?.isPowerSaveMode == true }.getOrDefault(false)
        if (intent == null) {
            return BatterySnapshot.Empty.copy(isPowerSaveMode = powerSave)
        }

        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val percent = if (level >= 0) {
            ((level * 100f) / scale).roundToInt().coerceIn(0, 100)
        } else {
            0
        }

        val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
        val temperatureC = (tempTenths / 10f).coerceAtLeast(0f)

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val statusLabel = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not charging"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            else -> "Discharging"
        }

        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val chargeSource = when {
            (plugged and BatteryManager.BATTERY_PLUGGED_AC) != 0 -> "AC charger"
            (plugged and BatteryManager.BATTERY_PLUGGED_USB) != 0 -> "USB"
            (plugged and BatteryManager.BATTERY_PLUGGED_WIRELESS) != 0 -> "Wireless"
            (plugged and BatteryManager.BATTERY_PLUGGED_DOCK) != 0 -> "Dock"
            isCharging -> "Plugged in"
            else -> "On battery"
        }

        val health = intent.getIntExtra(
            BatteryManager.EXTRA_HEALTH,
            BatteryManager.BATTERY_HEALTH_UNKNOWN,
        )
        val healthLabel = when (health) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over voltage"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Degraded"
            BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> "Issue detected"
            else -> "Unknown"
        }

        val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0).coerceAtLeast(0)

        return BatterySnapshot(
            percent = percent,
            temperatureC = temperatureC,
            isCharging = isCharging,
            voltageMv = voltageMv,
            healthLabel = healthLabel,
            chargeSource = chargeSource,
            statusLabel = statusLabel,
            isPowerSaveMode = powerSave,
        )
    }
}
