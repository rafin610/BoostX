package com.boostx.app.data.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Centralized, privacy-safe analytics events. No account IDs, email addresses,
 * or device identifiers are sent by BoostX.
 */
@Singleton
class FirebaseAnalyticsTracker @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val analytics = FirebaseAnalytics.getInstance(context)

    fun logAppInitialized() {
        analytics.logEvent("boostx_app_initialized", null)
    }

    fun logBoostStarted(gamePackage: String) {
        analytics.logEvent("boost_started", Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_ID, gamePackage)
        })
    }

    fun logGameLaunchResult(gamePackage: String, launched: Boolean) {
        analytics.logEvent("game_launch", Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_ID, gamePackage)
            putString("result", if (launched) "success" else "failed")
        })
    }

    fun logSessionStopped(gamePackage: String) {
        analytics.logEvent("game_session_stopped", Bundle().apply {
            putString(FirebaseAnalytics.Param.ITEM_ID, gamePackage)
        })
    }
}
