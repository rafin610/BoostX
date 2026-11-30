package com.boostx.app.domain.repository

import com.boostx.app.domain.model.LastBoostStats
import com.boostx.app.domain.model.OverlayConfig
import com.boostx.app.domain.model.SavedSystemSettingsSnapshot
import kotlinx.coroutines.flow.Flow

interface AppPreferencesRepository {
    fun observeOnboardingCompleted(): Flow<Boolean>
    suspend fun setOnboardingCompleted(completed: Boolean)

    fun observeOverlayConfig(): Flow<OverlayConfig>
    suspend fun getOverlayConfig(): OverlayConfig
    suspend fun updateOverlayPosition(xDp: Float, yDp: Float)
    suspend fun updateOverlayAppearance(scale: Float, alpha: Float)
    suspend fun setOverlayCollapsed(collapsed: Boolean)

    fun observeLastBoostStats(): Flow<LastBoostStats?>
    suspend fun saveLastBoostStats(stats: LastBoostStats)

    fun observeSavedSettingsSnapshot(): Flow<SavedSystemSettingsSnapshot>
    suspend fun getSavedSettingsSnapshot(): SavedSystemSettingsSnapshot
    suspend fun saveSettingsSnapshot(snapshot: SavedSystemSettingsSnapshot)
    suspend fun clearSettingsSnapshot()

    fun observeShizukuModeEnabled(): Flow<Boolean>
    suspend fun isShizukuModeEnabled(): Boolean
    suspend fun setShizukuModeEnabled(enabled: Boolean)

    fun observeAnalyticsEnabled(): Flow<Boolean> = kotlinx.coroutines.flow.flowOf(true)
    suspend fun isAnalyticsEnabled(): Boolean = true
    suspend fun setAnalyticsEnabled(enabled: Boolean) = Unit

    suspend fun isInitialGamesScanned(): Boolean = false
    suspend fun setInitialGamesScanned(scanned: Boolean) = Unit
}
