package com.boostx.app.ui.screens.tools

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.boostx.app.domain.model.BatterySnapshot
import com.boostx.app.domain.model.ConnectionType
import com.boostx.app.domain.model.LiveNetworkStats
import com.boostx.app.domain.model.ThermalLevel
import com.boostx.app.domain.model.ThermalSnapshot
import com.boostx.app.ui.theme.BoostXTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ToolsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun toolsScreen_displaysBatteryThermalCardAndPrivacyAnalyticsToggle() {
        var analyticsToggledTo: Boolean? = null

        composeRule.setContent {
            BoostXTheme(reduceMotionOverride = true) {
                ToolsScreen(
                    uiState = ToolsUiState(
                        liveNetwork = LiveNetworkStats(
                            connectionType = ConnectionType.WIFI,
                            host = "1.1.1.1",
                            pingMs = 18,
                            jitterMs = 3,
                        ),
                        battery = BatterySnapshot(
                            percent = 76,
                            temperatureC = 34.5f,
                            isCharging = true,
                            voltageMv = 4210,
                            healthLabel = "Good",
                            chargeSource = "USB",
                            statusLabel = "Charging",
                            isPowerSaveMode = false,
                        ),
                        thermal = ThermalSnapshot(
                            level = ThermalLevel.NOMINAL,
                            batteryTempC = 34.5f,
                        ),
                        analyticsEnabled = true,
                    ),
                    isRouteActive = true,
                    onSetScreenVisible = {},
                    onRunNetworkTest = {},
                    onOpenUsageAccessSettings = {},
                    onClearOrOpenStorage = {},
                    onClearSystemCache = {},
                    onOpenSystemGameSettings = {},
                    onScreenshotShortcut = {},
                    onRecordShortcut = {},
                    onOpenPermissionsChecklist = {},
                    onReplayOnboarding = {},
                    onToggleAnalyticsEnabled = { analyticsToggledTo = it },
                )
            }
        }

        composeRule.onNode(hasScrollAction())
            .performScrollToNode(hasText("Battery & thermal"))
        composeRule.onNodeWithText("76%").assertIsDisplayed()
        composeRule.onNodeWithText("Charging · USB").assertIsDisplayed()
        composeRule.onNodeWithText("Good").assertIsDisplayed()
        composeRule.onNodeWithText("4.21 V").assertIsDisplayed()

        composeRule.onNode(hasScrollAction())
            .performScrollToNode(hasText("Privacy & diagnostics"))
        composeRule.onNodeWithText("Anonymous usage & error analytics").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Anonymous usage & error analytics")
            .performClick()

        assertEquals(false, analyticsToggledTo)
    }
}
