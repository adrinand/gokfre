package com.adrinand.gokfre.core.screen

import io.kotest.matchers.shouldBe
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Test
import java.awt.Canvas
import java.awt.Rectangle
import java.awt.event.ComponentEvent

class PreviewGeometryTest {
    @Test
    fun `waits only when an async backend changes the bounds`() {
        val current = Rectangle(0, 0, 1280, 800)
        val target = Rectangle(0, 0, 1920, 1080)

        requiresPreviewGeometryWait(appliesPreviewBoundsAsynchronously = true, current, target) shouldBe true
        requiresPreviewGeometryWait(appliesPreviewBoundsAsynchronously = true, target, target) shouldBe false
        requiresPreviewGeometryWait(appliesPreviewBoundsAsynchronously = false, current, target) shouldBe false
    }

    @Test
    fun `returns immediately when the frame change was already applied`() {
        runBlocking {
            val signal = PreviewGeometrySignal().apply { markChanged() }

            signal.awaitChange(timeoutMs = 1_000) shouldBe true
        }
    }

    @Test
    fun `waits until the backend reports the applied frame`() {
        runBlocking {
            val signal = PreviewGeometrySignal()
            launch {
                delay(5)
                signal.markChanged()
            }

            signal.awaitChange(timeoutMs = 1_000) shouldBe true
        }
    }

    @Test
    fun `returns false when the backend never reports the frame`() {
        runBlocking {
            PreviewGeometrySignal().awaitChange(timeoutMs = 20) shouldBe false
        }
    }

    @Test
    fun `watcher reports a component resize`() {
        val component = Canvas()
        val watcher = PreviewGeometryWatcher(component)
        try {
            component.dispatchEvent(ComponentEvent(component, ComponentEvent.COMPONENT_RESIZED))

            runBlocking {
                watcher.signal.awaitChange(timeoutMs = 1_000) shouldBe true
            }
        } finally {
            watcher.close()
        }
    }

    @Test
    fun `watcher stops reporting after close`() {
        val component = Canvas()
        val watcher = PreviewGeometryWatcher(component)
        watcher.close()

        component.dispatchEvent(ComponentEvent(component, ComponentEvent.COMPONENT_MOVED))

        runBlocking {
            watcher.signal.awaitChange(timeoutMs = 20) shouldBe false
        }
    }
}
