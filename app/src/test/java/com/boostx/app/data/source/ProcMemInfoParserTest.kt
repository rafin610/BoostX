package com.boostx.app.data.source

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProcMemInfoParserTest {

    @Test
    fun parse_realAndroidProcMemInfo_extractsExpectedFieldsInKb() {
        val sample = """
            MemTotal:        7682400 kB
            MemFree:          318400 kB
            MemAvailable:    3145728 kB
            Buffers:           48120 kB
            Cached:          1048576 kB
            SwapCached:         1024 kB
            Active:          3200000 kB
            Inactive:        1800000 kB
            SwapTotal:       4194304 kB
            SwapFree:        3670016 kB
            Dirty:               128 kB
        """.trimIndent()

        val parsed = ProcMemInfoParser.parse(sample)

        assertTrue(parsed.hasAnyField)
        assertEquals(7682400L, parsed.memTotalKb)
        assertEquals(3145728L, parsed.memAvailableKb)
        assertEquals(1048576L, parsed.cachedKb)
        assertEquals(4194304L, parsed.swapTotalKb)
        assertEquals(3670016L, parsed.swapFreeKb)
    }

    @Test
    fun parse_ignoresMalformedAndNegativeLinesGracefully() {
        val malformed = """
            not a valid line
            MemTotal: invalid kB
            MemAvailable: -500 kB
            Cached: 204800 KB
            SwapTotal: 1024 MB
            SwapFree:
            UnknownField: 9999 kB
        """.trimIndent()

        val parsed = ProcMemInfoParser.parse(malformed)

        assertTrue(parsed.hasAnyField)
        assertNull(parsed.memTotalKb)
        assertNull(parsed.memAvailableKb)
        assertEquals(204800L, parsed.cachedKb)
        assertEquals(1024L * 1024L, parsed.swapTotalKb)
        assertNull(parsed.swapFreeKb)
    }

    @Test
    fun parse_emptyInput_returnsAllNulls() {
        val parsed = ProcMemInfoParser.parse("")

        assertFalse(parsed.hasAnyField)
        assertNull(parsed.memTotalKb)
        assertNull(parsed.memAvailableKb)
        assertNull(parsed.cachedKb)
        assertNull(parsed.swapTotalKb)
        assertNull(parsed.swapFreeKb)
    }
}
