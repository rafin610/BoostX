package com.boostx.app.ui.screens.memory

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.CleanupResult
import com.boostx.app.domain.model.CleanupRun
import com.boostx.app.domain.model.MemorySnapshot
import com.boostx.app.domain.model.SessionMemorySample
import com.boostx.app.domain.model.ShizukuAvailability

@Immutable
data class TopMemoryUserUiItem(
    val packageName: String,
    val appName: String,
    val memoryMb: Long,
    val icon: ImageBitmap? = null,
    val isClosing: Boolean = false,
)

@Immutable
data class RecentAppUsageUiItem(
    val packageName: String,
    val appName: String,
    val lastUsedAtMs: Long,
    val totalTimeInForegroundMs: Long,
    val isRecentlyActive: Boolean,
    val isProtected: Boolean,
    val icon: ImageBitmap? = null,
)

@Immutable
data class MemoryUiState(
    val snapshot: MemorySnapshot = MemorySnapshot.Empty,
    val selectedAggressiveness: CleanupAggressiveness = CleanupAggressiveness.BALANCED,
    val usageAccessGranted: Boolean = true,
    val protectedAppsCount: Int = 0,
    val isCleaning: Boolean = false,
    val cooldownSecondsRemaining: Int = 0,
    val cooldownMessage: String? = null,
    val cleanupErrorMessage: String? = null,
    val lastCleanupResult: CleanupResult? = null,
    val recentCleanups: List<CleanupRun> = emptyList(),
    val lastSessionSamples: List<SessionMemorySample> = emptyList(),
    val isLoadingRecentApps: Boolean = false,
    val recentAppUsages: List<RecentAppUsageUiItem> = emptyList(),
    val shizukuModeEnabled: Boolean = false,
    val shizukuAvailability: ShizukuAvailability = ShizukuAvailability.NOT_INSTALLED,
    val isShizukuSetupExpanded: Boolean = false,
    val isLoadingTopMemoryUsers: Boolean = false,
    val topMemoryUsers: List<TopMemoryUserUiItem> = emptyList(),
    val topMemoryUsersError: String? = null,
    val shizukuActionMessage: String? = null,
)
