package com.boostx.app.data.source

import java.io.File

data class ProcMemInfoData(
    val memTotalKb: Long? = null,
    val memAvailableKb: Long? = null,
    val cachedKb: Long? = null,
    val swapTotalKb: Long? = null,
    val swapFreeKb: Long? = null,
) {
    val hasAnyField: Boolean
        get() = memTotalKb != null ||
            memAvailableKb != null ||
            cachedKb != null ||
            swapTotalKb != null ||
            swapFreeKb != null
}

object ProcMemInfoParser {
    private const val DEFAULT_PROC_MEMINFO_PATH = "/proc/meminfo"

    fun readProcMemInfo(path: String = DEFAULT_PROC_MEMINFO_PATH): ProcMemInfoData? =
        runCatching {
            val file = File(path)
            if (!file.canRead()) return@runCatching null
            file.bufferedReader().useLines { lines ->
                parseLines(lines)
            }.takeIf { it.hasAnyField }
        }.getOrNull()

    fun parse(content: String): ProcMemInfoData =
        parseLines(content.lineSequence())

    fun parseLines(lines: Sequence<String>): ProcMemInfoData {
        var memTotalKb: Long? = null
        var memAvailableKb: Long? = null
        var cachedKb: Long? = null
        var swapTotalKb: Long? = null
        var swapFreeKb: Long? = null

        for (rawLine in lines) {
            val colonIdx = rawLine.indexOf(':')
            if (colonIdx <= 0) continue

            val key = rawLine.substring(0, colonIdx).trim()
            if (key !in TARGET_KEYS) continue

            val valueKb = parseKbValue(rawLine.substring(colonIdx + 1)) ?: continue
            when (key) {
                KEY_MEM_TOTAL -> memTotalKb = valueKb
                KEY_MEM_AVAILABLE -> memAvailableKb = valueKb
                KEY_CACHED -> cachedKb = valueKb
                KEY_SWAP_TOTAL -> swapTotalKb = valueKb
                KEY_SWAP_FREE -> swapFreeKb = valueKb
            }
        }

        return ProcMemInfoData(
            memTotalKb = memTotalKb,
            memAvailableKb = memAvailableKb,
            cachedKb = cachedKb,
            swapTotalKb = swapTotalKb,
            swapFreeKb = swapFreeKb,
        )
    }

    private fun parseKbValue(rawValue: String): Long? {
        val tokens = rawValue.trim().split(WHITESPACE_REGEX)
        val numberStr = tokens.firstOrNull()?.takeIf { it.isNotEmpty() } ?: return null
        val number = numberStr.toLongOrNull() ?: return null
        if (number < 0L) return null

        val unit = tokens.getOrNull(1)?.lowercase()
        return when (unit) {
            null, "", "kb" -> number
            "mb" -> if (number <= Long.MAX_VALUE / 1024L) number * 1024L else null
            "gb" -> if (number <= Long.MAX_VALUE / (1024L * 1024L)) number * 1024L * 1024L else null
            "b", "bytes" -> number / 1024L
            else -> null
        }
    }

    private const val KEY_MEM_TOTAL = "MemTotal"
    private const val KEY_MEM_AVAILABLE = "MemAvailable"
    private const val KEY_CACHED = "Cached"
    private const val KEY_SWAP_TOTAL = "SwapTotal"
    private const val KEY_SWAP_FREE = "SwapFree"

    private val TARGET_KEYS = setOf(
        KEY_MEM_TOTAL,
        KEY_MEM_AVAILABLE,
        KEY_CACHED,
        KEY_SWAP_TOTAL,
        KEY_SWAP_FREE,
    )
    private val WHITESPACE_REGEX = Regex("\\s+")
}
