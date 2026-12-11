package com.adrinand.gokfre.core.screen

import io.kotest.matchers.shouldBe
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeFalse
import org.junit.Test
import java.awt.Canvas
import java.awt.GraphicsEnvironment
import java.awt.event.ComponentEvent

class MacPreviewGeometryTest {
    @Test
    fun `returns immediately when the frame change was already applied`() {
        runBlocking {
            val signal = MacPreviewGeometrySignal().apply { markChanged() }

            signal.awaitChange(timeoutMs = 1_000) shouldBe true
        }
    }

    @Test
    fun `waits until the backend reports the applied frame`() {
        runBlocking {
            val signal = MacPreviewGeometrySignal()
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
            MacPreviewGeometrySignal().awaitChange(timeoutMs = 20) shouldBe false
        }
    }

    @Test
    fun `watcher reports a component resize`() {
        assumeFalse("Skipping: headless environment", GraphicsEnvironment.isHeadless())
        val component = Canvas()
        val watcher = MacPreviewGeometryWatcher(component)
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
        assumeFalse("Skipping: headless environment", GraphicsEnvironment.isHeadless())
        val component = Canvas()
        val watcher = MacPreviewGeometryWatcher(component)
        watcher.close()

        component.dispatchEvent(ComponentEvent(component, ComponentEvent.COMPONENT_MOVED))

        runBlocking {
            watcher.signal.awaitChange(timeoutMs = 20) shouldBe false
        }
    }
}
