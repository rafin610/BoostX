package com.boostx.app.data.analytics

import android.content.Context
import android.os.Bundle
import com.boostx.app.domain.analytics.AnalyticsTracker
import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.CleanupMode
import com.boostx.app.domain.model.CleanupResult
import com.boostx.app.domain.model.CleanupTrigger
import com.boostx.app.domain.model.ShizukuAvailability
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.FirebaseAnalytics.ConsentStatus
import com.google.firebase.analytics.FirebaseAnalytics.ConsentType
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.EnumMap
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Centralized, privacy-safe Firebase Analytics integration.
 * - Never logs account IDs, emails, device identifiers, or installed third-party package names.
 * - Respects user consent via [setAnalyticsEnabled] and disables all advertising consent flags.
 */
@Singleton
class FirebaseAnalyticsTracker @Inject constructor(
    @ApplicationContext context: Context,
) : AnalyticsTracker {

    private val analytics: FirebaseAnalytics? = runCatching {
        FirebaseAnalytics.getInstance(context)
    }.getOrNull()

    @Volatile
    private var collectionEnabled: Boolean = true

    init {
        applyConsent(enabled = true)
    }

    override fun setAnalyticsEnabled(enabled: Boolean) {
        collectionEnabled = enabled
        applyConsent(enabled)
        runCatching {
            analytics?.setAnalyticsCollectionEnabled(enabled)
        }
    }

    override fun logAppOpen(isFirstLaunch: Boolean) {
        logSafe(FirebaseAnalytics.Event.APP_OPEN) {
            putString("first_launch", if (isFirstLaunch) "true" else "false")
        }
    }

    override fun logScreenView(screenName: String, screenClass: String) {
        val cleanName = sanitizeParam(screenName)
        if (cleanName.isEmpty()) return
        logSafe(FirebaseAnalytics.Event.SCREEN_VIEW) {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, cleanName)
            putString(FirebaseAnalytics.Param.SCREEN_CLASS, sanitizeParam(screenClass))
        }
    }

    override fun logCleanupStarted(
        trigger: CleanupTrigger,
        aggressiveness: CleanupAggressiveness,
        mode: CleanupMode,
    ) {
        logSafe("cleanup_started") {
            putString("trigger", trigger.name.lowercase(Locale.US))
            putString("aggressiveness", aggressiveness.name.lowercase(Locale.US))
            putString("mode", mode.name.lowercase(Locale.US))
        }
    }

    override fun logCleanupCompleted(result: CleanupResult) {
        logSafe("cleanup_completed") {
            putString("trigger", result.trigger.name.lowercase(Locale.US))
            putString(
                "requested_aggressiveness",
                result.requestedAggressiveness.name.lowercase(Locale.US),
            )
            putString(
                "effective_aggressiveness",
                result.effectiveAggressiveness.name.lowercase(Locale.US),
            )
            putString("mode", result.mode.name.lowercase(Locale.US))
            putLong("freed_mb", result.freedMb)
            putLong("killed_count", result.killedCount.toLong())
            putLong("duration_ms", result.durationMs)
            putString("usage_access", if (result.usageAccessMissingFallback) "missing" else "available")
        }
    }

    override fun logCleanupFailed(
        trigger: CleanupTrigger,
        aggressiveness: CleanupAggressiveness,
        mode: CleanupMode,
        reason: String,
    ) {
        logSafe("cleanup_failed") {
            putString("trigger", trigger.name.lowercase(Locale.US))
            putString("aggressiveness", aggressiveness.name.lowercase(Locale.US))
            putString("mode", mode.name.lowercase(Locale.US))
            putString("reason", sanitizeParam(reason))
        }
    }

    override fun logFeatureUsed(featureName: String, detail: String?) {
        val cleanFeature = sanitizeParam(featureName)
        if (cleanFeature.isEmpty()) return
        logSafe("feature_used") {
            putString("feature_name", cleanFeature)
            if (!detail.isNullOrBlank()) {
                putString("detail", sanitizeParam(detail))
            }
        }
    }

    override fun logPermissionResult(permissionName: String, granted: Boolean, surface: String) {
        val eventName = if (granted) "permission_granted" else "permission_denied"
        logSafe(eventName) {
            putString("permission", sanitizeParam(permissionName))
            putString("surface", sanitizeParam(surface))
        }
    }

    override fun logAdvancedModeEnabled(availability: ShizukuAvailability) {
        logSafe("advanced_mode_enabled") {
            putString("mode", "shizuku")
            putString("availability", availability.name.lowercase(Locale.US))
        }
    }

    override fun logBoostStarted(
        profileType: String,
        dndEnabled: Boolean,
        freeMemoryEnabled: Boolean,
        floatingStatsEnabled: Boolean,
    ) {
        logSafe("boost_started") {
            putString("profile_type", sanitizeParam(profileType))
            putString("dnd_enabled", dndEnabled.toString())
            putString("free_memory", freeMemoryEnabled.toString())
            putString("floating_stats", floatingStatsEnabled.toString())
        }
    }

    override fun logGameLaunchResult(launched: Boolean, profileType: String) {
        logSafe("game_launch") {
            putString("result", if (launched) "success" else "failed")
            putString("profile_type", sanitizeParam(profileType))
        }
    }

    override fun logSessionStarted(
        profileType: String,
        usageAccessAvailable: Boolean,
        floatingStatsEnabled: Boolean,
    ) {
        logSafe("game_session_started") {
            putString("profile_type", sanitizeParam(profileType))
            putString("usage_access", usageAccessAvailable.toString())
            putString("floating_stats", floatingStatsEnabled.toString())
        }
    }

    override fun logSessionStopped(
        durationSec: Long,
        batteryDropPercent: Int,
        memoryFreedMb: Long,
        peakTempC: Float,
        stopReason: String,
    ) {
        logSafe("game_session_stopped") {
            putLong("duration_sec", durationSec.coerceAtLeast(0L))
            putLong("battery_drop_pct", batteryDropPercent.coerceAtLeast(0).toLong())
            putLong("memory_freed_mb", memoryFreedMb)
            putDouble("peak_temp_c", peakTempC.toDouble())
            putString("stop_reason", sanitizeParam(stopReason))
        }
    }

    override fun logNonFatalError(component: String, errorType: String) {
        logSafe("non_fatal_error") {
            putString("component", sanitizeParam(component))
            putString("error_type", sanitizeParam(errorType))
        }
    }

    private fun applyConsent(enabled: Boolean) {
        runCatching {
            val consent = EnumMap<ConsentType, ConsentStatus>(ConsentType::class.java).apply {
                put(ConsentType.AD_STORAGE, ConsentStatus.DENIED)
                put(ConsentType.AD_USER_DATA, ConsentStatus.DENIED)
                put(ConsentType.AD_PERSONALIZATION, ConsentStatus.DENIED)
                put(
                    ConsentType.ANALYTICS_STORAGE,
                    if (enabled) ConsentStatus.GRANTED else ConsentStatus.DENIED,
                )
            }
            analytics?.setConsent(consent)
        }
    }

    private inline fun logSafe(eventName: String, buildParams: Bundle.() -> Unit = {}) {
        if (!collectionEnabled) return
        val instance = analytics ?: return
        runCatching {
            val bundle = Bundle().apply(buildParams)
            instance.logEvent(eventName, bundle)
        }
    }

    private fun sanitizeParam(raw: String): String =
        raw.trim()
            .lowercase(Locale.US)
            .replace(Regex("[^a-z0-9_.-]"), "_")
            .take(MAX_PARAM_LENGTH)

    private companion object {
        const val MAX_PARAM_LENGTH = 80
    }
}
