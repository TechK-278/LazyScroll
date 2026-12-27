package com.lazyscroll.app.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import com.lazyscroll.app.LazyScrollApplication
import com.lazyscroll.app.core.model.ButtonAction
import com.lazyscroll.app.core.model.DiagnosticSnapshot
import com.lazyscroll.app.core.model.PressType
import com.lazyscroll.app.core.utils.AccessibilityHelper
import com.lazyscroll.app.engine.ButtonEventProcessor
import com.lazyscroll.app.engine.ForegroundAppDetector
import com.lazyscroll.app.engine.GestureEngine
import com.lazyscroll.app.engine.VolumeController
import com.lazyscroll.app.optional.bluetooth.BluetoothKeyHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Core Android AccessibilityService for LazyScroll.
 *
 * How it works (for developers learning Android):
 * 1. Android calls [onAccessibilityEvent] when the foreground window changes so we know
 *    whether Instagram, YouTube, another selected app, or our Test Playground is active.
 * 2. Android calls [onKeyEvent] before hardware Volume Up/Down presses reach the app.
 * 3. Returning `true` consumes the key press (stops system volume from changing) and
 *    translates it into a vertical swipe via [GestureEngine.performVerticalSwipe].
 * 4. Returning `false` leaves normal Android volume behaviour completely untouched.
 *
 * Privacy guarantee:
 * - `canRetrieveWindowContent` is FALSE in accessibility_service_config.xml.
 * - No screen text, passwords, messages, or raw key logs are ever read or stored.
 */
class ScrollAccessibilityService : AccessibilityService() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private lateinit var gestureEngine: GestureEngine
    private lateinit var volumeController: VolumeController
    private val foregroundDetector = ForegroundAppDetector()
    private lateinit var buttonProcessor: ButtonEventProcessor

    private val androidScheduler = object : ButtonEventProcessor.Scheduler {
        override fun postDelayed(delayMs: Long, block: () -> Unit): ButtonEventProcessor.Cancellable {
            val runnable = Runnable { block() }
            mainHandler.postDelayed(runnable, delayMs)
            return object : ButtonEventProcessor.Cancellable {
                override fun cancel() {
                    mainHandler.removeCallbacks(runnable)
                }
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        gestureEngine = GestureEngine(this)
        volumeController = VolumeController(this)
        buttonProcessor = ButtonEventProcessor(
            scheduler = androidScheduler,
            clockMs = { SystemClock.elapsedRealtime() },
            onPressDetected = { button, pressType, latencyMs ->
                handleButtonAction(button, pressType, latencyMs)
            }
        )

        ServiceStateBus.gestureDispatcher = { swipeUp, onDone ->
            val settings = ServiceStateBus.settingsSnapshot
            gestureEngine.performVerticalSwipe(
                swipeUp = swipeUp,
                distanceFraction = settings.swipeDistance,
                xFraction = settings.swipeXFraction,
                durationMs = settings.gestureDurationMs,
                cooldownMs = settings.gestureCooldownMs
            ) { result ->
                onDone(result.name)
            }
        }

        // Refresh in-memory snapshot immediately after reconnect/update (off main thread).
        val app = application as? LazyScrollApplication
        if (app != null) {
            serviceScope.launch {
                runCatching { app.container.settingsDataStore.settingsFlow.first() }
                    .onSuccess { ServiceStateBus.updateSettingsSnapshot(it) }
            }
        }

        ServiceStateBus.setServiceConnected(true)
        LazyScrollTileService.requestRefresh(this)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (::buttonProcessor.isInitialized) {
            buttonProcessor.reset()
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
            event.eventType == AccessibilityEvent.TYPE_WINDOWS_CHANGED
        ) {
            val packageChanged = foregroundDetector.onWindowStateChanged(
                packageName = event.packageName?.toString(),
                className = event.className?.toString()
            )
            // Crucial safety rule: cancel any in-progress button hold when switching apps
            if (packageChanged && ::buttonProcessor.isInitialized) {
                buttonProcessor.reset()
            }
        }
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (!::buttonProcessor.isInitialized) return false

        // Safety guard 1: Never interfere during incoming or active phone/VoIP calls.
        if (AccessibilityHelper.isInPhoneCall(this)) {
            buttonProcessor.reset()
            return false
        }

        // Safety guard 2: Never fire gestures when the screen is off or locked.
        if (AccessibilityHelper.isScreenLockedOrOff(this)) {
            buttonProcessor.reset()
            return false
        }

        val settings = ServiceStateBus.settingsSnapshot

        // Optional Bluetooth key learning mode (only inside Settings -> Bluetooth Remote)
        if (ServiceStateBus.learningModeActive.value &&
            event.action == KeyEvent.ACTION_DOWN &&
            event.repeatCount == 0 &&
            BluetoothKeyHelper.isLearnableKey(event.keyCode)
        ) {
            ServiceStateBus.publishLearnedKey(event.keyCode)
            return true
        }

        // Evaluate whether current foreground app allows remapping.
        val evaluation = foregroundDetector.evaluate(
            settings = settings,
            selfPackageName = packageName,
            isPlaygroundActive = ServiceStateBus.isPlaygroundActive.value
        )

        // Optional Bluetooth remote mapped keys (only when enabled & in a valid app context)
        if (settings.bluetoothEnabled &&
            evaluation.shouldRemap &&
            event.keyCode != KeyEvent.KEYCODE_VOLUME_UP &&
            event.keyCode != KeyEvent.KEYCODE_VOLUME_DOWN
        ) {
            val btMapping = settings.bluetoothMappings.firstOrNull { it.keyCode == event.keyCode }
            if (btMapping != null) {
                if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                    executeAction(
                        action = btMapping.action,
                        buttonLabel = btMapping.keyLabel,
                        pressType = PressType.SINGLE,
                        eventLatencyMs = 0L,
                        activeRule = evaluation.activeRule,
                        inPlayground = evaluation.inPlayground,
                        smartModeMatched = evaluation.smartModeMatched
                    )
                }
                return true
            }
        }

        // Handle physical Volume Up / Volume Down keys.
        val button = when (event.keyCode) {
            KeyEvent.KEYCODE_VOLUME_DOWN -> ButtonEventProcessor.VolumeButton.DOWN
            KeyEvent.KEYCODE_VOLUME_UP -> ButtonEventProcessor.VolumeButton.UP
            else -> return false
        }

        if (!evaluation.shouldRemap) {
            buttonProcessor.reset()
            return false
        }

        val action = when (event.action) {
            KeyEvent.ACTION_DOWN -> ButtonEventProcessor.KeyAction.DOWN
            KeyEvent.ACTION_UP -> ButtonEventProcessor.KeyAction.UP
            else -> return false
        }

        val isCanceled = event.isCanceled || (event.flags and KeyEvent.FLAG_CANCELED) != 0

        val config = ButtonEventProcessor.Config(
            longPressEnabled = settings.longPressEnabled,
            longPressThresholdMs = settings.longPressThresholdMs,
            doublePressEnabled = settings.doublePressEnabled,
            doublePressThresholdMs = settings.doublePressThresholdMs
        )

        return buttonProcessor.onKeyEvent(
            button = button,
            action = action,
            repeatCount = event.repeatCount,
            isCanceled = isCanceled,
            config = config
        )
    }

    private fun handleButtonAction(
        button: ButtonEventProcessor.VolumeButton,
        pressType: PressType,
        eventLatencyMs: Long
    ) {
        val settings = ServiceStateBus.settingsSnapshot
        val evaluation = foregroundDetector.evaluate(
            settings = settings,
            selfPackageName = packageName,
            isPlaygroundActive = ServiceStateBus.isPlaygroundActive.value
        )
        if (!evaluation.shouldRemap) return

        val mapping = settings.effectiveMappingFor(
            isVolumeDown = (button == ButtonEventProcessor.VolumeButton.DOWN),
            appRule = evaluation.activeRule
        )
        val action = mapping.actionFor(pressType)

        executeAction(
            action = action,
            buttonLabel = button.label,
            pressType = pressType,
            eventLatencyMs = eventLatencyMs,
            activeRule = evaluation.activeRule,
            inPlayground = evaluation.inPlayground,
            smartModeMatched = evaluation.smartModeMatched
        )
    }

    private fun executeAction(
        action: ButtonAction,
        buttonLabel: String,
        pressType: PressType,
        eventLatencyMs: Long,
        activeRule: com.lazyscroll.app.core.model.AppRule?,
        inPlayground: Boolean,
        smartModeMatched: Boolean
    ) {
        val settings = ServiceStateBus.settingsSnapshot
        val startedAt = SystemClock.elapsedRealtime()
        val durationMs = activeRule?.gestureDurationMs ?: settings.gestureDurationMs
        val distance = activeRule?.swipeDistance ?: settings.swipeDistance
        val xFraction = settings.swipeXFraction
        val cooldownMs = settings.gestureCooldownMs
        val pkg = foregroundDetector.currentPackage.ifBlank { packageName }

        when (action) {
            ButtonAction.SWIPE_UP, ButtonAction.SWIPE_DOWN -> {
                val swipeUp = action == ButtonAction.SWIPE_UP
                publishDiagnostics(
                    DiagnosticSnapshot(
                        lastButton = buttonLabel,
                        lastPressType = pressType.label,
                        lastAction = action.shortLabel,
                        gestureStatus = "Dispatching…",
                        responseTimeMs = eventLatencyMs,
                        foregroundPackage = pkg,
                        smartModeMatched = smartModeMatched,
                        timestampMs = System.currentTimeMillis()
                    )
                )

                gestureEngine.performVerticalSwipe(
                    swipeUp = swipeUp,
                    distanceFraction = distance,
                    xFraction = xFraction,
                    durationMs = durationMs,
                    cooldownMs = cooldownMs
                ) { result ->
                    val statusText = when (result) {
                        GestureEngine.ResultStatus.COMPLETED -> "Completed"
                        GestureEngine.ResultStatus.CANCELLED -> "Cancelled by system"
                        GestureEngine.ResultStatus.REJECTED -> "Rejected (check app restrictions)"
                        GestureEngine.ResultStatus.SKIPPED_COOLDOWN -> "Skipped (cooldown)"
                    }
                    val totalResponse = (SystemClock.elapsedRealtime() - startedAt).coerceAtLeast(0L)
                    publishDiagnostics(
                        DiagnosticSnapshot(
                            lastButton = buttonLabel,
                            lastPressType = pressType.label,
                            lastAction = action.shortLabel,
                            gestureStatus = statusText,
                            responseTimeMs = totalResponse,
                            foregroundPackage = pkg,
                            smartModeMatched = smartModeMatched,
                            timestampMs = System.currentTimeMillis()
                        )
                    )
                    if (result == GestureEngine.ResultStatus.COMPLETED) {
                        performSubtleHaptic(settings.hapticFeedbackEnabled)
                        if (!inPlayground) {
                            recordAnalytics(pkg, swipeUp, settings.analyticsEnabled)
                        }
                    }
                }
            }

            ButtonAction.VOLUME_UP -> {
                volumeController.adjustVolume(increase = true)
                publishDiagnostics(
                    DiagnosticSnapshot(
                        lastButton = buttonLabel,
                        lastPressType = pressType.label,
                        lastAction = action.shortLabel,
                        gestureStatus = "Media volume raised",
                        responseTimeMs = eventLatencyMs,
                        foregroundPackage = pkg,
                        smartModeMatched = smartModeMatched,
                        timestampMs = System.currentTimeMillis()
                    )
                )
            }

            ButtonAction.VOLUME_DOWN -> {
                volumeController.adjustVolume(increase = false)
                publishDiagnostics(
                    DiagnosticSnapshot(
                        lastButton = buttonLabel,
                        lastPressType = pressType.label,
                        lastAction = action.shortLabel,
                        gestureStatus = "Media volume lowered",
                        responseTimeMs = eventLatencyMs,
                        foregroundPackage = pkg,
                        smartModeMatched = smartModeMatched,
                        timestampMs = System.currentTimeMillis()
                    )
                )
            }

            ButtonAction.DOUBLE_TAP_CENTER -> {
                gestureEngine.performDoubleTapCenter(xFraction, cooldownMs) { result ->
                    if (result == GestureEngine.ResultStatus.COMPLETED) {
                        performSubtleHaptic(settings.hapticFeedbackEnabled)
                    }
                    publishDiagnostics(
                        DiagnosticSnapshot(
                            lastButton = buttonLabel,
                            lastPressType = pressType.label,
                            lastAction = action.shortLabel,
                            gestureStatus = if (result == GestureEngine.ResultStatus.COMPLETED) "Double-tap completed" else result.name,
                            responseTimeMs = (SystemClock.elapsedRealtime() - startedAt).coerceAtLeast(0L),
                            foregroundPackage = pkg,
                            smartModeMatched = smartModeMatched,
                            timestampMs = System.currentTimeMillis()
                        )
                    )
                }
            }

            ButtonAction.PAUSE_SCROLLING -> {
                setMasterEnabled(false)
                performSubtleHaptic(settings.hapticFeedbackEnabled)
                publishDiagnostics(
                    DiagnosticSnapshot(
                        lastButton = buttonLabel,
                        lastPressType = pressType.label,
                        lastAction = "Paused",
                        gestureStatus = "LazyScroll paused",
                        responseTimeMs = eventLatencyMs,
                        foregroundPackage = pkg,
                        smartModeMatched = smartModeMatched,
                        timestampMs = System.currentTimeMillis()
                    )
                )
            }

            ButtonAction.RESUME_SCROLLING -> {
                setMasterEnabled(true)
                performSubtleHaptic(settings.hapticFeedbackEnabled)
                publishDiagnostics(
                    DiagnosticSnapshot(
                        lastButton = buttonLabel,
                        lastPressType = pressType.label,
                        lastAction = "Resumed",
                        gestureStatus = "LazyScroll resumed",
                        responseTimeMs = eventLatencyMs,
                        foregroundPackage = pkg,
                        smartModeMatched = smartModeMatched,
                        timestampMs = System.currentTimeMillis()
                    )
                )
            }

            ButtonAction.NONE -> {
                publishDiagnostics(
                    DiagnosticSnapshot(
                        lastButton = buttonLabel,
                        lastPressType = pressType.label,
                        lastAction = "No action",
                        gestureStatus = "Ignored by mapping",
                        responseTimeMs = eventLatencyMs,
                        foregroundPackage = pkg,
                        smartModeMatched = smartModeMatched,
                        timestampMs = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    private fun setMasterEnabled(enabled: Boolean) {
        val app = application as? LazyScrollApplication ?: return
        serviceScope.launch {
            app.container.settingsDataStore.update { it.copy(masterEnabled = enabled) }
        }
    }

    private fun recordAnalytics(pkg: String, swipeUp: Boolean, enabled: Boolean) {
        if (!enabled) return
        val app = application as? LazyScrollApplication ?: return
        serviceScope.launch {
            app.container.analyticsRepository.recordSwipe(
                packageName = pkg,
                isSwipeUp = swipeUp,
                analyticsEnabled = true
            )
        }
    }

    private fun publishDiagnostics(snapshot: DiagnosticSnapshot) {
        ServiceStateBus.updateDiagnostics(snapshot)
    }

    private fun performSubtleHaptic(enabled: Boolean) {
        if (!enabled) return
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = getSystemService(VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(VIBRATOR_SERVICE) as? Vibrator
            } ?: return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(18L, 70))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(18L)
            }
        }
    }

    override fun onInterrupt() {
        if (::buttonProcessor.isInitialized) {
            buttonProcessor.reset()
        }
    }

    override fun onUnbind(intent: Intent?): Boolean {
        cleanupServiceState()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        cleanupServiceState()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun cleanupServiceState() {
        if (::buttonProcessor.isInitialized) {
            buttonProcessor.reset()
        }
        ServiceStateBus.gestureDispatcher = null
        ServiceStateBus.setServiceConnected(false)
        LazyScrollTileService.requestRefresh(this)
    }
}
