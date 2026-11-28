package com.boostx.app.data.source

import com.boostx.app.domain.model.CleanableAppCandidate
import com.boostx.app.domain.model.ShizukuProcessMemoryInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DumpsysMemInfoParserTest {

    @Test
    fun parse_readsRealSummaryPssSectionAndIgnoresMalformedAndOtherSections() {
        val sample = """
            Applications Memory Usage (in Kilobytes):
            Uptime: 1489234 Realtime: 2910421

            Total PSS by process:
                412,672K: com.zhiliaoapp.musically (pid 18420 / activities)
                204,800K: com.whatsapp (pid 22101)
                 51,200K: com.whatsapp:push (pid 22300)
                128.5M: com.spotify.music (pid 4221)
                ???: com.broken.app (pid 1001)
                -35,000K: com.negative.app (pid 1002)
                19,000K:
                not_a_number: com.invalid.app
                999999999999999999999999K: com.overflow.app
                just_some_garbage_without_colon
                 48,128K: /vendor/bin/hw/audio.service (pid 912)
                 92,160K: com.android.systemui (pid 1742)

            Total PSS by OOM adjustment:
                600,000K: Native
                412,672K: com.zhiliaoapp.musically (pid 18420 / activities)

            Total PSS by category:
                512,000K: Native
        """.trimIndent()

        val parsed = DumpsysMemInfoParser.parse(sample)

        assertEquals(6, parsed.size)
        assertEquals(
            ShizukuProcessMemoryInfo("com.zhiliaoapp.musically", 412_672L, 18420),
            parsed[0],
        )
        assertEquals(
            ShizukuProcessMemoryInfo("com.whatsapp", 204_800L, 22101),
            parsed[1],
        )
        assertEquals(
            ShizukuProcessMemoryInfo("com.whatsapp:push", 51_200L, 22300),
            parsed[2],
        )
        assertEquals(
            ShizukuProcessMemoryInfo("com.spotify.music", 131_584L, 4221),
            parsed[3],
        )
        assertEquals("/vendor/bin/hw/audio.service", parsed[4].processName)
        assertEquals(92_160L, parsed[5].memoryKb)
    }

    @Test
    fun parse_fallsBackToTotalRssByProcessWhenPssSectionAbsent() {
        val sample = """
            Total RSS by process:
                307,200K: com.instagram.android (pid 12004 / activities)
                 10,240K: com.example.notes
        """.trimIndent()

        val parsed = DumpsysMemInfoParser.parse(sample)

        assertEquals(2, parsed.size)
        assertEquals("com.instagram.android", parsed[0].processName)
        assertEquals(307_200L, parsed[0].memoryKb)
        assertEquals(12004, parsed[0].pid)
        assertNull(parsed[1].pid)
    }

    @Test
    fun aggregateTopMemoryUsers_combinesMultiProcessPackagesExcludesProtectedAndSortsDesc() {
        val entries = listOf(
            ShizukuProcessMemoryInfo("com.whatsapp", 204_800L),
            ShizukuProcessMemoryInfo("com.whatsapp:push", 51_200L),
            ShizukuProcessMemoryInfo("com.zhiliaoapp.musically", 412_672L),
            ShizukuProcessMemoryInfo("com.spotify.music", 300_000L),
            ShizukuProcessMemoryInfo("com.android.systemui", 500_000L),
            ShizukuProcessMemoryInfo("/vendor/bin/audio", 20_000L),
        )
        val candidates = mapOf(
            "com.whatsapp" to CleanableAppCandidate("com.whatsapp", "WhatsApp", false, true),
            "com.zhiliaoapp.musically" to CleanableAppCandidate("com.zhiliaoapp.musically", "TikTok", false, true),
            "com.spotify.music" to CleanableAppCandidate("com.spotify.music", "Spotify", false, true),
            "com.android.systemui" to CleanableAppCandidate("com.android.systemui", "System UI", true, false),
        )

        val ranked = DumpsysMemInfoParser.aggregateTopMemoryUsers(
            entries = entries,
            candidatesByPackage = candidates,
            protectedPackages = setOf("com.spotify.music"),
        )

        assertEquals(2, ranked.size)
        assertEquals("com.zhiliaoapp.musically", ranked[0].packageName)
        assertEquals(403L, ranked[0].memoryMb)
        assertEquals("com.whatsapp", ranked[1].packageName)
        assertEquals(250L, ranked[1].memoryMb)
        assertEquals(listOf("com.whatsapp", "com.whatsapp:push"), ranked[1].processNames)
        assertTrue(ranked.none { it.packageName == "com.spotify.music" || it.packageName == "com.android.systemui" })
    }
}
