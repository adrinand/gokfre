package com.adrinand.gokfre.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.adrinand.gokfre.core.screen.isLinux
import com.adrinand.gokfre.viewmodel.SettingsViewModel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.awt.Frame
import java.awt.GraphicsEnvironment
import java.awt.Window

private const val SETTINGS_SCREEN_TAG = "settings-screen"
private const val SETTINGS_WINDOW_TITLE = "Gokfre Settings"

@OptIn(ExperimentalTestApi::class)
class SettingsWindowTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun requireDisplay() {
        assumeFalse("Skipping: headless environment", GraphicsEnvironment.isHeadless())
    }

    @Test
    fun `settings window renders settings screen`() {
        composeTestRule.setContent {
            val coroutineScope = rememberCoroutineScope()
            val viewModel = remember { SettingsViewModel(coroutineScope) }
            SettingsWindow(
                isVisible = true,
                onClose = {},
                viewModel = viewModel,
                utilityWindowActivator = null,
            )
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(SETTINGS_SCREEN_TAG).assertIsDisplayed()
    }

    @Test
    fun `settings window is not composed when hidden`() {
        composeTestRule.setContent {
            val coroutineScope = rememberCoroutineScope()
            val viewModel = remember { SettingsViewModel(coroutineScope) }
            SettingsWindow(
                isVisible = false,
                onClose = {},
                viewModel = viewModel,
                utilityWindowActivator = null,
            )
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(SETTINGS_SCREEN_TAG).assertDoesNotExist()
    }

    @Test
    fun `pre-created settings window shows with an opaque configuration`() {
        var isVisible by mutableStateOf(false)
        composeTestRule.setContent {
            val coroutineScope = rememberCoroutineScope()
            val viewModel = remember { SettingsViewModel(coroutineScope) }
            SettingsWindow(
                isVisible = isVisible,
                onClose = {},
                viewModel = viewModel,
                utilityWindowActivator = null,
            )
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(SETTINGS_SCREEN_TAG).assertDoesNotExist()

        composeTestRule.runOnIdle { isVisible = true }
        composeTestRule.waitUntil(timeoutMillis = 5_000) { shownSettingsWindows().isNotEmpty() }

        composeTestRule.onNodeWithTag(SETTINGS_SCREEN_TAG).assertIsDisplayed()
        assertTrue(shownSettingsWindows().isNotEmpty())
        if (isLinux()) {
            shownSettingsWindows().forEach {
                assertFalse(it.graphicsConfiguration?.isTranslucencyCapable ?: false)
            }
        }
    }

    private fun shownSettingsWindows(): List<Frame> =
        Window.getWindows().filterIsInstance<Frame>().filter {
            it.title == SETTINGS_WINDOW_TITLE && it.isShowing
        }
}
