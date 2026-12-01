package com.adrinand.gokfre.ui

import androidx.compose.material.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import io.kotest.matchers.shouldBe
import org.junit.Rule
import org.junit.Test

class GokfreThemeTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `theme exposes the website palette`() {
        var primary = Color.Unspecified
        var background = Color.Unspecified
        var surface = Color.Unspecified

        composeTestRule.setContent {
            GokfreTheme {
                primary = MaterialTheme.colors.primary
                background = MaterialTheme.colors.background
                surface = MaterialTheme.colors.surface
            }
        }
        composeTestRule.waitForIdle()

        primary shouldBe GokfrePalette.Accent
        background shouldBe GokfrePalette.BackgroundAlt
        surface shouldBe GokfrePalette.Background
    }
}
