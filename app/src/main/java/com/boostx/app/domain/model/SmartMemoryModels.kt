package com.boostx.app.domain.model

enum class CleanupAggressiveness(
    val label: String,
    val description: String,
) {
    LIGHT(
        label = "Light",
        description = "Only apps unused for 24 hours or more.",
    ),
    BALANCED(
        label = "Balanced",
        description = "Background apps unused for 15 minutes or more.",
    ),
    STRONG(
        label = "Strong",
        description = "All eligible background apps.",
    ),
}

enum class CleanupMode(val label: String) {
    NORMAL("Normal"),
    SHIZUKU("Shizuku"),
}

enum class CleanupTrigger {
    MANUAL,
    PRE_LAUNCH,
}

enum class MemoryPressure(val label: String) {
    COMFORTABLE("Comfortable"),
    TIGHT("Tight"),
    CRITICAL("Critical");

    companion object {
        fun from(
            totalBytes: Long,
            availableBytes: Long,
            lowMemory: Boolean,
        ): MemoryPressure {
            if (lowMemory) return CRITICAL
            if (totalBytes <= 0L) return COMFORTABLE

            val clampedAvailable = availableBytes.coerceIn(0L, totalBytes)
            return when {
                clampedAvailable.toDouble() * 10.0 < totalBytes.toDouble() -> CRITICAL
                clampedAvailable.toDouble() * 4.0 > totalBytes.toDouble() -> COMFORTABLE
                else -> TIGHT
            }
        }

        fun fromMb(
            totalMb: Long,
            availableMb: Long,
            lowMemory: Boolean,
        ): MemoryPressure = from(
            totalBytes = totalMb.coerceAtLeast(0L),
            availableBytes = availableMb.coerceAtLeast(0L),
            lowMemory = lowMemory,
        )
    }
}

enum class MemorySamplingSource(val isUiOnly: Boolean) {
    MEMORY_SCREEN(isUiOnly = true),
    LIBRARY_CARD(isUiOnly = true),
    OVERLAY(isUiOnly = false),
    ACTIVE_SESSION(isUiOnly = false),
}

data class CleanupRun(
    val id: Long = 0L,
    val startedAt: Long,
    val availableBeforeMb: Long,
    val availableAfterMb: Long,
    val freedMb: Long,
    val killedCount: Int,
    val durationMs: Long,
    val mode: CleanupMode,
    val aggressiveness: CleanupAggressiveness,
    val trigger: CleanupTrigger,
)

data class KeepApp(
    val packageName: String,
)

data class SessionMemorySample(
    val sessionId: Long,
    val tOffsetSec: Int,
    val availableMb: Long,
)

data class CleanableAppCandidate(
    val packageName: String,
    val name: String,
    val isSystemApp: Boolean,
    val isLaunchable: Boolean,
    val isKeepDefaultCategory: Boolean = false,
)

data class UsageTimestampsResult(
    val usageAccessGranted: Boolean,
    val lastUsedByPackageMs: Map<String, Long>,
)

data class RecentAppUsageItem(
    val packageName: String,
    val appName: String,
    val lastUsedAtMs: Long,
    val totalTimeInForegroundMs: Long,
    val isRecentlyActive: Boolean,
    val isProtected: Boolean,
)

data class RecentAppsUsageResult(
    val usageAccessGranted: Boolean,
    val items: List<RecentAppUsageItem>,
)

data class CleanupResult(
    val before: MemorySnapshot,
    val after: MemorySnapshot,
    val availableBeforeMb: Long,
    val availableAfterMb: Long,
    val freedMb: Long,
    val killedCount: Int,
    val durationMs: Long,
    val mode: CleanupMode,
    val requestedAggressiveness: CleanupAggressiveness,
    val effectiveAggressiveness: CleanupAggressiveness,
    val trigger: CleanupTrigger,
    val verdict: String,
    val hint: String? = null,
    val usageAccessMissingFallback: Boolean = false,
    val androidBackgroundKillRestricted: Boolean = false,
)

sealed interface CleanupOutcome {
    data class Completed(val result: CleanupResult) : CleanupOutcome
    data class Cooldown(
        val remainingSeconds: Int,
        val message: String,
    ) : CleanupOutcome
    data class AlreadyCleanedForSession(
        val message: String,
    ) : CleanupOutcome
}

object SessionMemoryDownsampler {
    const val MAX_POINTS_PER_SESSION = 360

    fun downsample(
        samples: List<SessionMemorySample>,
        maxPoints: Int = MAX_POINTS_PER_SESSION,
    ): List<SessionMemorySample> {
        if (maxPoints <= 0 || samples.isEmpty()) return emptyList()
        val sorted = samples.sortedBy { it.tOffsetSec }
        if (sorted.size <= maxPoints) return sorted
        if (maxPoints == 1) return listOf(sorted.last())

        val result = ArrayList<SessionMemorySample>(maxPoints)
        val lastIndex = sorted.lastIndex
        val denominator = (maxPoints - 1).toLong()
        for (i in 0 until maxPoints) {
            val pickedIndex = ((i.toLong() * lastIndex) / denominator).toInt()
            result += sorted[pickedIndex]
        }
        return result
    }
}

enum class ShizukuAvailability {
    NOT_INSTALLED,
    NOT_RUNNING,
    PERMISSION_NOT_GRANTED,
    READY,
}

data class ShizukuProcessMemoryInfo(
    val processName: String,
    val memoryKb: Long,
    val pid: Int? = null,
)

data class AppMemoryUsageItem(
    val packageName: String,
    val appName: String,
    val memoryMb: Long,
    val memoryKb: Long,
    val processNames: List<String>,
)
