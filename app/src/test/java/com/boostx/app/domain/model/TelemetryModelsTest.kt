package com.boostx.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TelemetryModelsTest {

    @Test
    fun memorySnapshot_fromMb_maintainsConsistentTotalUsedAndAvailable() {
        val snapshot = MemorySnapshot.fromMb(
            totalMb = 8192L,
            availableMb = 3072L,
            swapTotalMb = 4096L,
            swapFreeMb = 3000L,
            fromProcMemInfo = true,
        )

        assertEquals(8192L, snapshot.totalMb)
        assertEquals(3072L, snapshot.availableMb)
        assertEquals(5120L, snapshot.usedMb)
        assertEquals(1096L, snapshot.swapUsedMb)
        assertTrue(snapshot.hasSwap)
        assertTrue(snapshot.fromProcMemInfo)
        assertEquals(MemoryPressure.COMFORTABLE, snapshot.pressure)
    }

    @Test
    fun memorySnapshot_fromMb_clampsOutOfRangeValuesAndHandlesZeroSwap() {
        val clamped = MemorySnapshot.fromMb(
            totalMb = 4096L,
            availableMb = 9000L,
            lowMemory = false,
            swapTotalMb = 0L,
            swapFreeMb = 0L,
        )

        assertEquals(4096L, clamped.availableMb)
        assertEquals(0L, clamped.usedMb)
        assertFalse(clamped.hasSwap)
        assertEquals(0L, clamped.swapUsedMb)

        val empty = MemorySnapshot.Empty
        assertNull(empty.swapUsedMb)
        assertFalse(empty.hasSwap)
    }

    @Test
    fun batterySnapshot_defaultsAndExtendedTelemetryFieldsWorkCleanly() {
        val def = BatterySnapshot.Empty
        assertEquals("Unknown", def.healthLabel)
        assertEquals("On battery", def.chargeSource)
        assertEquals("Discharging", def.statusLabel)
        assertFalse(def.isPowerSaveMode)

        val charging = BatterySnapshot(
            percent = 84,
            temperatureC = 36.4f,
            isCharging = true,
            voltageMv = 4320,
            healthLabel = "Good",
            chargeSource = "AC",
            statusLabel = "Charging",
            isPowerSaveMode = false,
        )
        assertEquals(84, charging.percent)
        assertEquals("AC", charging.chargeSource)
        assertEquals("Good", charging.healthLabel)
    }
}
