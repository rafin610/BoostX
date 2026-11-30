package com.boostx.app.ui.screens.onboarding

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boostx.app.domain.analytics.AnalyticsTracker
import com.boostx.app.domain.repository.AppPreferencesRepository
import com.boostx.app.util.BoostXPermission
import com.boostx.app.util.PermissionUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.EnumMap
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appPreferencesRepository: AppPreferencesRepository,
    private val analyticsTracker: AnalyticsTracker,
) : ViewModel() {

    private val skippedPermissions = MutableStateFlow<Set<BoostXPermission>>(emptySet())
    private val systemPermissionRevision = MutableStateFlow(0)
    private val lastKnownGranted = EnumMap<BoostXPermission, Boolean>(BoostXPermission::class.java).apply {
        for (permission in BoostXPermission.entries) {
            put(permission, PermissionUtils.isGranted(context, permission))
        }
    }

    val onboardingCompleted: StateFlow<Boolean?> = appPreferencesRepository
        .observeOnboardingCompleted()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = null,
        )

    val uiState: StateFlow<OnboardingUiState> = combine(
        skippedPermissions,
        systemPermissionRevision,
    ) { skipped, _ ->
        buildUiState(skipped)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = buildUiState(emptySet()),
    )

    fun refreshPermissions() {
        for (permission in BoostXPermission.entries) {
            val nowGranted = PermissionUtils.isGranted(context, permission)
            val prevGranted = lastKnownGranted[permission]
            if (prevGranted != nowGranted) {
                lastKnownGranted[permission] = nowGranted
                analyticsTracker.logPermissionResult(
                    permissionName = permission.name.lowercase(),
                    granted = nowGranted,
                    surface = "onboarding_checklist",
                )
            }
        }
        systemPermissionRevision.update { it + 1 }
    }

    fun onAllowClicked(permission: BoostXPermission) {
        skippedPermissions.update { it - permission }
        analyticsTracker.logFeatureUsed("permission_settings_opened", permission.name.lowercase())
        PermissionUtils.openSystemSettings(context, permission)
    }

    fun onNotificationsPromptFinished() {
        val granted = PermissionUtils.isGranted(context, BoostXPermission.NOTIFICATIONS)
        lastKnownGranted[BoostXPermission.NOTIFICATIONS] = granted
        analyticsTracker.logPermissionResult(
            permissionName = BoostXPermission.NOTIFICATIONS.name.lowercase(),
            granted = granted,
            surface = "onboarding_prompt",
        )
        skippedPermissions.update { current ->
            if (granted) {
                current - BoostXPermission.NOTIFICATIONS
            } else {
                current + BoostXPermission.NOTIFICATIONS
            }
        }
        refreshPermissions()
    }

    fun skipPermission(permission: BoostXPermission) {
        if (permission !in skippedPermissions.value) {
            analyticsTracker.logPermissionResult(
                permissionName = permission.name.lowercase(),
                granted = false,
                surface = "onboarding_skip",
            )
        }
        skippedPermissions.update { it + permission }
    }

    fun clearSkippedPermission(permission: BoostXPermission) {
        skippedPermissions.update { it - permission }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            val wasCompleted = onboardingCompleted.value == true
            appPreferencesRepository.setOnboardingCompleted(true)
            if (!wasCompleted) {
                analyticsTracker.logFeatureUsed("onboarding_completed")
            }
        }
    }

    fun logScreenView(screenName: String, screenClass: String) {
        analyticsTracker.logScreenView(screenName = screenName, screenClass = screenClass)
    }

    private fun buildUiState(skipped: Set<BoostXPermission>): OnboardingUiState {
        val batteryUnrestricted = PermissionUtils.isBatteryUnrestricted(context)
        val items = listOf(
            buildItem(
                permission = BoostXPermission.OVERLAY,
                title = "Display over other apps",
                reason = "Shows your live RAM, battery, temperature, and ping pill on top of games.",
                impactIfSkipped = "Floating stats is disabled. Other profile settings still work.",
                skipped = skipped,
            ),
            buildItem(
                permission = BoostXPermission.USAGE_ACCESS,
                title = "Usage access",
                reason = "Detects when your game leaves the screen to restore settings and reads per-game storage.",
                impactIfSkipped = "Auto-stop and storage sizes are paused; tap Stop session manually when done.",
                skipped = skipped,
            ),
            buildItem(
                permission = BoostXPermission.DND_ACCESS,
                title = "Do not disturb access",
                reason = "Silences calls and notifications during matches and restores your previous mode afterwards.",
                impactIfSkipped = "Do not disturb stays off during play.",
                skipped = skipped,
            ),
            buildItem(
                permission = BoostXPermission.WRITE_SETTINGS,
                title = "Modify system settings",
                reason = "Locks screen brightness and rotation for your session and restores originals afterwards.",
                impactIfSkipped = "Brightness and rotation lock stay off. Keep screen on still works.",
                skipped = skipped,
            ),
            buildItem(
                permission = BoostXPermission.NOTIFICATIONS,
                title = "Notifications",
                reason = "Posts active session controls, overheat/low-battery alerts, and your session summary.",
                impactIfSkipped = "Notification alerts are off; warnings still appear inside the floating overlay.",
                skipped = skipped,
            ),
            run {
                val manifestGranted = PermissionUtils.isGranted(
                    context,
                    BoostXPermission.FOREGROUND_SERVICE,
                )
                val effective = manifestGranted && batteryUnrestricted
                OnboardingPermissionItem(
                    permission = BoostXPermission.FOREGROUND_SERVICE,
                    title = "Foreground service",
                    reason = "Keeps active session tracking, overlay updates, and capture reliable while playing. Tap Allow to review battery restrictions.",
                    impactIfSkipped = if (manifestGranted) {
                        "Core service permission is active; standard battery optimization may pause tracking on long sessions."
                    } else {
                        "Foreground session tracking is unavailable."
                    },
                    isGranted = manifestGranted,
                    isEffectiveGranted = effective,
                    statusBadge = when {
                        effective -> "Unrestricted"
                        manifestGranted -> "Core active"
                        else -> null
                    },
                    isSkipped = !effective && (BoostXPermission.FOREGROUND_SERVICE in skipped),
                )
            },
        )
        return OnboardingUiState(
            permissions = items,
            batteryUnrestricted = batteryUnrestricted,
        )
    }

    private fun buildItem(
        permission: BoostXPermission,
        title: String,
        reason: String,
        impactIfSkipped: String,
        skipped: Set<BoostXPermission>,
    ): OnboardingPermissionItem {
        val granted = PermissionUtils.isGranted(context, permission)
        return OnboardingPermissionItem(
            permission = permission,
            title = title,
            reason = reason,
            impactIfSkipped = impactIfSkipped,
            isGranted = granted,
            isEffectiveGranted = granted,
            isSkipped = !granted && (permission in skipped),
        )
    }
}
