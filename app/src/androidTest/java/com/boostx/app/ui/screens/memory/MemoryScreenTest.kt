package com.boostx.app.ui.screens.memory

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.CleanupMode
import com.boostx.app.domain.model.CleanupResult
import com.boostx.app.domain.model.CleanupTrigger
import com.boostx.app.domain.model.MemorySnapshot
import com.boostx.app.domain.model.ShizukuAvailability
import com.boostx.app.ui.theme.BoostXTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MemoryScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun memoryScreen_displaysStatusFootprintPressureEmptyStatesAndNoUndoOnResult() {
        val beforeSnap = MemorySnapshot.fromMb(8192L, 2000L, ownFootprintMb = 48L)
        val afterSnap = MemorySnapshot.fromMb(8192L, 3434L, ownFootprintMb = 48L)

        composeRule.setContent {
            BoostXTheme(reduceMotionOverride = true) {
                MemoryScreen(
                    uiState = MemoryUiState(
                        snapshot = afterSnap,
                        selectedAggressiveness = CleanupAggressiveness.STRONG,
                        usageAccessGranted = false,
                        protectedAppsCount = 6,
                        lastCleanupResult = CleanupResult(
                            before = beforeSnap,
                            after = afterSnap,
                            availableBeforeMb = 2000L,
                            availableAfterMb = 3434L,
                            freedMb = 1434L,
                            killedCount = 12,
                            durationMs = 2700L,
                            mode = CleanupMode.NORMAL,
                            requestedAggressiveness = CleanupAggressiveness.STRONG,
                            effectiveAggressiveness = CleanupAggressiveness.STRONG,
                            trigger = CleanupTrigger.MANUAL,
                            verdict = "Freed 1.4 GB across 12 background apps.",
                        ),
                    ),
                    isRouteActive = true,
                    onSetScreenVisible = {},
                    onBackClick = {},
                    onCleanNowClick = {},
                    onSelectAggressiveness = {},
                    onOpenKeepRunning = {},
                    onOpenUsageAccessSettings = {},
                )
            }
        }

        composeRule.onNodeWithText("Comfortable").assertIsDisplayed()
        composeRule.onNodeWithText("BoostX uses 48 MB").assertIsDisplayed()
        composeRule.onNodeWithText("Clean memory now").assertIsDisplayed()
        composeRule.onNodeWithText("Freed 1.4 GB").assertIsDisplayed()
        composeRule.onNodeWithText("Closed 12 apps").assertIsDisplayed()
        composeRule.onNodeWithText("Apps will reopen when you need them.").assertIsDisplayed()
        composeRule.onNodeWithText("Undo").assertDoesNotExist()
        composeRule.onNodeWithText("6 apps are protected").assertIsDisplayed()
        composeRule.onNodeWithText("Turn on Shizuku mode to see which apps use the most memory")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Set up").assertIsDisplayed()
        composeRule.onNodeWithText("No cleanups yet. Run your first one above.").assertIsDisplayed()
    }

    @Test
    fun memoryScreen_showsShizukuReadyTopMemoryUsersAndCloseAction() {
        var closedPkg: String? = null
        val snap = MemorySnapshot.fromMb(8192L, 3000L, ownFootprintMb = 44L)

        composeRule.setContent {
            BoostXTheme(reduceMotionOverride = true) {
                MemoryScreen(
                    uiState = MemoryUiState(
                        snapshot = snap,
                        shizukuModeEnabled = true,
                        shizukuAvailability = ShizukuAvailability.READY,
                        topMemoryUsers = listOf(
                            TopMemoryUserUiItem(
                                packageName = "com.zhiliaoapp.musically",
                                appName = "TikTok",
                                memoryMb = 305L,
                            ),
                        ),
                    ),
                    isRouteActive = true,
                    onSetScreenVisible = {},
                    onBackClick = {},
                    onCleanNowClick = {},
                    onSelectAggressiveness = {},
                    onOpenKeepRunning = {},
                    onOpenUsageAccessSettings = {},
                    onCloseTopMemoryUser = { closedPkg = it },
                )
            }
        }

        composeRule.onNodeWithText("Top memory users").assertIsDisplayed()
        composeRule.onNodeWithText("Shizuku").assertIsDisplayed()
        composeRule.onNodeWithText("TikTok").assertIsDisplayed()
        composeRule.onNodeWithText("305 MB · Shizuku").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Close TikTok")
            .assertIsDisplayed()
            .performClick()

        assertEquals("com.zhiliaoapp.musically", closedPkg)
    }
}
