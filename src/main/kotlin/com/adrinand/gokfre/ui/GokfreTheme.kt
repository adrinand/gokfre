package com.adrinand.gokfre.ui

import androidx.compose.material.MaterialTheme
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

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

@Composable
fun GokfreTheme(content: @Composable () -> Unit) {
    MaterialTheme(colors = GokfreMaterialColors, content = content)
}
