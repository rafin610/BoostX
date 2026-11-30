package com.boostx.app.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.boostx.app.domain.model.LastBoostStats
import com.boostx.app.domain.model.OverlayConfig
import com.boostx.app.domain.model.SavedSystemSettingsSnapshot
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.boostXPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "boostx_settings",
)

interface KeepListSeedStore {
    suspend fun isKeepListSeeded(): Boolean
    suspend fun setKeepListSeeded(seeded: Boolean)
}

@Singleton
class AppSettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
) : KeepListSeedStore {
    private val dataStore: DataStore<Preferences> = context.boostXPreferencesDataStore

    private val safePreferences: Flow<Preferences> = dataStore.data.catch { exception ->
        if (exception is IOException) {
            emit(emptyPreferences())
        } else {
            throw exception
        }
    }

    val onboardingCompleted: Flow<Boolean> = safePreferences.map { prefs ->
        prefs[KEY_ONBOARDING_COMPLETED] ?: false
    }

    val overlayConfig: Flow<OverlayConfig> = safePreferences.map { prefs ->
        prefs.toOverlayConfig()
    }

    val lastBoostStats: Flow<LastBoostStats?> = safePreferences.map { prefs ->
        val before = prefs[KEY_LAST_BOOST_BEFORE_MB]
        val after = prefs[KEY_LAST_BOOST_AFTER_MB]
        val total = prefs[KEY_LAST_BOOST_TOTAL_MB]
        val freed = prefs[KEY_LAST_BOOST_FREED_MB]
        val timestamp = prefs[KEY_LAST_BOOST_AT_MS]
        if (before != null && after != null && total != null && freed != null && timestamp != null) {
            LastBoostStats(
                beforeUsedMb = before,
                afterUsedMb = after,
                totalMb = total,
                freedMb = freed,
                timestampMs = timestamp,
            )
        } else {
            null
        }
    }

    val savedSettingsSnapshot: Flow<SavedSystemSettingsSnapshot> = safePreferences.map { prefs ->
        prefs.toSavedSettingsSnapshot()
    }

    val shizukuModeEnabled: Flow<Boolean> = safePreferences.map { prefs ->
        prefs[KEY_SHIZUKU_MODE_ENABLED] ?: false
    }

    val analyticsEnabled: Flow<Boolean> = safePreferences.map { prefs ->
        prefs[KEY_ANALYTICS_ENABLED] ?: true
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun isShizukuModeEnabled(): Boolean =
        safePreferences.first()[KEY_SHIZUKU_MODE_ENABLED] ?: false

    suspend fun setShizukuModeEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_SHIZUKU_MODE_ENABLED] = enabled
        }
    }

    suspend fun isAnalyticsEnabled(): Boolean =
        safePreferences.first()[KEY_ANALYTICS_ENABLED] ?: true

    suspend fun setAnalyticsEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_ANALYTICS_ENABLED] = enabled
        }
    }

    suspend fun isInitialGamesScanned(): Boolean =
        safePreferences.first()[KEY_INITIAL_GAMES_SCANNED] ?: false

    suspend fun setInitialGamesScanned(scanned: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_INITIAL_GAMES_SCANNED] = scanned
        }
    }

    override suspend fun isKeepListSeeded(): Boolean =
        safePreferences.first()[KEY_KEEP_LIST_SEEDED] ?: false

    override suspend fun setKeepListSeeded(seeded: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_KEEP_LIST_SEEDED] = seeded
        }
    }

    suspend fun getOverlayConfig(): OverlayConfig =
        safePreferences.first().toOverlayConfig()

    suspend fun updateOverlayPosition(xDp: Float, yDp: Float) {
        dataStore.edit { prefs ->
            prefs[KEY_OVERLAY_X_DP] = xDp
            prefs[KEY_OVERLAY_Y_DP] = yDp
        }
    }

    suspend fun updateOverlayAppearance(scale: Float, alpha: Float) {
        dataStore.edit { prefs ->
            prefs[KEY_OVERLAY_SCALE] = scale.coerceIn(0.75f, 1.35f)
            prefs[KEY_OVERLAY_ALPHA] = alpha.coerceIn(0.45f, 1.0f)
        }
    }

    suspend fun setOverlayCollapsed(collapsed: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_OVERLAY_COLLAPSED] = collapsed
        }
    }

    suspend fun saveLastBoostStats(stats: LastBoostStats) {
        dataStore.edit { prefs ->
            prefs[KEY_LAST_BOOST_BEFORE_MB] = stats.beforeUsedMb
            prefs[KEY_LAST_BOOST_AFTER_MB] = stats.afterUsedMb
            prefs[KEY_LAST_BOOST_TOTAL_MB] = stats.totalMb
            prefs[KEY_LAST_BOOST_FREED_MB] = stats.freedMb
            prefs[KEY_LAST_BOOST_AT_MS] = stats.timestampMs
        }
    }

    suspend fun getSavedSettingsSnapshot(): SavedSystemSettingsSnapshot =
        safePreferences.first().toSavedSettingsSnapshot()

    suspend fun saveSettingsSnapshot(snapshot: SavedSystemSettingsSnapshot) {
        dataStore.edit { prefs ->
            prefs[KEY_SESSION_ACTIVE] = snapshot.activeSessionActive
            if (snapshot.activePackageName != null) {
                prefs[KEY_SESSION_PACKAGE] = snapshot.activePackageName
            } else {
                prefs.remove(KEY_SESSION_PACKAGE)
            }
            prefs[KEY_SESSION_STARTED_AT] = snapshot.activeSessionStartedAt
            prefs[KEY_SESSION_MEMORY_FREED_MB] = snapshot.activeMemoryFreedMb
            prefs[KEY_SESSION_START_BATTERY] = snapshot.activeStartBatteryPercent

            prefs[KEY_DND_MODIFIED] = snapshot.dndModified
            if (snapshot.savedInterruptionFilter != null) {
                prefs[KEY_SAVED_DND_FILTER] = snapshot.savedInterruptionFilter
            } else {
                prefs.remove(KEY_SAVED_DND_FILTER)
            }

            prefs[KEY_BRIGHTNESS_MODIFIED] = snapshot.brightnessModified
            if (snapshot.savedBrightnessMode != null) {
                prefs[KEY_SAVED_BRIGHTNESS_MODE] = snapshot.savedBrightnessMode
            } else {
                prefs.remove(KEY_SAVED_BRIGHTNESS_MODE)
            }
            if (snapshot.savedBrightnessValue != null) {
                prefs[KEY_SAVED_BRIGHTNESS_VALUE] = snapshot.savedBrightnessValue
            } else {
                prefs.remove(KEY_SAVED_BRIGHTNESS_VALUE)
            }

            prefs[KEY_ROTATION_MODIFIED] = snapshot.rotationModified
            if (snapshot.savedAccelerometerRotation != null) {
                prefs[KEY_SAVED_ACCEL_ROTATION] = snapshot.savedAccelerometerRotation
            } else {
                prefs.remove(KEY_SAVED_ACCEL_ROTATION)
            }
            if (snapshot.savedUserRotation != null) {
                prefs[KEY_SAVED_USER_ROTATION] = snapshot.savedUserRotation
            } else {
                prefs.remove(KEY_SAVED_USER_ROTATION)
            }
        }
    }

    suspend fun clearSettingsSnapshot() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_SESSION_ACTIVE)
            prefs.remove(KEY_SESSION_PACKAGE)
            prefs.remove(KEY_SESSION_STARTED_AT)
            prefs.remove(KEY_SESSION_MEMORY_FREED_MB)
            prefs.remove(KEY_SESSION_START_BATTERY)
            prefs.remove(KEY_DND_MODIFIED)
            prefs.remove(KEY_SAVED_DND_FILTER)
            prefs.remove(KEY_BRIGHTNESS_MODIFIED)
            prefs.remove(KEY_SAVED_BRIGHTNESS_MODE)
            prefs.remove(KEY_SAVED_BRIGHTNESS_VALUE)
            prefs.remove(KEY_ROTATION_MODIFIED)
            prefs.remove(KEY_SAVED_ACCEL_ROTATION)
            prefs.remove(KEY_SAVED_USER_ROTATION)
        }
    }

    private fun Preferences.toOverlayConfig(): OverlayConfig = OverlayConfig(
        xDp = this[KEY_OVERLAY_X_DP] ?: 16f,
        yDp = this[KEY_OVERLAY_Y_DP] ?: 120f,
        scale = this[KEY_OVERLAY_SCALE] ?: 1.0f,
        alpha = this[KEY_OVERLAY_ALPHA] ?: 0.94f,
        collapsed = this[KEY_OVERLAY_COLLAPSED] ?: false,
    )

    private fun Preferences.toSavedSettingsSnapshot(): SavedSystemSettingsSnapshot =
        SavedSystemSettingsSnapshot(
            activeSessionActive = this[KEY_SESSION_ACTIVE] ?: false,
            activePackageName = this[KEY_SESSION_PACKAGE],
            activeSessionStartedAt = this[KEY_SESSION_STARTED_AT] ?: 0L,
            activeMemoryFreedMb = this[KEY_SESSION_MEMORY_FREED_MB] ?: 0L,
            activeStartBatteryPercent = this[KEY_SESSION_START_BATTERY] ?: 0,
            dndModified = this[KEY_DND_MODIFIED] ?: false,
            savedInterruptionFilter = this[KEY_SAVED_DND_FILTER],
            brightnessModified = this[KEY_BRIGHTNESS_MODIFIED] ?: false,
            savedBrightnessMode = this[KEY_SAVED_BRIGHTNESS_MODE],
            savedBrightnessValue = this[KEY_SAVED_BRIGHTNESS_VALUE],
            rotationModified = this[KEY_ROTATION_MODIFIED] ?: false,
            savedAccelerometerRotation = this[KEY_SAVED_ACCEL_ROTATION],
            savedUserRotation = this[KEY_SAVED_USER_ROTATION],
        )

    private companion object {
        val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val KEY_KEEP_LIST_SEEDED = booleanPreferencesKey("keep_list_seeded")

        val KEY_OVERLAY_X_DP = floatPreferencesKey("overlay_x_dp")
        val KEY_OVERLAY_Y_DP = floatPreferencesKey("overlay_y_dp")
        val KEY_OVERLAY_SCALE = floatPreferencesKey("overlay_scale")
        val KEY_OVERLAY_ALPHA = floatPreferencesKey("overlay_alpha")
        val KEY_OVERLAY_COLLAPSED = booleanPreferencesKey("overlay_collapsed")

        val KEY_LAST_BOOST_BEFORE_MB = longPreferencesKey("last_boost_before_mb")
        val KEY_LAST_BOOST_AFTER_MB = longPreferencesKey("last_boost_after_mb")
        val KEY_LAST_BOOST_TOTAL_MB = longPreferencesKey("last_boost_total_mb")
        val KEY_LAST_BOOST_FREED_MB = longPreferencesKey("last_boost_freed_mb")
        val KEY_LAST_BOOST_AT_MS = longPreferencesKey("last_boost_at_ms")

        val KEY_SESSION_ACTIVE = booleanPreferencesKey("session_active")
        val KEY_SESSION_PACKAGE = stringPreferencesKey("session_package")
        val KEY_SESSION_STARTED_AT = longPreferencesKey("session_started_at")
        val KEY_SESSION_MEMORY_FREED_MB = longPreferencesKey("session_memory_freed_mb")
        val KEY_SESSION_START_BATTERY = intPreferencesKey("session_start_battery")

        val KEY_DND_MODIFIED = booleanPreferencesKey("dnd_modified")
        val KEY_SAVED_DND_FILTER = intPreferencesKey("saved_dnd_filter")

        val KEY_BRIGHTNESS_MODIFIED = booleanPreferencesKey("brightness_modified")
        val KEY_SAVED_BRIGHTNESS_MODE = intPreferencesKey("saved_brightness_mode")
        val KEY_SAVED_BRIGHTNESS_VALUE = intPreferencesKey("saved_brightness_value")

        val KEY_ROTATION_MODIFIED = booleanPreferencesKey("rotation_modified")
        val KEY_SAVED_ACCEL_ROTATION = intPreferencesKey("saved_accel_rotation")
        val KEY_SAVED_USER_ROTATION = intPreferencesKey("saved_user_rotation")

        val KEY_SHIZUKU_MODE_ENABLED = booleanPreferencesKey("shizuku_mode_enabled")
        val KEY_ANALYTICS_ENABLED = booleanPreferencesKey("analytics_enabled")
        val KEY_INITIAL_GAMES_SCANNED = booleanPreferencesKey("initial_games_scanned")
    }
}
