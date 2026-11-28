package com.boostx.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionMemoryDownsamplerTest {

    @Test
    fun downsample_returnsAllPointsSortedWhenUnderOrAtLimit() {
        val samples = listOf(
            SessionMemorySample(sessionId = 1L, tOffsetSec = 20, availableMb = 3000L),
            SessionMemorySample(sessionId = 1L, tOffsetSec = 0, availableMb = 3200L),
            SessionMemorySample(sessionId = 1L, tOffsetSec = 10, availableMb = 3100L),
        )

        val result = SessionMemoryDownsampler.downsample(samples)

        assertEquals(listOf(0, 10, 20), result.map { it.tOffsetSec })
        assertEquals(listOf(3200L, 3100L, 3000L), result.map { it.availableMb })
    }

    @Test
    fun downsample_capsAt360PointsAndPreservesEndpointsAndOrder() {
        val raw = (0 until 720).map { idx ->
            SessionMemorySample(
                sessionId = 7L,
                tOffsetSec = idx * 10,
                availableMb = 4000L - idx,
            )
        }

        val result = SessionMemoryDownsampler.downsample(raw)

        assertEquals(360, result.size)
        assertEquals(raw.first(), result.first())
        assertEquals(raw.last(), result.last())
        for (i in 1 until result.size) {
            assertTrue(result[i].tOffsetSec > result[i - 1].tOffsetSec)
        }
        val rawSet = raw.toSet()
        assertTrue(result.all { it in rawSet })
    }

    @Test
    fun downsample_handlesEmptyAndSinglePoint() {
        assertTrue(SessionMemoryDownsampler.downsample(emptyList()).isEmpty())

        val single = listOf(SessionMemorySample(1L, 0, 2500L))
        assertEquals(single, SessionMemoryDownsampler.downsample(single))
    }
}
