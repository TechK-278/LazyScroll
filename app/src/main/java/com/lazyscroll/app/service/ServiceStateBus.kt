package com.lazyscroll.app.service

import com.lazyscroll.app.core.model.DiagnosticSnapshot
import com.lazyscroll.app.core.model.LazyScrollSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Lightweight, process-local StateFlow bridge connecting:
 * - LazyScrollApplication (DataStore snapshot & TimerManager)
 * - ScrollAccessibilityService (runtime connection & live diagnostics)
 * - LazyScrollTileService (Quick Settings sync)
 * - UI ViewModels (status badge, Playground diagnostics, Bluetooth key learning)
 *
 * Keeping an in-memory [settingsSnapshot] guarantees onKeyEvent() performs ZERO disk I/O.
 */
object ServiceStateBus {

    @Volatile
    var settingsSnapshot: LazyScrollSettings = LazyScrollSettings()
        private set

    private val _serviceConnected = MutableStateFlow(false)
    val serviceConnected: StateFlow<Boolean> = _serviceConnected.asStateFlow()

    private val _isPlaygroundActive = MutableStateFlow(false)
    val isPlaygroundActive: StateFlow<Boolean> = _isPlaygroundActive.asStateFlow()

    private val _diagnostics = MutableStateFlow(DiagnosticSnapshot())
    val diagnostics: StateFlow<DiagnosticSnapshot> = _diagnostics.asStateFlow()

    // Bluetooth button-learning mode (temporary, in-memory only)
    private val _learningModeActive = MutableStateFlow(false)
    val learningModeActive: StateFlow<Boolean> = _learningModeActive.asStateFlow()

    private val _lastLearnedKeyCode = MutableStateFlow<Int?>(null)
    val lastLearnedKeyCode: StateFlow<Int?> = _lastLearnedKeyCode.asStateFlow()

    // Live trigger for in-app manual gesture test buttons on Gesture Settings screen
    private val _manualSwipeRequest = MutableStateFlow<Boolean?>(null)
    val manualSwipeRequest: StateFlow<Boolean?> = _manualSwipeRequest.asStateFlow()

    // Callback wired by ScrollAccessibilityService when connected
    @Volatile
    var gestureDispatcher: ((swipeUp: Boolean, onDone: (String) -> Unit) -> Unit)? = null

    fun updateSettingsSnapshot(settings: LazyScrollSettings) {
        settingsSnapshot = settings
    }

    fun setServiceConnected(connected: Boolean) {
        _serviceConnected.value = connected
    }

    fun setPlaygroundActive(active: Boolean) {
        _isPlaygroundActive.value = active
    }

    fun updateDiagnostics(snapshot: DiagnosticSnapshot) {
        _diagnostics.value = snapshot
    }

    fun setLearningMode(active: Boolean) {
        _learningModeActive.value = active
        if (!active) _lastLearnedKeyCode.value = null
    }

    fun publishLearnedKey(keyCode: Int) {
        _lastLearnedKeyCode.value = keyCode
    }

    fun clearLearnedKey() {
        _lastLearnedKeyCode.value = null
    }

    fun requestManualSwipe(swipeUp: Boolean) {
        _manualSwipeRequest.value = swipeUp
    }

    fun consumeManualSwipeRequest() {
        _manualSwipeRequest.value = null
    }
}
