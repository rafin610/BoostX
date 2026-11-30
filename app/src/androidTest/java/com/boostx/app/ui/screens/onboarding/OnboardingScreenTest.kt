package com.boostx.app.ui.screens.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.boostx.app.ui.theme.BoostXTheme
import com.boostx.app.util.BoostXPermission
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OnboardingScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun onboarding_stepsThroughThreeExplainersAndAllowsSkippingIndividualPermissions() {
        var skippedSet by mutableStateOf(emptySet<BoostXPermission>())
        var completed = false

        fun buildState(): OnboardingUiState = OnboardingUiState(
            permissions = listOf(
                OnboardingPermissionItem(
                    permission = BoostXPermission.OVERLAY,
                    title = "Display over other apps",
                    reason = "Shows floating stats on top of games.",
                    impactIfSkipped = "Floating stats is disabled. Other profile settings still work.",
                    isGranted = false,
                    isSkipped = BoostXPermission.OVERLAY in skippedSet,
                ),
                OnboardingPermissionItem(
                    permission = BoostXPermission.USAGE_ACCESS,
                    title = "Usage access",
                    reason = "Detects game exit to restore settings.",
                    impactIfSkipped = "Auto-stop and storage sizes are paused.",
                    isGranted = false,
                    isSkipped = BoostXPermission.USAGE_ACCESS in skippedSet,
                ),
                OnboardingPermissionItem(
                    permission = BoostXPermission.DND_ACCESS,
                    title = "Do not disturb access",
                    reason = "Silences notifications while playing.",
                    impactIfSkipped = "Do not disturb stays off during play.",
                    isGranted = false,
                    isSkipped = BoostXPermission.DND_ACCESS in skippedSet,
                ),
                OnboardingPermissionItem(
                    permission = BoostXPermission.WRITE_SETTINGS,
                    title = "Modify system settings",
                    reason = "Locks brightness and rotation during play.",
                    impactIfSkipped = "Brightness and rotation lock stay off.",
                    isGranted = false,
                    isSkipped = BoostXPermission.WRITE_SETTINGS in skippedSet,
                ),
                OnboardingPermissionItem(
                    permission = BoostXPermission.NOTIFICATIONS,
                    title = "Notifications",
                    reason = "Posts thermal alerts and post-game summaries.",
                    impactIfSkipped = "Notification alerts are off.",
                    isGranted = false,
                    isSkipped = BoostXPermission.NOTIFICATIONS in skippedSet,
                ),
                OnboardingPermissionItem(
                    permission = BoostXPermission.FOREGROUND_SERVICE,
                    title = "Foreground service",
                    reason = "Keeps session tracking reliable during play.",
                    impactIfSkipped = "Standard battery optimization rules apply.",
                    isGranted = true,
                    isEffectiveGranted = false,
                    statusBadge = "Core active",
                    isSkipped = BoostXPermission.FOREGROUND_SERVICE in skippedSet,
                ),
            ),
        )

        composeRule.setContent {
            BoostXTheme(reduceMotionOverride = true) {
                OnboardingScreen(
                    uiState = buildState(),
                    initialPage = 0,
                    onRefreshPermissions = {},
                    onAllowPermission = {},
                    onSkipPermission = { skippedSet = skippedSet + it },
                    onComplete = { completed = true },
                )
            }
        }

        // Screen 1 -> Screen 2 -> Screen 3 -> Permissions checklist
        composeRule.onNodeWithText("Play without distractions").assertIsDisplayed()
        composeRule.onNodeWithText("Next").performClick()

        composeRule.onNodeWithText("Rules tailored to each game").assertIsDisplayed()
        composeRule.onNodeWithText("Next").performClick()

        composeRule.onNodeWithText("Always restores your settings").assertIsDisplayed()
        composeRule.onNodeWithText("Next").performClick()

        composeRule.onNodeWithText("Choose your permissions").assertIsDisplayed()
        composeRule.onNodeWithText("Display over other apps").assertIsDisplayed()

        // Skip Overlay -> disables only Floating stats and reveals inline Turn on in settings prompt
        composeRule.onNodeWithContentDescription("Skip Display over other apps").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Turn on in settings").assertIsDisplayed()

        // Verify bottom permission card is present in LazyColumn
        composeRule.onNode(
            hasScrollAction().and(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)),
        ).performScrollToNode(hasText("Foreground service"))
        composeRule.onNodeWithText("Foreground service").assertIsDisplayed()

        composeRule.onNodeWithText("Continue to BoostX").performClick()
        assertTrue(completed)
    }
}
