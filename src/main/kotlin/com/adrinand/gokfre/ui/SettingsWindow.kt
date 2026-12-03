package com.adrinand.gokfre.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.rememberWindowState
import com.adrinand.gokfre.core.screen.MacUtilityWindowActivator
import com.adrinand.gokfre.core.screen.isMac
import com.adrinand.gokfre.viewmodel.SettingsViewModel

private const val SETTINGS_WINDOW_WIDTH_DP = 800
private const val SETTINGS_WINDOW_HEIGHT_DP = 600

@Composable
fun SettingsWindow(
    isVisible: Boolean,
    onClose: () -> Unit,
    viewModel: SettingsViewModel,
    utilityWindowActivator: MacUtilityWindowActivator?,
) {
    if (!isVisible) {
        return
    }

    Window(
        onCloseRequest = onClose,
        title = "Gokfre Settings",
        state = rememberWindowState(width = SETTINGS_WINDOW_WIDTH_DP.dp, height = SETTINGS_WINDOW_HEIGHT_DP.dp),
        alwaysOnTop = isMac(),
    ) {
        MacUtilityWindowActivation(window, activator = utilityWindowActivator)
        SettingsScreen(viewModel)
        GokfreTheme {
            SettingsScreen(viewModel)
        }
    }
}
