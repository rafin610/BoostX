package com.boostx.app.domain.analytics

import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.CleanupMode
import com.boostx.app.domain.model.CleanupResult
import com.boostx.app.domain.model.CleanupTrigger
import com.boostx.app.domain.model.ShizukuAvailability

/**
 * Privacy-safe analytics abstraction.
 * Never collects account identifiers, device IDs, or third-party installed app package names.
 */
interface AnalyticsTracker {
    fun setAnalyticsEnabled(enabled: Boolean)
    fun logAppOpen(isFirstLaunch: Boolean)
    fun logScreenView(screenName: String, screenClass: String)
    fun logCleanupStarted(
        trigger: CleanupTrigger,
        aggressiveness: CleanupAggressiveness,
        mode: CleanupMode,
    )
    fun logCleanupCompleted(result: CleanupResult)
    fun logCleanupFailed(
        trigger: CleanupTrigger,
        aggressiveness: CleanupAggressiveness,
        mode: CleanupMode,
        reason: String,
    )
    fun logFeatureUsed(featureName: String, detail: String? = null)
    fun logPermissionResult(permissionName: String, granted: Boolean, surface: String)
    fun logAdvancedModeEnabled(availability: ShizukuAvailability)
    fun logBoostStarted(
        profileType: String,
        dndEnabled: Boolean,
        freeMemoryEnabled: Boolean,
        floatingStatsEnabled: Boolean,
    )
    fun logGameLaunchResult(launched: Boolean, profileType: String)
    fun logSessionStarted(
        profileType: String,
        usageAccessAvailable: Boolean,
        floatingStatsEnabled: Boolean,
    )
    fun logSessionStopped(
        durationSec: Long,
        batteryDropPercent: Int,
        memoryFreedMb: Long,
        peakTempC: Float,
        stopReason: String,
    )
    fun logNonFatalError(component: String, errorType: String)
}

object NoOpAnalyticsTracker : AnalyticsTracker {
    override fun setAnalyticsEnabled(enabled: Boolean) = Unit
    override fun logAppOpen(isFirstLaunch: Boolean) = Unit
    override fun logScreenView(screenName: String, screenClass: String) = Unit
    override fun logCleanupStarted(
        trigger: CleanupTrigger,
        aggressiveness: CleanupAggressiveness,
        mode: CleanupMode,
    ) = Unit
    override fun logCleanupCompleted(result: CleanupResult) = Unit
    override fun logCleanupFailed(
        trigger: CleanupTrigger,
        aggressiveness: CleanupAggressiveness,
        mode: CleanupMode,
        reason: String,
    ) = Unit
    override fun logFeatureUsed(featureName: String, detail: String?) = Unit
    override fun logPermissionResult(permissionName: String, granted: Boolean, surface: String) = Unit
    override fun logAdvancedModeEnabled(availability: ShizukuAvailability) = Unit
    override fun logBoostStarted(
        profileType: String,
        dndEnabled: Boolean,
        freeMemoryEnabled: Boolean,
        floatingStatsEnabled: Boolean,
    ) = Unit
    override fun logGameLaunchResult(launched: Boolean, profileType: String) = Unit
    override fun logSessionStarted(
        profileType: String,
        usageAccessAvailable: Boolean,
        floatingStatsEnabled: Boolean,
    ) = Unit
    override fun logSessionStopped(
        durationSec: Long,
        batteryDropPercent: Int,
        memoryFreedMb: Long,
        peakTempC: Float,
        stopReason: String,
    ) = Unit
    override fun logNonFatalError(component: String, errorType: String) = Unit
}
