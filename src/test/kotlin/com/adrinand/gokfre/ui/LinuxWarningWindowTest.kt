package com.adrinand.gokfre.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.adrinand.gokfre.core.screen.LinuxRequirement
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.awt.Frame
import java.awt.GraphicsEnvironment
import java.awt.Window

private const val LINUX_WARNING_TITLE = "Gokfre Setup"

@OptIn(ExperimentalTestApi::class)
class LinuxWarningWindowTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun requireDisplay() {
        assumeFalse("Skipping: headless environment", GraphicsEnvironment.isHeadless())
    }

    @Test
    fun `window shows the warning for a missing requirement`() {
        composeTestRule.setContent {
            LinuxWarningWindow(
                requirements = listOf(LinuxRequirement.UNSUPPORTED_WAYLAND_COMPOSITOR),
                onDismiss = {},
                utilityWindowActivator = null,
            )
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Limited Wayland support").assertIsDisplayed()
        composeTestRule.onNodeWithText("OK").assertIsDisplayed()
    }

    @Test
    fun `nothing is rendered without requirements`() {
        composeTestRule.setContent {
            LinuxWarningWindow(
                requirements = emptyList(),
                onDismiss = {},
                utilityWindowActivator = null,
            )
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Limited Wayland support").assertDoesNotExist()
    }

    @Test
    fun `pre-created window shows the warning after it becomes visible`() {
        var isVisible by mutableStateOf(false)
        composeTestRule.setContent {
            LinuxWarningWindow(
                requirements = listOf(LinuxRequirement.UNSUPPORTED_WAYLAND_COMPOSITOR),
                onDismiss = {},
                utilityWindowActivator = null,
                visible = isVisible,
            )
        }
        composeTestRule.waitForIdle()
        assertTrue(shownWindows().isEmpty())

        composeTestRule.runOnIdle { isVisible = true }
        composeTestRule.waitUntil(timeoutMillis = 5_000) { shownWindows().isNotEmpty() }

        composeTestRule.onNodeWithText("Limited Wayland support").assertIsDisplayed()
    }

    private fun shownWindows(): List<Frame> =
        Window.getWindows().filterIsInstance<Frame>().filter {
            it.title == LINUX_WARNING_TITLE && it.isShowing
        }
}
