package com.boostx.app.ui.screens.profiles

import androidx.compose.runtime.Immutable
import com.boostx.app.domain.model.CleanupRun
import com.boostx.app.domain.model.ConnectionTestResult
import com.boostx.app.domain.model.Game
import com.boostx.app.domain.model.OverlayConfig
import com.boostx.app.domain.model.Profile

enum class PingHostOption {
    GOOGLE,
    CLOUDFLARE,
    CUSTOM,
}

sealed interface ConnectionCheckState {
    data object Idle : ConnectionCheckState
    data class Testing(val host: String) : ConnectionCheckState
    data class Completed(val result: ConnectionTestResult) : ConnectionCheckState
}

sealed interface PendingLeaveAction {
    data class SelectProfile(val profileId: Long) : PendingLeaveAction
    data class NavigateToRoute(val route: String) : PendingLeaveAction
    data object NavigateBack : PendingLeaveAction
}

@Immutable
data class ProfilesUiState(
    val profiles: List<Profile> = listOf(Profile.createDefault()),
    val selectedProfileId: Long = Profile.DEFAULT_ID,
    val savedProfile: Profile = Profile.createDefault(),
    val draftProfile: Profile = Profile.createDefault(),
    val customHostMode: Boolean = false,
    val gamesWithoutCustomProfile: List<Game> = emptyList(),
    val latestCleanupRun: CleanupRun? = null,
    val protectedAppsCount: Int = 0,
    val overlayConfig: OverlayConfig = OverlayConfig(),
    val connectionCheck: ConnectionCheckState = ConnectionCheckState.Idle,
    val showAddCustomProfileSheet: Boolean = false,
    val pendingLeaveAction: PendingLeaveAction? = null,
    val dndGranted: Boolean = true,
    val writeSettingsGranted: Boolean = true,
    val overlayGranted: Boolean = true,
    val notificationsGranted: Boolean = true,
    val usageAccessGranted: Boolean = true,
) {
    val hasUnsavedChanges: Boolean
        get() = draftProfile != savedProfile

    val pingHostOption: PingHostOption
        get() = when {
            customHostMode -> PingHostOption.CUSTOM
            draftProfile.pingHost == Profile.DEFAULT_PING_HOST -> PingHostOption.GOOGLE
            draftProfile.pingHost == Profile.CLOUDFLARE_PING_HOST -> PingHostOption.CLOUDFLARE
            else -> PingHostOption.CUSTOM
        }
}
