package com.adrinand.gokfre.ui

import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.adrinand.gokfre.viewmodel.SettingsViewModel
import io.kotest.matchers.shouldBe
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class SettingsScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setContentWithSettings() {
        composeTestRule.setContent {
            val coroutineScope = rememberCoroutineScope()
            val viewModel = remember { SettingsViewModel(coroutineScope) }
            SettingsScreen(viewModel)
        }
    }

    @Test
    fun `settings screen renders layout settings by default`() {
        setContentWithSettings()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(LAYOUT_SCREEN_TAG).assertIsDisplayed()
        composeTestRule.onNodeWithTag(GENERAL_SCREEN_TAG).assertDoesNotExist()
        composeTestRule.onNodeWithTag(LAYOUT_TAB_ICON_TAG, useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag(GENERAL_TAB_ICON_TAG, useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `settings screen renders general settings when general tab is selected`() {
        setContentWithSettings()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(GENERAL_TAB_TAG).performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(GENERAL_SCREEN_TAG).assertIsDisplayed()
        composeTestRule.onNodeWithTag(LAYOUT_SCREEN_TAG).assertDoesNotExist()
        composeTestRule.onNodeWithTag(GENERAL_TAB_ICON_TAG, useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `settings screen returns to layout settings when layout tab is selected`() {
        setContentWithSettings()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(GENERAL_TAB_TAG).performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(LAYOUT_TAB_TAG).performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(LAYOUT_SCREEN_TAG).assertIsDisplayed()
        composeTestRule.onNodeWithTag(GENERAL_SCREEN_TAG).assertDoesNotExist()
    }

    @Test
    fun `leaving general tab while capturing resets the capture state`() {
        lateinit var viewModel: SettingsViewModel
        composeTestRule.setContent {
            val coroutineScope = rememberCoroutineScope()
            viewModel = remember { SettingsViewModel(coroutineScope) }
            SettingsScreen(viewModel)
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(GENERAL_TAB_TAG).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(INPUT_TAG).performClick()
        composeTestRule.waitForIdle()

        viewModel.isHotkeyCaptureActive shouldBe true

        composeTestRule.onNodeWithTag(LAYOUT_TAB_TAG).performClick()
        composeTestRule.waitForIdle()

        viewModel.isHotkeyCaptureActive shouldBe false
    }

    private companion object {
        const val INPUT_TAG = "hotkey-capture-input"
        const val LAYOUT_SCREEN_TAG = "layout-screen"
        const val GENERAL_SCREEN_TAG = "general-settings-screen"
        const val LAYOUT_TAB_TAG = "layout-tab"
        const val GENERAL_TAB_TAG = "general-tab"
        const val LAYOUT_TAB_ICON_TAG = "layout-tab-icon"
        const val GENERAL_TAB_ICON_TAG = "general-tab-icon"
    }
}
