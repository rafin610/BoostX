package com.boostx.app.util

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun formatMemoryGb_formatsTenthsAccurately() {
        val sixPointFourGb = (6.4 * 1024.0 * 1024.0 * 1024.0).toLong()
        assertEquals("6.4", FormatUtils.formatMemoryGb(sixPointFourGb))
    }

    @Test
    fun formatTotalMemoryGb_snapsNearIntegersAndKeepsFractions() {
        val twelveGb = 12L * 1024L * 1024L * 1024L
        val elevenPointEight = (11.8 * 1024.0 * 1024.0 * 1024.0).toLong()
        assertEquals("12 GB", FormatUtils.formatTotalMemoryGb(twelveGb))
        assertEquals("11.8 GB", FormatUtils.formatTotalMemoryGb(elevenPointEight))
    }

    @Test
    fun formatDurationShort_formatsHoursAndMinutesCleanly() {
        val twoHoursTen = (2 * 60 + 10) * 60_000L
        val fortyFiveMin = 45 * 60_000L
        val exactTwoHours = 2 * 60 * 60_000L
        assertEquals("2h 10m", FormatUtils.formatDurationShort(twoHoursTen))
        assertEquals("45m", FormatUtils.formatDurationShort(fortyFiveMin))
        assertEquals("2h", FormatUtils.formatDurationShort(exactTwoHours))
        assertEquals("0m", FormatUtils.formatDurationShort(-100L))
    }

    @Test
    fun formatRelativeLastPlayed_handlesNullAndRecentTimestamps() {
        val now = 1_750_000_000_000L
        assertEquals("Not played yet", FormatUtils.formatRelativeLastPlayed(null, now))
        assertEquals("Played Just now", FormatUtils.formatRelativeLastPlayed(now - 20_000L, now, prefixPlayed = true))
        assertEquals("2 hours ago", FormatUtils.formatRelativeLastPlayed(now - 2 * 3_600_000L, now))
        assertEquals("Yesterday", FormatUtils.formatRelativeLastPlayed(now - 26 * 3_600_000L, now, prefixPlayed = true))
    }

    @Test
    fun formatTemperatureC_formatsWholeAndTenthsDegrees() {
        assertEquals("--", FormatUtils.formatTemperatureC(0f))
        assertEquals("38°C", FormatUtils.formatTemperatureC(38.0f))
        assertEquals("41.5°C", FormatUtils.formatTemperatureC(41.52f))
    }

    @Test
    fun formatStorageSize_scalesBytesToGigabytes() {
        assertEquals("512 B", FormatUtils.formatStorageSize(512L))
        assertEquals("15 KB", FormatUtils.formatStorageSize(15L * 1024L))
        assertEquals("250 MB", FormatUtils.formatStorageSize(250L * 1024L * 1024L))
        assertEquals("2.50 GB", FormatUtils.formatStorageSize((2.5 * 1024 * 1024 * 1024).toLong()))
    }

    @Test
    fun formatProtectedAppsCount_handlesSingularAndPlural() {
        assertEquals("0 apps are protected", FormatUtils.formatProtectedAppsCount(0))
        assertEquals("1 app is protected", FormatUtils.formatProtectedAppsCount(1))
        assertEquals("6 apps are protected", FormatUtils.formatProtectedAppsCount(6))
    }

    @Test
    fun formatMemoryAmountAndDelta_handlesPositiveZeroNegativeAndGb() {
        assertEquals("120 MB", FormatUtils.formatMemoryAmountMb(120L))
        assertEquals("1.4 GB", FormatUtils.formatMemoryAmountMb(1434L))
        assertEquals("+120 MB", FormatUtils.formatFreedDelta(120L))
        assertEquals("+1.4 GB", FormatUtils.formatFreedDelta(1434L))
        assertEquals("0 MB", FormatUtils.formatFreedDelta(0L))
        assertEquals("-40 MB", FormatUtils.formatFreedDelta(-40L))
    }

    @Test
    fun formatRelativeCleanupTime_formatsMinutesHoursAndJustNow() {
        val now = 1_750_000_000_000L
        assertEquals("Just now", FormatUtils.formatRelativeCleanupTime(now - 20_000L, now))
        assertEquals("12m ago", FormatUtils.formatRelativeCleanupTime(now - 12 * 60_000L, now))
        assertEquals("3h ago", FormatUtils.formatRelativeCleanupTime(now - 3 * 3_600_000L, now))
    }
}
