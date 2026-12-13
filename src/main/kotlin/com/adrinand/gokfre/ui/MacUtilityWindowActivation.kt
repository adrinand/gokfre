package com.adrinand.gokfre.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import com.adrinand.gokfre.core.screen.MacUtilityWindowActivator
import java.awt.Window
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent

/** Raises a newly opened utility window on macOS `LSUIElement` apps. */
@Composable
internal fun MacUtilityWindowActivation(
    window: Window,
    activator: MacUtilityWindowActivator?,
) {
    if (activator == null) {
        return
    }
    DisposableEffect(window, activator) {
        // windowOpened only fires on the first display, but pre-created windows are shown repeatedly.
        val listener =
            object : ComponentAdapter() {
                override fun componentShown(e: ComponentEvent) {
                    activator.activate(window)
                }
            }
        if (window.isShowing) {
            activator.activate(window)
        }
        window.addComponentListener(listener)
        onDispose { window.removeComponentListener(listener) }
    }
}
