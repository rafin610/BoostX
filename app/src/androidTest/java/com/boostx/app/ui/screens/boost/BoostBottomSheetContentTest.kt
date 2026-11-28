package com.boostx.app.ui.screens.boost

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.boostx.app.domain.model.BoostStep
import com.boostx.app.domain.model.BoostStepStatus
import com.boostx.app.domain.model.BoostStepType
import com.boostx.app.ui.theme.BoostXTheme
import com.boostx.app.util.BoostXPermission
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BoostBottomSheetContentTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun boostSheet_disablesLaunchWhilePreparingAndEnablesOnceAllStepsFinish() {
        var sheetState by mutableStateOf(
            BoostSheetUiState(
                visible = true,
                packageName = "com.example.apex",
                gameName = "Apex Legends",
                steps = listOf(
                    BoostStep(
                        type = BoostStepType.DND,
                        label = "Turning on Do not disturb…",
                        status = BoostStepStatus.RUNNING,
                    ),
                    BoostStep(
                        type = BoostStepType.MEMORY,
                        label = "Freeing background memory…",
                        status = BoostStepStatus.PENDING,
                    ),
                ),
                isReadyToLaunch = false,
            ),
        )
        var openedSettingsFor: BoostXPermission? = null
        var launchClicked = false

        composeRule.setContent {
            BoostXTheme(reduceMotionOverride = true) {
                Column {
                    BoostBottomSheetContent(
                        state = sheetState,
                        onOpenPermissionSettings = { openedSettingsFor = it },
                        onLaunchClick = { launchClicked = true },
                    )
                }
            }
        }

        composeRule.onNodeWithText("Preparing…")
            .assertIsDisplayed()
            .assertIsNotEnabled()

        sheetState = sheetState.copy(
            steps = listOf(
                BoostStep(
                    type = BoostStepType.DND,
                    label = "Do not disturb skipped (needs access)",
                    status = BoostStepStatus.SKIPPED,
                    missingPermission = BoostXPermission.DND_ACCESS,
                ),
                BoostStep(
                    type = BoostStepType.MEMORY,
                    label = "Freed 1.2 GB of memory",
                    status = BoostStepStatus.COMPLETED,
                ),
            ),
            isReadyToLaunch = true,
        )
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Turn on in settings").assertIsDisplayed().performClick()
        assertEquals(BoostXPermission.DND_ACCESS, openedSettingsFor)

        composeRule.onNodeWithText("Launch Apex Legends")
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()
        assertTrue(launchClicked)
    }
}
