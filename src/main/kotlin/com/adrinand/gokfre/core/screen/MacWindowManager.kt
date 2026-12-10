package com.adrinand.gokfre.core.screen

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.awt.Rectangle
import java.awt.Window
import java.util.logging.Logger
import kotlin.time.TimeSource

/**
 * [WindowManager] implementation for macOS using the Accessibility API.
 *
 * The implementation captures the frontmost application's process ID and
 * operates on that application's focused window. macOS requires the user to
 * grant Accessibility permissions to Gokfre before these calls succeed.
 */
class MacWindowManager internal constructor(
    private val source: MacWindowSource,
) : SingleBackendWindowManager<WindowHandle.Mac>() {
    override val logger: Logger = Logger.getLogger("com.adrinand.gokfre.core.screen.MacWindowManager")

    private data class CapturedMacWindow(
        val pid: Long,
        val workArea: Rectangle?,
    )

    @Volatile
    private var capturedWindow: CapturedMacWindow? = null

    constructor() : this(NativeMacWindowSource)

    override fun castHandle(window: WindowHandle): WindowHandle.Mac? = window as? WindowHandle.Mac

    override fun retrieveActiveWindow(): WindowHandle.Mac? = buildMacHandle()

    override fun retrieveBounds(handle: WindowHandle.Mac): Rectangle? = source.windowBounds(handle.pid)

    override fun getWorkArea(
        window: WindowHandle,
        bounds: Rectangle?,
    ): Rectangle? {
        val handle = window as? WindowHandle.Mac ?: return super.getWorkArea(window, bounds)
        val cachedWorkArea =
            if (bounds == null) {
                capturedWindow?.takeIf { it.pid == handle.pid }?.workArea
            } else {
                null
            }
        return cachedWorkArea ?: run {
            val effectiveBounds = bounds ?: source.windowBounds(handle.pid) ?: return null
            awtWorkAreaForWindowBounds(effectiveBounds)
        }
    }

    override fun applyBounds(
        handle: WindowHandle.Mac,
        bounds: Rectangle,
    ) {
        source.setBounds(handle.pid, bounds)
    }

    override fun focusHandle(handle: WindowHandle.Mac) {
        source.raise(handle.pid)
    }

    override suspend fun showAndFocusPreview(
        window: Window,
        targetWorkArea: Rectangle?,
        scope: CoroutineScope,
    ) {
        placePreviewForShow(window, targetWorkArea, scope)
        runCatching {
            focusAppWindow()
            super.focusPreview(window)
        }.onFailure {
            if (it is CancellationException) {
                currentCoroutineContext().ensureActive()
            }
        }.onFailure { logger.warning { "Preview focus failed: ${it.message}" } }
    }

    /**
     * Waits for AppKit to apply the new frame so the reveal never shows the old
     * one; `NSWindow.setFrame` is asynchronous.
     */
    override suspend fun applyPreviewBounds(
        window: Window,
        bounds: Rectangle,
    ): Boolean {
        // A target AWT already reports was requested earlier; there is no new
        // frame change to wait for, and the placement still has to run.
        if (window.bounds == bounds) return true
        val watcher = MacPreviewGeometryWatcher(window)
        val started = TimeSource.Monotonic.markNow()
        return try {
            window.bounds = bounds
            val settled = watcher.signal.awaitChange()
            val elapsedMs = started.elapsedNow().inWholeMilliseconds
            if (settled) {
                logger.info { "Preview geometry settled elapsedMs=$elapsedMs" }
            } else {
                logger.warning {
                    "Preview frame change not reported after $elapsedMs ms; revealing anyway " +
                        "(bounds=${window.bounds})"
                }
            }
            settled
        } finally {
            watcher.close()
        }
    }

    override suspend fun enterFullscreen(
        window: Window,
        timeoutMs: Long,
    ): Boolean = true

    override suspend fun exitFullscreen(
        window: Window,
        timeoutMs: Long,
    ): Boolean = true

    private fun buildMacHandle(): WindowHandle.Mac? {
        val selfPid = ProcessHandle.current().pid()
        val rawFocusedAppPid = source.focusedApplicationPid()
        val focusedAppPid = rawFocusedAppPid?.takeIf { it != selfPid }
        val focusedElementPid =
            if (focusedAppPid == null) {
                source.focusedElementPid()?.takeIf { it != selfPid && source.hasFocusedWindow(it) }
            } else {
                null
            }
        val pid =
            (focusedAppPid ?: focusedElementPid ?: source.frontmostWindowPid(selfPid))
                ?.takeIf { it != selfPid }
        if (pid == null) {
            logger.warning { "Could not determine the frontmost application or window" }
            capturedWindow = null
            return null
        }
        if (focusedAppPid != pid) {
            logger.info { "Using fallback window pid=$pid (focused app pid=$rawFocusedAppPid)" }
        }
        capturedWindow =
            CapturedMacWindow(
                pid = pid,
                workArea = source.windowBounds(pid)?.let(::awtWorkAreaForWindowBounds),
            )
        val title = if (focusedAppPid == pid) source.windowTitle(pid) ?: "" else ""
        return WindowHandle.Mac(pid = pid, title = title)
    }
}
