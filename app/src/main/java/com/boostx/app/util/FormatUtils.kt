package com.boostx.app.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs

object FormatUtils {

    fun formatMemoryGb(bytes: Long): String {
        val gb = bytes.toFloat() / (1024f * 1024f * 1024f)
        return String.format(Locale.US, "%.1f", gb)
    }

    fun formatTotalMemoryGb(bytes: Long): String {
        val gb = bytes.toFloat() / (1024f * 1024f * 1024f)
        val roundedInt = kotlin.math.round(gb)
        return if (abs(gb - roundedInt) < 0.08f) {
            "${roundedInt.toInt()} GB"
        } else {
            String.format(Locale.US, "%.1f GB", gb)
        }
    }

    fun formatMbAsGb(mb: Long): String {
        val gb = mb.toFloat() / 1024f
        return String.format(Locale.US, "%.1f", gb)
    }

    fun formatDurationShort(durationMs: Long): String {
        val safeMs = durationMs.coerceAtLeast(0L)
        val totalMinutes = TimeUnit.MILLISECONDS.toMinutes(safeMs)
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return when {
            hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
            hours > 0 -> "${hours}h"
            totalMinutes > 0 -> "${totalMinutes}m"
            else -> "0m"
        }
    }

    fun formatRelativeLastPlayed(
        lastPlayedAtMs: Long?,
        nowMs: Long = System.currentTimeMillis(),
        prefixPlayed: Boolean = false,
    ): String {
        if (lastPlayedAtMs == null || lastPlayedAtMs <= 0L) {
            return "Not played yet"
        }
        val diffMs = (nowMs - lastPlayedAtMs).coerceAtLeast(0L)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(diffMs)
        val hours = TimeUnit.MILLISECONDS.toHours(diffMs)
        val days = TimeUnit.MILLISECONDS.toDays(diffMs)

        val core = when {
            minutes < 1 -> "Just now"
            minutes == 1L -> "1 minute ago"
            minutes < 60 -> "$minutes minutes ago"
            hours == 1L -> "1 hour ago"
            hours < 24 -> "$hours hours ago"
            days == 1L -> return "Yesterday"
            days < 7 -> "$days days ago"
            days < 14 -> return "Last week"
            else -> {
                val formatter = SimpleDateFormat("MMM d", Locale.getDefault())
                return formatter.format(Date(lastPlayedAtMs))
            }
        }
        return if (prefixPlayed) "Played $core" else core
    }

    fun formatTemperatureC(tempC: Float): String {
        if (tempC <= 0f) return "--"
        val rounded = kotlin.math.round(tempC * 10f) / 10f
        return if (rounded % 1f == 0f) {
            "${rounded.toInt()}°C"
        } else {
            String.format(Locale.US, "%.1f°C", rounded)
        }
    }

    fun formatStorageSize(bytes: Long): String {
        val safe = bytes.coerceAtLeast(0L)
        val kb = 1024f
        val mb = kb * 1024f
        val gb = mb * 1024f
        return when {
            safe >= gb -> String.format(Locale.US, "%.2f GB", safe / gb)
            safe >= mb -> String.format(Locale.US, "%.0f MB", safe / mb)
            safe >= kb -> String.format(Locale.US, "%.0f KB", safe / kb)
            else -> "$safe B"
        }
    }

    fun formatProtectedAppsCount(count: Int): String = when (count) {
        1 -> "1 app is protected"
        else -> "$count apps are protected"
    }

    fun formatMemoryAmountMb(mb: Long): String {
        val absMb = abs(mb)
        return when {
            absMb >= 1024L -> {
                val sign = if (mb < 0L) "-" else ""
                "$sign${formatMbAsGb(absMb)} GB"
            }
            else -> "$mb MB"
        }
    }

    fun formatFreedDelta(freedMb: Long): String = when {
        freedMb > 0L -> "+${formatMemoryAmountMb(freedMb)}"
        freedMb == 0L -> "0 MB"
        else -> formatMemoryAmountMb(freedMb)
    }

    fun formatRelativeCleanupTime(
        timestampMs: Long,
        nowMs: Long = System.currentTimeMillis(),
    ): String {
        val diffMs = (nowMs - timestampMs).coerceAtLeast(0L)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(diffMs)
        val hours = TimeUnit.MILLISECONDS.toHours(diffMs)
        return when {
            minutes < 1L -> "Just now"
            minutes < 60L -> "${minutes}m ago"
            hours < 24L -> "${hours}h ago"
            else -> SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(timestampMs))
        }
    }
}
