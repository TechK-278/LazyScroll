package com.lazyscroll.app.engine

import com.lazyscroll.app.core.model.PressType

/**
 * Pure-Kotlin state machine for translating physical volume key events into
 * SINGLE, DOUBLE, or LONG press callbacks.
 *
 * Key design choices (beginner-friendly summary):
 * 1. Keeps no Android dependencies so every edge case can be unit-tested with JUnit.
 * 2. Uses an injected [Scheduler] (in production backed by Android Handler; in tests
 *    backed by a fake manual clock) to schedule long-press and double-press timers.
 * 3. When double-press is disabled, SINGLE fires immediately on ACTION_UP (zero lag!).
 * 4. When simultaneous Volume Up + Down presses happen, both pending presses are
 *    cancelled immediately so system shortcuts (like screenshots) are not disrupted.
 * 5. Tracks consumed DOWN keys so matching UP events are always consumed consistently.
 */
class ButtonEventProcessor(
    private val scheduler: Scheduler,
    private val clockMs: () -> Long,
    private val onPressDetected: (button: VolumeButton, pressType: PressType, eventLatencyMs: Long) -> Unit
) {

    enum class VolumeButton(val label: String) {
        UP("Volume Up"),
        DOWN("Volume Down")
    }

    enum class KeyAction {
        DOWN,
        UP
    }

    data class Config(
        val longPressEnabled: Boolean = true,
        val longPressThresholdMs: Long = 500L,
        val doublePressEnabled: Boolean = false,
        val doublePressThresholdMs: Long = 250L
    )

    interface Cancellable {
        fun cancel()
    }

    interface Scheduler {
        fun postDelayed(delayMs: Long, block: () -> Unit): Cancellable
    }

    private data class ActivePress(
        val button: VolumeButton,
        val downTimeMs: Long,
        var longPressFired: Boolean = false,
        var longPressTask: Cancellable? = null
    )

    private var activePress: ActivePress? = null
    private var pendingSingleButton: VolumeButton? = null
    private var pendingSingleDownTimeMs: Long = 0L
    private var pendingSingleTask: Cancellable? = null
    private var lastHandledDownTimeMs: Long = -1L

    /**
     * Handles a single volume key event.
     *
     * @param button Volume Up or Volume Down
     * @param action KeyEvent.ACTION_DOWN or KeyEvent.ACTION_UP mapped to [KeyAction]
     * @param repeatCount KeyEvent.repeatCount (> 0 means auto-repeat while held)
     * @param isCanceled True when KeyEvent.isCanceled or FLAG_CANCELED is set
     * @param config Current immutable timing & feature snapshot
     * @return true if the event should be consumed (blocked from changing system volume)
     */
    fun onKeyEvent(
        button: VolumeButton,
        action: KeyAction,
        repeatCount: Int,
        isCanceled: Boolean,
        config: Config
    ): Boolean {
        val now = clockMs()

        return when (action) {
            KeyAction.DOWN -> handleDown(button, repeatCount, now, config)
            KeyAction.UP -> handleUp(button, isCanceled, now, config)
        }
    }

    private fun handleDown(
        button: VolumeButton,
        repeatCount: Int,
        now: Long,
        config: Config
    ): Boolean {
        // Ignore synthetic key repeat events while holding a button down.
        if (repeatCount > 0) {
            return activePress?.button == button
        }

        // Simultaneous press of BOTH volume buttons (e.g. screenshot/accessibility combo):
        // Cancel everything and let Android handle the combo naturally.
        val existing = activePress
        if (existing != null && existing.button != button) {
            reset()
            return false
        }

        // Duplicate DOWN without UP (defensive guard against noisy hardware events)
        if (existing != null && existing.button == button) {
            return true
        }

        // Guard against impossible double-delivery within the same millisecond tick
        if (now == lastHandledDownTimeMs) {
            return true
        }
        lastHandledDownTimeMs = now

        val press = ActivePress(button = button, downTimeMs = now)
        if (config.longPressEnabled) {
            press.longPressTask = scheduler.postDelayed(config.longPressThresholdMs) {
                // Only fire if this exact press is still active and wasn't cancelled
                if (activePress === press && !press.longPressFired) {
                    press.longPressFired = true
                    clearPendingSingle()
                    val elapsed = (clockMs() - press.downTimeMs).coerceAtLeast(0L)
                    onPressDetected(button, PressType.LONG, elapsed)
                }
            }
        }
        activePress = press
        return true
    }

    private fun handleUp(
        button: VolumeButton,
        isCanceled: Boolean,
        now: Long,
        config: Config
    ): Boolean {
        val press = activePress
        if (press == null || press.button != button) {
            // We did not consume a matching DOWN for this button; don't consume UP either.
            return false
        }

        press.longPressTask?.cancel()
        press.longPressTask = null
        activePress = null

        if (isCanceled) {
            return true
        }

        // Long press already fired while button was held — do NOT fire a trailing swipe!
        if (press.longPressFired) {
            return true
        }

        val elapsed = (now - press.downTimeMs).coerceAtLeast(0L)

        // If double-press is disabled, trigger SINGLE immediately with zero artificial delay.
        if (!config.doublePressEnabled) {
            clearPendingSingle()
            onPressDetected(button, PressType.SINGLE, elapsed)
            return true
        }

        // Double-press detection: if same button was tapped within threshold, fire DOUBLE.
        if (pendingSingleButton == button) {
            val totalLatency = (now - pendingSingleDownTimeMs).coerceAtLeast(0L)
            clearPendingSingle()
            onPressDetected(button, PressType.DOUBLE, totalLatency)
            return true
        }

        // Flush any pending single press on the OTHER button first.
        val previousPending = pendingSingleButton
        if (previousPending != null && previousPending != button) {
            val prevLatency = (now - pendingSingleDownTimeMs).coerceAtLeast(0L)
            clearPendingSingle()
            onPressDetected(previousPending, PressType.SINGLE, prevLatency)
        }

        // Wait up to doublePressThresholdMs to see if a second tap arrives.
        pendingSingleButton = button
        pendingSingleDownTimeMs = press.downTimeMs
        pendingSingleTask = scheduler.postDelayed(config.doublePressThresholdMs) {
            if (pendingSingleButton == button) {
                val finalLatency = (clockMs() - pendingSingleDownTimeMs).coerceAtLeast(0L)
                clearPendingSingle()
                onPressDetected(button, PressType.SINGLE, finalLatency)
            }
        }
        return true
    }

    /**
     * Cancels all pending presses and timers. Called when:
     * - The foreground application changes during a button press
     * - The service is interrupted, disabled, or unbound
     * - The screen locks or a phone call arrives
     * - Both volume buttons are pressed simultaneously
     */
    fun reset() {
        activePress?.longPressTask?.cancel()
        activePress = null
        clearPendingSingle()
    }

    private fun clearPendingSingle() {
        pendingSingleTask?.cancel()
        pendingSingleTask = null
        pendingSingleButton = null
        pendingSingleDownTimeMs = 0L
    }
}
