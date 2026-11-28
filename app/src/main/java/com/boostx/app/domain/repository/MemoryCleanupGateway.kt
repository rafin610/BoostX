package com.boostx.app.domain.repository

import com.boostx.app.domain.model.CleanableAppCandidate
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
}
