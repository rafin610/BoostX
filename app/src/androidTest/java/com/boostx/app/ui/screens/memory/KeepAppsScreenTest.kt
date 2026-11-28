package com.boostx.app.ui.screens.memory

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.boostx.app.ui.theme.BoostXTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class KeepAppsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun keepAppsScreen_showsProtectedCountAndTogglesSwitch() {
        var apps by mutableStateOf(
            listOf(
                KeepAppItem("com.spotify.music", "Spotify", isProtected = true, isDefaultCategory = true),
                KeepAppItem("com.example.notes", "Notes", isProtected = false, isDefaultCategory = false),
            ),
        )
        var lastToggled: Pair<String, Boolean>? = null

        composeRule.setContent {
            BoostXTheme(reduceMotionOverride = true) {
                KeepAppsScreen(
                    uiState = KeepAppsUiState(
                        apps = apps,
                        protectedCount = apps.count { it.isProtected },
                        isLoading = false,
                    ),
                    onBackClick = {},
                    onSearchQueryChange = {},
                    onToggleApp = { pkg, keep ->
                        lastToggled = pkg to keep
                        apps = apps.map {
                            if (it.packageName == pkg) it.copy(isProtected = keep) else it
                        }
                    },
                    onRefresh = {},
                )
            }
        }

        composeRule.onNodeWithText("Keep running").assertIsDisplayed()
        composeRule.onNodeWithText("1 app is protected").assertIsDisplayed()
        composeRule.onNodeWithText("Notes").performClick()
        composeRule.waitForIdle()

        assertEquals("com.example.notes" to true, lastToggled)
        composeRule.onNodeWithText("2 apps are protected").assertIsDisplayed()
    }
}
