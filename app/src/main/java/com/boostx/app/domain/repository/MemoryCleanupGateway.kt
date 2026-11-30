package com.boostx.app.domain.repository

import com.boostx.app.domain.model.CleanableAppCandidate
import com.boostx.app.domain.model.RecentAppsUsageResult
import com.boostx.app.domain.model.UsageTimestampsResult

interface TimeProvider {
    fun nowWallMs(): Long
    fun elapsedRealtimeMs(): Long
}

interface MemoryCleanupGateway {
    suspend fun getLaunchableApps(): List<CleanableAppCandidate>
    suspend fun getBuiltInProtectedPackages(): Set<String>
    suspend fun getForegroundPackage(nowWallMs: Long): String?
    suspend fun getUsageTimestamps(nowWallMs: Long): UsageTimestampsResult
    suspend fun killBackgroundPackage(packageName: String): Boolean

    fun isBackgroundKillRestrictedByPlatform(): Boolean = false

    suspend fun getRecentAppsUsage(
        nowWallMs: Long,
        protectedPackages: Set<String>,
        limit: Int = 12,
    ): RecentAppsUsageResult = RecentAppsUsageResult(
        usageAccessGranted = false,
        items = emptyList(),
    )
}
