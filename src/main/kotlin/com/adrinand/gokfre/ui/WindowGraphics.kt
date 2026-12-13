package com.adrinand.gokfre.ui

import com.adrinand.gokfre.core.screen.isLinux
import java.awt.Window
import java.util.logging.Logger

private val logger = Logger.getLogger("com.adrinand.gokfre.ui.WindowGraphics")

/**
 * Compose gives each new window the last focused window's GraphicsConfiguration, so a window
 * created after the transparent preview was focused inherits its ARGB visual (see AGENTS.md).
 */
internal fun Window.warnIfTranslucent(label: String) {
    if (isLinux() && graphicsConfiguration?.isTranslucencyCapable == true) {
        logger.warning {
            "'$label' was created with a translucency-capable GraphicsConfiguration; " +
                "it must be created before the preview first gains focus"
        }
    }
}
