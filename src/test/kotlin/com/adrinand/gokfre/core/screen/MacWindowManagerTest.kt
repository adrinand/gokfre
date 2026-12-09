package com.adrinand.gokfre.core.screen

import io.kotest.matchers.shouldBe
import org.junit.Assume.assumeFalse
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.awt.GraphicsEnvironment
import java.awt.Rectangle

@Suppress("TooManyFunctions")
class MacWindowManagerTest {
    private val selfPid = ProcessHandle.current().pid()
    private val focusedAppPid = selfPid + 1000
    private val focusedElementPid = selfPid + 2000
    private val frontmostPid = selfPid + 3000
    private val arrangePid = selfPid + 4000

    @Test
    fun `waits for asynchronous preview bounds on macOS`() {
        MacWindowManager(FakeMacWindowSource()).appliesPreviewBoundsAsynchronously shouldBe true
    }

    @Test
    fun `uses the focused application pid when it is available`() {
        val source =
            FakeMacWindowSource(
                focusedAppPid = focusedAppPid,
                focusedElementPid = focusedElementPid,
                frontmostPid = frontmostPid,
                titles = mutableMapOf(focusedAppPid to "Terminal"),
            )

        MacWindowManager(source).getActiveWindowId() shouldBe
            WindowHandle.Mac(pid = focusedAppPid, title = "Terminal")
    }

    @Test
    fun `falls back to the focused element when the focused application is unavailable`() {
        val source =
            FakeMacWindowSource(
                focusedElementPid = focusedElementPid,
                frontmostPid = frontmostPid,
                focusedWindowPids = mutableSetOf(focusedElementPid),
            )

        MacWindowManager(source).getActiveWindowId() shouldBe WindowHandle.Mac(pid = focusedElementPid)
    }

    @Test
    fun `falls back to the frontmost window when the focused element has no focused window`() {
        val source =
            FakeMacWindowSource(
                focusedElementPid = focusedElementPid,
                frontmostPid = frontmostPid,
            )

        MacWindowManager(source).getActiveWindowId() shouldBe WindowHandle.Mac(pid = frontmostPid)
    }

    @Test
    fun `falls back when the focused application is gokfre itself`() {
        val source =
            FakeMacWindowSource(
                focusedAppPid = selfPid,
                focusedElementPid = focusedElementPid,
                frontmostPid = frontmostPid,
                focusedWindowPids = mutableSetOf(focusedElementPid),
            )

        MacWindowManager(source).getActiveWindowId() shouldBe WindowHandle.Mac(pid = focusedElementPid)
    }

    @Test
    fun `falls back when the focused element belongs to gokfre`() {
        val source =
            FakeMacWindowSource(
                focusedElementPid = selfPid,
                frontmostPid = frontmostPid,
                focusedWindowPids = mutableSetOf(selfPid),
            )

        MacWindowManager(source).getActiveWindowId() shouldBe WindowHandle.Mac(pid = frontmostPid)
    }

    @Test
    fun `returns null when every source fails`() {
        MacWindowManager(FakeMacWindowSource()).getActiveWindowId() shouldBe null
    }

    @Test
    fun `returns null when the frontmost window belongs to gokfre`() {
        val source = FakeMacWindowSource(frontmostPid = selfPid)

        MacWindowManager(source).getActiveWindowId() shouldBe null
    }

    @Test
    fun `applies bounds to the captured pid`() {
        val source = FakeMacWindowSource()
        val manager = MacWindowManager(source)
        val bounds = Rectangle(10, 20, 300, 400)

        manager.setWindowBounds(WindowHandle.Mac(pid = arrangePid), bounds)

        source.bounds shouldBe (arrangePid to bounds)
    }

    @Test
    fun `raises the captured pid`() {
        val source = FakeMacWindowSource()
        val manager = MacWindowManager(source)

        manager.focusWindow(WindowHandle.Mac(pid = arrangePid))

        source.raisedPid shouldBe arrangePid
    }

    @Test
    fun `reads bounds from the captured pid`() {
        val expected = Rectangle(100, 200, 800, 600)
        val source = FakeMacWindowSource(currentWindowBounds = expected)
        val manager = MacWindowManager(source)

        manager.getWindowBounds(WindowHandle.Mac(pid = arrangePid)) shouldBe expected
    }

    @Test
    fun `caches the work area of the captured window`() {
        val bounds = Rectangle(100, 200, 800, 600)
        assumeFalse("Skipping: headless environment", GraphicsEnvironment.isHeadless())
        val expected = awtWorkAreaForWindowBounds(bounds)
        assumeTrue("Skipping: no screen matches the bounds", expected != null)

        val source =
            FakeMacWindowSource(
                focusedAppPid = focusedAppPid,
                currentWindowBounds = bounds,
            )
        val manager = MacWindowManager(source)
        val handle = manager.getActiveWindowId()
        val callsAfterCapture = source.windowBoundsCalls

        manager.getWorkArea(handle!!, null) shouldBe expected
        source.windowBoundsCalls shouldBe callsAfterCapture
    }

    @Test
    fun `falls back to the window bounds when the pid was not captured`() {
        val source =
            FakeMacWindowSource(
                focusedAppPid = focusedAppPid,
                currentWindowBounds = Rectangle(0, 0, 800, 600),
            )
        val manager = MacWindowManager(source)
        manager.getActiveWindowId()
        val callsAfterCapture = source.windowBoundsCalls

        manager.getWorkArea(WindowHandle.Mac(pid = arrangePid), null)

        source.windowBoundsCalls shouldBe callsAfterCapture + 1
    }
}

private class FakeMacWindowSource(
    var focusedAppPid: Long? = null,
    var focusedElementPid: Long? = null,
    var frontmostPid: Long? = null,
    var focusedWindowPids: MutableSet<Long> = mutableSetOf(),
    var titles: MutableMap<Long, String> = mutableMapOf(),
    var currentWindowBounds: Rectangle? = null,
) : MacWindowSource {
    var bounds: Pair<Long, Rectangle>? = null
    var raisedPid: Long? = null
    var windowBoundsCalls: Int = 0
        private set

    override fun focusedApplicationPid(): Long? = focusedAppPid

    override fun focusedElementPid(): Long? = focusedElementPid

    override fun hasFocusedWindow(pid: Long): Boolean = pid in focusedWindowPids

    override fun frontmostWindowPid(selfPid: Long): Long? = frontmostPid?.takeIf { it != selfPid }

    override fun windowTitle(pid: Long): String? = titles[pid]

    override fun windowBounds(pid: Long): Rectangle? {
        windowBoundsCalls++
        return currentWindowBounds
    }

    override fun setBounds(
        pid: Long,
        bounds: Rectangle,
    ) {
        this.bounds = pid to bounds
    }

    override fun raise(pid: Long) {
        raisedPid = pid
    }
}
