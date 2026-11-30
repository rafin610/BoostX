package com.boostx.app.data.repository

import com.boostx.app.data.local.datastore.AppSettingsDataStore
import com.boostx.app.domain.model.LastBoostStats
import com.boostx.app.domain.model.OverlayConfig
import com.boostx.app.domain.model.SavedSystemSettingsSnapshot
import com.boostx.app.domain.repository.AppPreferencesRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class AppPreferencesRepositoryImpl @Inject constructor(
    private val dataStore: AppSettingsDataStore,
) : AppPreferencesRepository {
    override fun observeOnboardingCompleted(): Flow<Boolean> =
        dataStore.onboardingCompleted

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.setOnboardingCompleted(completed)
    }

    override fun observeOverlayConfig(): Flow<OverlayConfig> =
        dataStore.overlayConfig

    override suspend fun getOverlayConfig(): OverlayConfig =
        dataStore.getOverlayConfig()

    override suspend fun updateOverlayPosition(xDp: Float, yDp: Float) {
        dataStore.updateOverlayPosition(xDp = xDp, yDp = yDp)
    }

    override suspend fun updateOverlayAppearance(scale: Float, alpha: Float) {
        dataStore.updateOverlayAppearance(scale = scale, alpha = alpha)
    }

    override suspend fun setOverlayCollapsed(collapsed: Boolean) {
        dataStore.setOverlayCollapsed(collapsed)
    }

    override fun observeLastBoostStats(): Flow<LastBoostStats?> =
        dataStore.lastBoostStats

    override suspend fun saveLastBoostStats(stats: LastBoostStats) {
        dataStore.saveLastBoostStats(stats)
    }

    override fun observeSavedSettingsSnapshot(): Flow<SavedSystemSettingsSnapshot> =
        dataStore.savedSettingsSnapshot

    override suspend fun getSavedSettingsSnapshot(): SavedSystemSettingsSnapshot =
        dataStore.getSavedSettingsSnapshot()

    override suspend fun saveSettingsSnapshot(snapshot: SavedSystemSettingsSnapshot) {
        dataStore.saveSettingsSnapshot(snapshot)
    }

    override suspend fun clearSettingsSnapshot() {
        dataStore.clearSettingsSnapshot()
    }

    override fun observeShizukuModeEnabled(): Flow<Boolean> =
        dataStore.shizukuModeEnabled

    override suspend fun isShizukuModeEnabled(): Boolean =
        dataStore.isShizukuModeEnabled()

    override suspend fun setShizukuModeEnabled(enabled: Boolean) {
        dataStore.setShizukuModeEnabled(enabled)
    }

    override fun observeAnalyticsEnabled(): Flow<Boolean> =
        dataStore.analyticsEnabled

    override suspend fun isAnalyticsEnabled(): Boolean =
        dataStore.isAnalyticsEnabled()

    override suspend fun setAnalyticsEnabled(enabled: Boolean) {
        dataStore.setAnalyticsEnabled(enabled)
    }

    override suspend fun isInitialGamesScanned(): Boolean =
        dataStore.isInitialGamesScanned()

    override suspend fun setInitialGamesScanned(scanned: Boolean) {
        dataStore.setInitialGamesScanned(scanned)
    }
}
