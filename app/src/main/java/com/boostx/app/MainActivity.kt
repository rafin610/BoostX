package com.boostx.app

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.boostx.app.domain.analytics.AnalyticsTracker
import com.boostx.app.domain.repository.AppPreferencesRepository
import com.boostx.app.ui.navigation.BoostXNavHost
import com.boostx.app.ui.theme.BoostXTheme
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var analyticsTracker: AnalyticsTracker

    @Inject
    lateinit var appPreferencesRepository: AppPreferencesRepository

    private lateinit var appUpdateManager: AppUpdateManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appUpdateManager = AppUpdateManagerFactory.create(this)
        if (savedInstanceState == null) {
            lifecycleScope.launch {
                val analyticsEnabled = runCatching {
                    appPreferencesRepository.isAnalyticsEnabled()
                }.getOrDefault(true)
                analyticsTracker.setAnalyticsEnabled(analyticsEnabled)
                val onboardingDone = runCatching {
                    appPreferencesRepository.observeOnboardingCompleted().first()
                }.getOrDefault(false)
                analyticsTracker.logAppOpen(isFirstLaunch = !onboardingDone)
            }
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        setContent {
            BoostXTheme {
                BoostXNavHost()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        appUpdateManager.appUpdateInfo
            .addOnSuccessListener { updateInfo ->
                val immediateOptions = AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
                when {
                    updateInfo.updateAvailability() ==
                        UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> {
                        appUpdateManager.startUpdateFlowForResult(
                            updateInfo,
                            this,
                            immediateOptions,
                            UPDATE_REQUEST_CODE,
                        )
                    }
                    updateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                        updateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) -> {
                        appUpdateManager.startUpdateFlowForResult(
                            updateInfo,
                            this,
                            immediateOptions,
                            UPDATE_REQUEST_CODE,
                        )
                    }
                }
            }
            // Sideload/debug builds and devices without Play Store simply skip this flow.
            .addOnFailureListener { }
    }

    private companion object {
        const val UPDATE_REQUEST_CODE = 2401
    }
}
