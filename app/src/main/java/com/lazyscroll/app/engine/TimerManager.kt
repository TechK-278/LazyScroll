package com.lazyscroll.app.engine

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Coroutine-based sleep timer that counts down cleanly without wake locks
 * or heavy background polling.
 */
class TimerManager(
    private val scope: CoroutineScope,
    private val onExpired: () -> Unit
) {
    data class TimerState(
        val totalSeconds: Long = 0L,
        val remainingSeconds: Long = 0L,
        val isRunning: Boolean = false,
        val isPaused: Boolean = false
    ) {
        val isActive: Boolean get() = remainingSeconds > 0L && (isRunning || isPaused)
        val progress: Float
            get() = if (totalSeconds <= 0L) 0f else (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    }

    private val _state = MutableStateFlow(TimerState())
    val state: StateFlow<TimerState> = _state.asStateFlow()

    private var tickJob: Job? = null

    fun start(durationMinutes: Int) {
        startSeconds((durationMinutes * 60L).coerceAtLeast(1L))
    }

    fun startSeconds(durationSeconds: Long) {
        val safe = durationSeconds.coerceAtLeast(1L)
        tickJob?.cancel()
        _state.value = TimerState(
            totalSeconds = safe,
            remainingSeconds = safe,
            isRunning = true,
            isPaused = false
        )
        launchTicker()
    }

    fun pause() {
        val current = _state.value
        if (!current.isRunning) return
        tickJob?.cancel()
        _state.value = current.copy(isRunning = false, isPaused = true)
    }

    fun resume() {
        val current = _state.value
        if (!current.isPaused || current.remainingSeconds <= 0L) return
        _state.value = current.copy(isRunning = true, isPaused = false)
        launchTicker()
    }

    fun cancel() {
        tickJob?.cancel()
        tickJob = null
        _state.value = TimerState()
    }

    private fun launchTicker() {
        tickJob = scope.launch {
            while (_state.value.isRunning && _state.value.remainingSeconds > 0L) {
                delay(1000L)
                val next = (_state.value.remainingSeconds - 1L).coerceAtLeast(0L)
                if (next == 0L) {
                    _state.value = TimerState()
                    onExpired()
                    break
                } else {
                    _state.value = _state.value.copy(remainingSeconds = next)
                }
            }
        }
    }
}
