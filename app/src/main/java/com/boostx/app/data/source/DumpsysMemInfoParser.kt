package com.boostx.app.data.source

import com.boostx.app.data.shizuku.ShizukuCommandValidator
import com.boostx.app.domain.model.AppMemoryUsageItem
import com.boostx.app.domain.model.CleanableAppCandidate
import com.boostx.app.domain.model.ShizukuProcessMemoryInfo
import java.util.Locale
import kotlin.math.roundToLong

object DumpsysMemInfoParser {

    private enum class Section {
        NONE,
        PSS,
        RSS,
    }

    private val PROCESS_LINE_REGEX = Regex(
        pattern = """^\s*([0-9][0-9,_.]*)\s*(K|KB|M|MB|G|GB)?\s*:\s*([^\s(]+)(?:\s*\((.*?)\))?.*$""",
        option = RegexOption.IGNORE_CASE,
    )

    private val PID_REGEX = Regex("""\bpid\s+(\d+)\b""", RegexOption.IGNORE_CASE)

    fun parse(rawOutput: String): List<ShizukuProcessMemoryInfo> {
        if (rawOutput.isBlank()) return emptyList()

        val pssEntries = mutableListOf<ShizukuProcessMemoryInfo>()
        val rssEntries = mutableListOf<ShizukuProcessMemoryInfo>()
        var currentSection = Section.NONE
        var currentSectionCount = 0

        rawOutput.lineSequence().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty()) {
                if (currentSection != Section.NONE && currentSectionCount > 0) {
                    currentSection = Section.NONE
                    currentSectionCount = 0
                }
                return@forEach
            }

            if (trimmed.startsWith("Total PSS by process:", ignoreCase = true)) {
                currentSection = Section.PSS
                currentSectionCount = 0
                return@forEach
            }
            if (trimmed.startsWith("Total RSS by process:", ignoreCase = true)) {
                currentSection = Section.RSS
                currentSectionCount = 0
                return@forEach
            }

            // Exit the active summary block when another unindented section header starts
            if (
                currentSection != Section.NONE &&
                !line.first().isWhitespace() &&
                trimmed.endsWith(":")
            ) {
                currentSection = Section.NONE
                currentSectionCount = 0
                return@forEach
            }

            if (currentSection == Section.NONE) return@forEach

            val parsed = parseProcessLine(trimmed) ?: return@forEach
            currentSectionCount++
            when (currentSection) {
                Section.PSS -> pssEntries += parsed
                Section.RSS -> rssEntries += parsed
                Section.NONE -> Unit
            }
        }

        return if (pssEntries.isNotEmpty()) pssEntries else rssEntries
    }

    fun extractPackageName(processName: String): String? {
        val candidate = processName.substringBefore(':').trim()
        return candidate.takeIf { ShizukuCommandValidator.isValidPackageName(it) }
    }

    fun aggregateTopMemoryUsers(
        entries: List<ShizukuProcessMemoryInfo>,
        candidatesByPackage: Map<String, CleanableAppCandidate>,
        protectedPackages: Set<String>,
        limit: Int = 20,
    ): List<AppMemoryUsageItem> {
        if (entries.isEmpty() || limit <= 0) return emptyList()

        val kbByPackage = LinkedHashMap<String, Long>()
        val processesByPackage = LinkedHashMap<String, MutableSet<String>>()

        for (entry in entries) {
            if (entry.memoryKb <= 0L) continue
            val pkg = extractPackageName(entry.processName) ?: continue
            if (pkg in protectedPackages) continue
            val candidate = candidatesByPackage[pkg] ?: continue
            if (candidate.isSystemApp) continue

            kbByPackage[pkg] = (kbByPackage[pkg] ?: 0L) + entry.memoryKb
            processesByPackage.getOrPut(pkg) { LinkedHashSet() }.add(entry.processName)
        }

        return kbByPackage.entries
            .mapNotNull { (pkg, totalKb) ->
                val memoryMb = ((totalKb + 512L) / 1024L).coerceAtLeast(if (totalKb > 0L) 1L else 0L)
                if (memoryMb <= 0L) return@mapNotNull null
                val candidate = candidatesByPackage[pkg] ?: return@mapNotNull null
                AppMemoryUsageItem(
                    packageName = pkg,
                    appName = candidate.name,
                    memoryMb = memoryMb,
                    memoryKb = totalKb,
                    processNames = processesByPackage[pkg]?.toList().orEmpty(),
                )
            }
            .sortedWith(
                compareByDescending<AppMemoryUsageItem> { it.memoryKb }
                    .thenBy { it.appName.lowercase(Locale.getDefault()) },
            )
            .take(limit)
    }

    private fun parseProcessLine(trimmedLine: String): ShizukuProcessMemoryInfo? {
        val match = PROCESS_LINE_REGEX.matchEntire(trimmedLine) ?: return null
        val rawNumber = match.groupValues[1]
            .replace(",", "")
            .replace("_", "")
        val rawUnit = match.groupValues[2].uppercase(Locale.US)
        val processName = match.groupValues[3].trim()
        val metadata = match.groupValues[4]

        if (processName.isEmpty() || processName.endsWith(":")) return null
        val numericValue = rawNumber.toDoubleOrNull() ?: return null
        if (!numericValue.isFinite() || numericValue < 0.0) return null

        val multiplierKb = when (rawUnit) {
            "", "K", "KB" -> 1.0
            "M", "MB" -> 1024.0
            "G", "GB" -> 1024.0 * 1024.0
            else -> return null
        }

        val computedKbDouble = numericValue * multiplierKb
        if (!computedKbDouble.isFinite() || computedKbDouble > MAX_REASONABLE_KB) return null
        val memoryKb = computedKbDouble.roundToLong()

        val pid = PID_REGEX.find(metadata)?.groupValues?.getOrNull(1)?.toIntOrNull()
        return ShizukuProcessMemoryInfo(
            processName = processName,
            memoryKb = memoryKb,
            pid = pid,
        )
    }

    private const val MAX_REASONABLE_KB = 1_000_000_000_000.0
}
