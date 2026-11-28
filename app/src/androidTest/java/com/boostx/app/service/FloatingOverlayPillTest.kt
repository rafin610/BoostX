package com.boostx.app.service

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.boostx.app.domain.model.ActiveSessionState
import com.boostx.app.domain.model.MemorySnapshot
import com.boostx.app.domain.model.OverlayConfig
import com.boostx.app.ui.theme.BoostXTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FloatingOverlayPillTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun overlay_showsPressureAccessibilityLabelAndCriticalCleanNowHint() {
        var cleanClicked = false
        var dismissClicked = false

        composeRule.setContent {
            BoostXTheme(reduceMotionOverride = true) {
                FloatingOverlayContent(
                    sessionState = ActiveSessionState(
                        isActive = true,
                        showCriticalMemoryHint = true,
                        isCleaningMemoryFromOverlay = false,
                        overlayCleanupStatusMessage = null,
                    ),
                    telemetry = SessionLiveTelemetry(
                        memory = MemorySnapshot.fromMb(totalMb = 8192L, availableMb = 400L, lowMemory = true),
                    ),
                    config = OverlayConfig(),
                    isRecording = false,
                    onDragDelta = { _, _ -> },
                    onDragEnd = {},
                    onToggleCollapsed = {},
                    onScreenshotClick = {},
                    onRecordToggleClick = {},
                    onStopSessionClick = {},
                    onCleanMemoryNowClick = { cleanClicked = true },
                    onDismissMemoryHintClick = { dismissClicked = true },
                )
            }
        }

        composeRule.onNodeWithContentDescription("Critical", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Memory critical").assertIsDisplayed()
        composeRule.onNodeWithText("Clean now").assertIsDisplayed().performClick()
        assertTrue(cleanClicked)

        composeRule.onNodeWithContentDescription("Dismiss memory hint").assertIsDisplayed().performClick()
        assertTrue(dismissClicked)
    }
}
