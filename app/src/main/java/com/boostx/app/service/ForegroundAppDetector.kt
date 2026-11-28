package com.boostx.app.service

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import com.boostx.app.util.PermissionUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ForegroundAppDetector @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val usageStatsManager =
        context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager

    /**
     * Queries UsageStatsManager events since [sinceEpochMs] to return the most recent non-transient
     * foreground package, or null if unavailable or unchanged.
     */
    @Suppress("DEPRECATION")
    fun detectForegroundPackage(sinceEpochMs: Long): String? {
        if (!PermissionUtils.hasUsageStatsAccess(context)) return null
        val manager = usageStatsManager ?: return null

        val endMs = System.currentTimeMillis()
        val startMs = sinceEpochMs.coerceAtMost(endMs - 1_000L)
        val events = runCatching {
            manager.queryEvents(startMs, endMs)
        }.getOrNull() ?: return null

        val event = UsageEvents.Event()
        var latestForeground: String? = null

        while (events.hasNextEvent()) {
            if (!events.getNextEvent(event)) break
            val isResumed = (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                    event.eventType == UsageEvents.Event.ACTIVITY_RESUMED
                ) || event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND
            if (isResumed) {
                val pkg = event.packageName
                if (!pkg.isNullOrBlank() && pkg !in TRANSIENT_SYSTEM_PACKAGES) {
                    latestForeground = pkg
                }
            }
        }
        return latestForeground
    }

    private companion object {
        val TRANSIENT_SYSTEM_PACKAGES = setOf(
            "com.android.systemui",
            "com.google.android.permissioncontroller",
            "com.android.permissioncontroller",
            "com.android.packageinstaller",
        )
    }
}
