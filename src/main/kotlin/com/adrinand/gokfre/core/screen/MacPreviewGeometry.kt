package com.adrinand.gokfre.core.screen

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import java.awt.Component
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent
import kotlin.time.Duration.Companion.milliseconds

private const val PREVIEW_GEOMETRY_TIMEOUT_MS = 250L

/**
 * Completes once macOS applied a preview frame change.
 */
internal class MacPreviewGeometrySignal {
    private val changed = CompletableDeferred<Unit>()

    fun markChanged() {
        changed.complete(Unit)
    }

    suspend fun awaitChange(timeoutMs: Long = PREVIEW_GEOMETRY_TIMEOUT_MS): Boolean =
        withTimeoutOrNull(timeoutMs.milliseconds) { changed.await() } != null
}

/**
 * Watches [component] for the move/resize events posted once a frame is applied.
 * Call [close] when the show path no longer needs it.
 */
internal class MacPreviewGeometryWatcher(
    private val component: Component,
) {
    val signal = MacPreviewGeometrySignal()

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
