package com.adrinand.gokfre.ui

import androidx.compose.material.LocalTextStyle
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Typography
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontFamily
import com.adrinand.gokfre.core.screen.isMac

private val GokfreMaterialColors =
    lightColors(
        primary = GokfrePalette.Accent,
        primaryVariant = GokfrePalette.AccentHover,
        secondary = GokfrePalette.Brown,
        secondaryVariant = GokfrePalette.Brown,
        background = GokfrePalette.BackgroundAlt,
        surface = GokfrePalette.Background,
        error = GokfrePalette.Error,
        onPrimary = GokfrePalette.AccentInk,
        onSecondary = Color.White,
        onBackground = GokfrePalette.Text,
        onSurface = GokfrePalette.Text,
        onError = Color.White,
    )

@OptIn(ExperimentalTextApi::class)
internal val GokfreFontFamily: FontFamily =
    if (isMac()) FontFamily.Default else FontFamily("Segoe UI")

private val GokfreTypography = Typography(defaultFontFamily = GokfreFontFamily)

@Composable
fun GokfreTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = GokfreMaterialColors,
        typography = GokfreTypography,
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = GokfreFontFamily),
            content = content,
        )
    }
}
