package com.boostx.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class MemoryPressureTest {

    @Test
    fun pressure_comfortableWhenAvailableStrictlyAbove25PercentAndNotLowMemory() {
        val snapshot = MemorySnapshot.fromMb(
            totalMb = 8000L,
            availableMb = 2001L,
            lowMemory = false,
        )

        assertEquals(MemoryPressure.COMFORTABLE, snapshot.pressure)
    }

    @Test
    fun pressure_tightAtExact25PercentAndAtExact10Percent() {
        val at25 = MemorySnapshot.fromMb(
            totalMb = 8000L,
            availableMb = 2000L,
            lowMemory = false,
        )
        val at10 = MemorySnapshot.fromMb(
            totalMb = 8000L,
            availableMb = 800L,
            lowMemory = false,
        )

        assertEquals(MemoryPressure.TIGHT, at25.pressure)
        assertEquals(MemoryPressure.TIGHT, at10.pressure)
    }

    @Test
    fun pressure_criticalWhenBelow10Percent() {
        val snapshot = MemorySnapshot.fromMb(
            totalMb = 8000L,
            availableMb = 799L,
            lowMemory = false,
        )

        assertEquals(MemoryPressure.CRITICAL, snapshot.pressure)
    }

    @Test
    fun pressure_criticalWheneverLowMemoryFlagIsTrue() {
        val snapshot = MemorySnapshot.fromMb(
            totalMb = 8000L,
            availableMb = 5000L,
            lowMemory = true,
        )

        assertEquals(MemoryPressure.CRITICAL, snapshot.pressure)
    }

    @Test
    fun pressure_emptySnapshotDefaultsToComfortable() {
        assertEquals(MemoryPressure.COMFORTABLE, MemorySnapshot.Empty.pressure)
    }
}
