package com.boostx.app.ui.screens.memory

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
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
        composeRule.onNode(hasScrollAction())
            .performScrollToNode(hasText("6 apps are protected"))
        composeRule.onNodeWithText("6 apps are protected").assertIsDisplayed()
        composeRule.onNode(hasScrollAction())
            .performScrollToNode(hasText("Turn on Shizuku mode to see which apps use the most memory"))
        composeRule.onNodeWithText("Turn on Shizuku mode to see which apps use the most memory")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Set up").assertIsDisplayed()
        composeRule.onNode(hasScrollAction())
            .performScrollToNode(hasText("No cleanups yet. Run your first one above."))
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

        composeRule.onNode(hasScrollAction())
            .performScrollToNode(hasText("TikTok"))
        composeRule.onNodeWithText("Top memory users").assertIsDisplayed()
        composeRule.onNodeWithText("Shizuku").assertIsDisplayed()
        composeRule.onNodeWithText("TikTok").assertIsDisplayed()
        composeRule.onNodeWithText("305 MB · Shizuku").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Close TikTok")
            .assertIsDisplayed()
            .performClick()

        assertEquals("com.zhiliaoapp.musically", closedPkg)
    }

    @Test
    fun memoryScreen_displaysAndroid14RestrictedResultAndShizukuFreeRecentApps() {
        val beforeSnap = MemorySnapshot.fromMb(8192L, 3100L, ownFootprintMb = 42L)
        val afterSnap = MemorySnapshot.fromMb(8192L, 3100L, ownFootprintMb = 42L)
        var openedAppPkg: String? = null
        var toggledPkg: Pair<String, Boolean>? = null

        composeRule.setContent {
            BoostXTheme(reduceMotionOverride = true) {
                MemoryScreen(
                    uiState = MemoryUiState(
                        snapshot = afterSnap,
                        usageAccessGranted = true,
                        lastCleanupResult = CleanupResult(
                            before = beforeSnap,
                            after = afterSnap,
                            availableBeforeMb = 3100L,
                            availableAfterMb = 3100L,
                            freedMb = 0L,
                            killedCount = 0,
                            durationMs = 2600L,
                            mode = CleanupMode.NORMAL,
                            requestedAggressiveness = CleanupAggressiveness.BALANCED,
                            effectiveAggressiveness = CleanupAggressiveness.BALANCED,
                            trigger = CleanupTrigger.MANUAL,
                            verdict = "Android limits background kills without Shizuku.",
                            androidBackgroundKillRestricted = true,
                        ),
                        recentAppUsages = listOf(
                            RecentAppUsageUiItem(
                                packageName = "com.example.video",
                                appName = "StreamApp",
                                lastUsedAtMs = System.currentTimeMillis() - 60_000L,
                                totalTimeInForegroundMs = 1_800_000L,
                                isRecentlyActive = true,
                                isProtected = false,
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
                    onOpenAppSettings = { openedAppPkg = it },
                    onToggleKeepApp = { pkg, keep -> toggledPkg = pkg to keep },
                )
            }
        }

        composeRule.onNodeWithText("0 apps closed · Restricted").assertIsDisplayed()
        composeRule.onNode(hasScrollAction())
            .performScrollToNode(hasText("StreamApp"))
        composeRule.onNodeWithText("Recent app activity").assertIsDisplayed()
        composeRule.onNodeWithText("StreamApp").assertIsDisplayed()
        composeRule.onNodeWithText("App info").performClick()
        assertEquals("com.example.video", openedAppPkg)
        composeRule.onNodeWithContentDescription("Keep StreamApp running").performClick()
        assertEquals("com.example.video" to true, toggledPkg)
    }
}
