package com.adrinand.gokfre.ui

import androidx.compose.material.LocalTextStyle
import androidx.compose.material.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.font.FontFamily
import com.adrinand.gokfre.core.screen.isMac
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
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

    @Test
    fun `theme applies the website font`() {
        var bodyFont: FontFamily? = null
        var localTextFont: FontFamily? = null

        composeTestRule.setContent {
            GokfreTheme {
                bodyFont = MaterialTheme.typography.body1.fontFamily
                localTextFont = LocalTextStyle.current.fontFamily
            }
        }
        composeTestRule.waitForIdle()

        if (isMac()) {
            bodyFont shouldBe FontFamily.Default
            localTextFont shouldBe FontFamily.Default
        } else {
            bodyFont.toString() shouldContain "Segoe UI"
            localTextFont.toString() shouldContain "Segoe UI"
        }
    }
}
