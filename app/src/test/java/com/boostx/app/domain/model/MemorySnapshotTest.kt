package com.boostx.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MemorySnapshotTest {

    @Test
    fun fromMb_computesAllDerivedFieldsAccurately() {
        val snapshot = MemorySnapshot.fromMb(
            totalMb = 8192L,
            availableMb = 2048L,
            lowMemory = false,
            thresholdMb = 256L,
            cachedMb = 1024L,
            swapTotalMb = 4096L,
            swapFreeMb = 3072L,
            ownFootprintMb = 48L,
            fromProcMemInfo = true,
        )

        assertEquals(8192L, snapshot.totalMb)
        assertEquals(2048L, snapshot.availableMb)
        assertEquals(6144L, snapshot.usedMb)
        assertEquals(256L, snapshot.thresholdMb)
        assertEquals(1024L, snapshot.cachedMb)
        assertEquals(4096L, snapshot.swapTotalMb)
        assertEquals(3072L, snapshot.swapFreeMb)
        assertEquals(1024L, snapshot.swapUsedMb)
        assertEquals(48L, snapshot.ownFootprintMb)
        assertTrue(snapshot.hasSwap)
        assertTrue(snapshot.fromProcMemInfo)
        assertEquals(0.75f, snapshot.usedPercent, 0.0001f)
        assertEquals(MemoryPressure.TIGHT, snapshot.pressure)
    }

    @Test
    fun swapUsedMb_returnsNullWhenSwapUnavailable() {
        val snapshot = MemorySnapshot.fromMb(
            totalMb = 4096L,
            availableMb = 2048L,
            swapTotalMb = null,
            swapFreeMb = null,
        )

        assertNull(snapshot.swapUsedMb)
        assertFalse(snapshot.hasSwap)
    }
}
