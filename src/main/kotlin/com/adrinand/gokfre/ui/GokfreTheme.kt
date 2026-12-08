package com.adrinand.gokfre.ui

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontFamily
import com.adrinand.gokfre.core.screen.isMac

private val GokfreMaterialColors =
    lightColorScheme(
        primary = GokfrePalette.Accent,
        onPrimary = GokfrePalette.AccentInk,
        secondary = GokfrePalette.Brown,
        onSecondary = Color.White,
        background = GokfrePalette.BackgroundAlt,
        onBackground = GokfrePalette.Text,
        surface = GokfrePalette.Background,
        onSurface = GokfrePalette.Text,
        surfaceVariant = GokfrePalette.BackgroundAlt,
        onSurfaceVariant = GokfrePalette.Muted,
        surfaceTint = GokfrePalette.Accent,
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = GokfrePalette.Background,
        surfaceContainer = GokfrePalette.BackgroundAlt,
        surfaceContainerHigh = GokfrePalette.Background,
        surfaceContainerHighest = GokfrePalette.Background,
        surfaceDim = GokfrePalette.BackgroundAlt,
        surfaceBright = GokfrePalette.Background,
        outline = GokfrePalette.BorderStrong,
        outlineVariant = GokfrePalette.Border,
        error = GokfrePalette.Error,
        onError = Color.White,
    )

@OptIn(ExperimentalTextApi::class)
internal val GokfreFontFamily: FontFamily =
    if (isMac()) FontFamily.Default else FontFamily("Segoe UI")

private val GokfreTypography = Typography().withFontFamily(GokfreFontFamily)

private fun Typography.withFontFamily(fontFamily: FontFamily): Typography =
    copy(
        displayLarge = displayLarge.copy(fontFamily = fontFamily),
        displayMedium = displayMedium.copy(fontFamily = fontFamily),
        displaySmall = displaySmall.copy(fontFamily = fontFamily),
        headlineLarge = headlineLarge.copy(fontFamily = fontFamily),
        headlineMedium = headlineMedium.copy(fontFamily = fontFamily),
        headlineSmall = headlineSmall.copy(fontFamily = fontFamily),
        titleLarge = titleLarge.copy(fontFamily = fontFamily),
        titleMedium = titleMedium.copy(fontFamily = fontFamily),
        titleSmall = titleSmall.copy(fontFamily = fontFamily),
        bodyLarge = bodyLarge.copy(fontFamily = fontFamily),
        bodyMedium = bodyMedium.copy(fontFamily = fontFamily),
        bodySmall = bodySmall.copy(fontFamily = fontFamily),
        labelLarge = labelLarge.copy(fontFamily = fontFamily),
        labelMedium = labelMedium.copy(fontFamily = fontFamily),
        labelSmall = labelSmall.copy(fontFamily = fontFamily),
    )

@Composable
fun GokfreTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GokfreMaterialColors,
        typography = GokfreTypography,
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = GokfreFontFamily),
            content = content,
        )
    }
}
