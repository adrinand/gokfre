package com.adrinand.gokfre.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.window.ApplicationScope
import com.adrinand.gokfre.core.hotkey.GlobalHotkeyProvider
import com.adrinand.gokfre.core.screen.MacUtilityWindowActivator
import com.adrinand.gokfre.core.screen.isLinux
import com.adrinand.gokfre.core.screen.isMac
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
internal fun ApplicationScope.GokfreApplicationContent(
    state: ApplicationState,
    globalHotkeyProvider: GlobalHotkeyProvider?,
    toggleDispatcher: (() -> Unit) -> Unit,
) {
    LaunchedEffect(state) {
        launch {
            state.awaitShutdown()
            exitApplication()
        }
        launch(Dispatchers.IO) { state.initializeWindowManager() }
        launch { state.checkLinuxRequirements() }
        state.consumeSettingsRequests()
    }

    globalHotkeyRegistration(
        settingsViewModel = state.settingsViewModel,
        onPermissionMissing = state::reportPermissionMissing,
        onToggle = state::toggleWindow,
        globalHotkeyProvider = globalHotkeyProvider,
        toggleDispatcher = toggleDispatcher,
    )

    state.arrangementController?.let { controller ->
        GokfreWindow(
            visible = state.isPreviewVisible,
            onClose = { state.updatePreviewVisibility(false) },
            viewModel = state.settingsViewModel,
            arrangementController = controller,
        )
    }

    val trayIcon = remember { createTrayIcon() }
    GokfreTray(
        icon = trayIcon,
        onToggle = state::toggleWindow,
        onSettings = state::requestSettings,
    )

    // Always composed so the window is created before the preview first gains focus (see AGENTS.md).
    SettingsWindow(
        isVisible = state.isSettingsVisible,
        onClose = state::dismissSettings,
        viewModel = state.settingsViewModel,
        utilityWindowActivator = state.utilityWindowActivator,
    )

    WarningWindows(
        state = state,
        utilityWindowActivator = state.utilityWindowActivator,
    )
}

@Composable
private fun WarningWindows(
    state: ApplicationState,
    utilityWindowActivator: MacUtilityWindowActivator?,
) {
    // Always composed so windows are created before the preview first gains focus (see AGENTS.md).
    if (isLinux()) {
        LinuxWarningWindow(
            requirements = state.linuxMissingRequirements,
            visible = state.linuxMissingRequirements.isNotEmpty(),
            onDismiss = state::dismissLinuxWarning,
            utilityWindowActivator = utilityWindowActivator,
        )
    } else if (isMac()) {
        MacAccessibilityWarningWindow(
            visible = state.isMacAccessibilityWarningVisible,
            utilityWindowActivator = utilityWindowActivator,
            onDismiss = state::dismissMacWarning,
            onOpenSystemSettings = ::openAccessibilitySettings,
        )
    }
}
