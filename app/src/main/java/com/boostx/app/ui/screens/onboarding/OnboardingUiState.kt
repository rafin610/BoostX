package com.boostx.app.ui.screens.onboarding

import androidx.compose.runtime.Immutable
import com.boostx.app.util.BoostXPermission

@Immutable
data class OnboardingPermissionItem(
    val permission: BoostXPermission,
    val title: String,
    val reason: String,
    val impactIfSkipped: String,
    val isGranted: Boolean,
    val isEffectiveGranted: Boolean = isGranted,
    val statusBadge: String? = null,
    val isSkipped: Boolean = false,
)

@Immutable
data class OnboardingUiState(
    val permissions: List<OnboardingPermissionItem> = emptyList(),
    val batteryUnrestricted: Boolean = false,
) {
    val grantedCount: Int
        get() = permissions.count { it.isEffectiveGranted }

    val totalCount: Int
        get() = permissions.size
}
