package com.boostx.app.ui.screens.profiles

import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.CleanupMode
import com.boostx.app.domain.model.CleanupRun
import com.boostx.app.domain.model.CleanupTrigger
import com.boostx.app.domain.model.Profile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfilesUiStateTest {

    @Test
    fun hasUnsavedChanges_reflectsDraftVsSavedDiffIncludingAggressiveness() {
        val default = Profile.createDefault()
        val cleanState = ProfilesUiState(
            savedProfile = default,
            draftProfile = default,
        )
        assertFalse(cleanState.hasUnsavedChanges)

        val editedDndState = cleanState.copy(
            draftProfile = default.copy(dnd = false),
        )
        assertTrue(editedDndState.hasUnsavedChanges)

        val editedAggressivenessState = cleanState.copy(
            draftProfile = default.copy(cleanupAggressiveness = CleanupAggressiveness.STRONG),
        )
        assertTrue(editedAggressivenessState.hasUnsavedChanges)
    }

    @Test
    fun uiState_retainsLatestCleanupRunAndProtectedCount() {
        val run = CleanupRun(
            id = 42L,
            startedAt = 1_700_000_000_000L,
            availableBeforeMb = 2000L,
            availableAfterMb = 2640L,
            freedMb = 640L,
            killedCount = 5,
            durationMs = 2600L,
            mode = CleanupMode.NORMAL,
            aggressiveness = CleanupAggressiveness.BALANCED,
            trigger = CleanupTrigger.MANUAL,
        )
        val state = ProfilesUiState(
            latestCleanupRun = run,
            protectedAppsCount = 6,
        )

        assertEquals(640L, state.latestCleanupRun?.freedMb)
        assertEquals(5, state.latestCleanupRun?.killedCount)
        assertEquals(6, state.protectedAppsCount)
    }

    @Test
    fun pingHostOption_mapsKnownAndCustomHostsCorrectly() {
        val default = Profile.createDefault()

        assertEquals(
            PingHostOption.GOOGLE,
            ProfilesUiState(draftProfile = default.copy(pingHost = Profile.DEFAULT_PING_HOST))
                .pingHostOption,
        )
        assertEquals(
            PingHostOption.CLOUDFLARE,
            ProfilesUiState(draftProfile = default.copy(pingHost = Profile.CLOUDFLARE_PING_HOST))
                .pingHostOption,
        )
        assertEquals(
            PingHostOption.CUSTOM,
            ProfilesUiState(draftProfile = default.copy(pingHost = "9.9.9.9"))
                .pingHostOption,
        )
        assertEquals(
            PingHostOption.CUSTOM,
            ProfilesUiState(
                draftProfile = default.copy(pingHost = Profile.DEFAULT_PING_HOST),
                customHostMode = true,
            ).pingHostOption,
        )
    }
}
