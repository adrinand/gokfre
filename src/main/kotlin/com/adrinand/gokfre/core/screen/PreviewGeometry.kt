package com.adrinand.gokfre.core.screen

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import java.awt.Component
import java.awt.Rectangle
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent
import kotlin.time.Duration.Companion.milliseconds

internal const val PREVIEW_GEOMETRY_TIMEOUT_MS = 250L

/**
 * Whether the show path must wait for the backend to apply the requested frame.
 * A target that matches the current bounds needs no wait.
 */
internal fun requiresPreviewGeometryWait(
    appliesPreviewBoundsAsynchronously: Boolean,
    currentBounds: Rectangle,
    target: Rectangle,
): Boolean = appliesPreviewBoundsAsynchronously && currentBounds != target

/**
 * Reports that the backend applied a preview frame change.
 *
 * macOS applies `NSWindow.setFrame` asynchronously, so AWT exposes the requested
 * bounds immediately while the native window still shows the old frame.
 */
internal class PreviewGeometrySignal {
    private val changed = CompletableDeferred<Unit>()

    fun markChanged() {
        changed.complete(Unit)
    }

    suspend fun awaitChange(timeoutMs: Long = PREVIEW_GEOMETRY_TIMEOUT_MS): Boolean =
        withTimeoutOrNull(timeoutMs.milliseconds) { changed.await() } != null
}

/**
 * Watches [component] for the move/resize events the peer posts once a new
 * frame is applied. Call [close] when the show path no longer needs it.
 */
internal class PreviewGeometryWatcher(
    private val component: Component,
) {
    val signal = PreviewGeometrySignal()

    private val listener =
        object : ComponentAdapter() {
            override fun componentMoved(e: ComponentEvent) {
                signal.markChanged()
            }

            override fun componentResized(e: ComponentEvent) {
                signal.markChanged()
            }
        }

    init {
        component.addComponentListener(listener)
    }

    fun close() {
        component.removeComponentListener(listener)
    }
}
