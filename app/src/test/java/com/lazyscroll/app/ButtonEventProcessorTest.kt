package com.lazyscroll.app

import com.lazyscroll.app.core.model.PressType
import com.lazyscroll.app.engine.ButtonEventProcessor
import com.lazyscroll.app.engine.ButtonEventProcessor.KeyAction
import com.lazyscroll.app.engine.ButtonEventProcessor.VolumeButton
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Deterministic unit tests for [ButtonEventProcessor] using a fake manual clock
 * and scheduler — covers TEST 03, 04, 06, 07, 08, 09, and 18 from the test plan.
 */
class ButtonEventProcessorTest {

    private class FakeClock {
        var nowMs: Long = 1000L
        private data class ScheduledTask(val runAtMs: Long, var cancelled: Boolean = false, val block: () -> Unit)
        private val tasks = mutableListOf<ScheduledTask>()

        val scheduler = object : ButtonEventProcessor.Scheduler {
            override fun postDelayed(delayMs: Long, block: () -> Unit): ButtonEventProcessor.Cancellable {
                val task = ScheduledTask(runAtMs = nowMs + delayMs, block = block)
                tasks.add(task)
                return object : ButtonEventProcessor.Cancellable {
                    override fun cancel() {
                        task.cancelled = true
                    }
                }
            }
        }

        fun advanceBy(ms: Long) {
            val target = nowMs + ms
            while (true) {
                val next = tasks
                    .filter { !it.cancelled && it.runAtMs <= target }
                    .minByOrNull { it.runAtMs } ?: break
                nowMs = next.runAtMs
                next.cancelled = true
                next.block()
            }
            nowMs = target
        }
    }

    @Test
    fun singlePress_volumeDown_firesImmediatelyWhenDoublePressDisabled() {
        val clock = FakeClock()
        val events = mutableListOf<Pair<VolumeButton, PressType>>()
        val processor = ButtonEventProcessor(clock.scheduler, { clock.nowMs }) { btn, type, _ ->
            events.add(btn to type)
        }
        val config = ButtonEventProcessor.Config(doublePressEnabled = false, longPressEnabled = true, longPressThresholdMs = 500L)

        assertTrue(processor.onKeyEvent(VolumeButton.DOWN, KeyAction.DOWN, 0, false, config))
        clock.advanceBy(80L)
        assertTrue(processor.onKeyEvent(VolumeButton.DOWN, KeyAction.UP, 0, false, config))

        assertEquals(listOf(VolumeButton.DOWN to PressType.SINGLE), events)
    }

    @Test
    fun longPress_firesLongAndSuppressesTrailingSwipe() {
        val clock = FakeClock()
        val events = mutableListOf<Pair<VolumeButton, PressType>>()
        val processor = ButtonEventProcessor(clock.scheduler, { clock.nowMs }) { btn, type, _ ->
            events.add(btn to type)
        }
        val config = ButtonEventProcessor.Config(longPressEnabled = true, longPressThresholdMs = 500L)

        assertTrue(processor.onKeyEvent(VolumeButton.UP, KeyAction.DOWN, 0, false, config))
        // Repeated DOWN events while holding must not retrigger
        clock.advanceBy(300L)
        assertTrue(processor.onKeyEvent(VolumeButton.UP, KeyAction.DOWN, 1, false, config))
        clock.advanceBy(250L) // passes 500ms threshold
        assertEquals(listOf(VolumeButton.UP to PressType.LONG), events)

        // Release after hold must NOT emit a SINGLE press
        assertTrue(processor.onKeyEvent(VolumeButton.UP, KeyAction.UP, 0, false, config))
        assertEquals(1, events.size)
    }

    @Test
    fun doublePress_enabled_emitsDoubleWithoutSingle() {
        val clock = FakeClock()
        val events = mutableListOf<Pair<VolumeButton, PressType>>()
        val processor = ButtonEventProcessor(clock.scheduler, { clock.nowMs }) { btn, type, _ ->
            events.add(btn to type)
        }
        val config = ButtonEventProcessor.Config(doublePressEnabled = true, doublePressThresholdMs = 250L)

        processor.onKeyEvent(VolumeButton.DOWN, KeyAction.DOWN, 0, false, config)
        clock.advanceBy(50L)
        processor.onKeyEvent(VolumeButton.DOWN, KeyAction.UP, 0, false, config)
        clock.advanceBy(100L)
        processor.onKeyEvent(VolumeButton.DOWN, KeyAction.DOWN, 0, false, config)
        clock.advanceBy(50L)
        processor.onKeyEvent(VolumeButton.DOWN, KeyAction.UP, 0, false, config)
        clock.advanceBy(400L)

        assertEquals(listOf(VolumeButton.DOWN to PressType.DOUBLE), events)
    }

    @Test
    fun doublePress_enabled_singleTapWaitsThenEmitsSingle() {
        val clock = FakeClock()
        val events = mutableListOf<Pair<VolumeButton, PressType>>()
        val processor = ButtonEventProcessor(clock.scheduler, { clock.nowMs }) { btn, type, _ ->
            events.add(btn to type)
        }
        val config = ButtonEventProcessor.Config(doublePressEnabled = true, doublePressThresholdMs = 250L)

        processor.onKeyEvent(VolumeButton.UP, KeyAction.DOWN, 0, false, config)
        clock.advanceBy(60L)
        processor.onKeyEvent(VolumeButton.UP, KeyAction.UP, 0, false, config)

        assertTrue(events.isEmpty())
        clock.advanceBy(260L)
        assertEquals(listOf(VolumeButton.UP to PressType.SINGLE), events)
    }

    @Test
    fun simultaneousButtonPress_cancelsAndPassesThrough() {
        val clock = FakeClock()
        val events = mutableListOf<Pair<VolumeButton, PressType>>()
        val processor = ButtonEventProcessor(clock.scheduler, { clock.nowMs }) { btn, type, _ ->
            events.add(btn to type)
        }
        val config = ButtonEventProcessor.Config()

        assertTrue(processor.onKeyEvent(VolumeButton.DOWN, KeyAction.DOWN, 0, false, config))
        clock.advanceBy(20L)
        // Pressing Volume Up while Volume Down is held cancels remapping
        assertFalse(processor.onKeyEvent(VolumeButton.UP, KeyAction.DOWN, 0, false, config))
        clock.advanceBy(600L)
        assertTrue(events.isEmpty())
    }

    @Test
    fun resetOnAppSwitch_preventsStrayGestureInNewApp() {
        val clock = FakeClock()
        val events = mutableListOf<Pair<VolumeButton, PressType>>()
        val processor = ButtonEventProcessor(clock.scheduler, { clock.nowMs }) { btn, type, _ ->
            events.add(btn to type)
        }
        val config = ButtonEventProcessor.Config(longPressEnabled = true, longPressThresholdMs = 500L)

        processor.onKeyEvent(VolumeButton.DOWN, KeyAction.DOWN, 0, false, config)
        clock.advanceBy(200L)
        processor.reset() // User switched apps mid-press
        clock.advanceBy(500L)
        assertFalse(processor.onKeyEvent(VolumeButton.DOWN, KeyAction.UP, 0, false, config))
        assertTrue(events.isEmpty())
    }

    @Test
    fun canceledKeyUp_doesNotTriggerSwipe() {
        val clock = FakeClock()
        val events = mutableListOf<Pair<VolumeButton, PressType>>()
        val processor = ButtonEventProcessor(clock.scheduler, { clock.nowMs }) { btn, type, _ ->
            events.add(btn to type)
        }
        val config = ButtonEventProcessor.Config()

        processor.onKeyEvent(VolumeButton.DOWN, KeyAction.DOWN, 0, false, config)
        clock.advanceBy(50L)
        assertTrue(processor.onKeyEvent(VolumeButton.DOWN, KeyAction.UP, 0, true, config))
        assertTrue(events.isEmpty())
    }
}
