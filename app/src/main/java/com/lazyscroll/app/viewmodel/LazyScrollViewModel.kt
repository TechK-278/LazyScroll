package com.lazyscroll.app.viewmodel

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.view.accessibility.AccessibilityManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lazyscroll.app.LazyScrollApplication
import com.lazyscroll.app.core.model.AccentPreset
import com.lazyscroll.app.core.model.AnalyticsSummary
import com.lazyscroll.app.core.model.AppRule
import com.lazyscroll.app.core.model.BluetoothKeyMapping
import com.lazyscroll.app.core.model.ButtonAction
import com.lazyscroll.app.core.model.DiagnosticSnapshot
import com.lazyscroll.app.core.model.GesturePreset
import com.lazyscroll.app.core.model.InstalledAppInfo
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.core.model.OperatingMode
import com.lazyscroll.app.core.model.PressType
import com.lazyscroll.app.core.model.ServiceStatus
import com.lazyscroll.app.core.model.ThemeMode
import com.lazyscroll.app.core.utils.AccessibilityHelper
import com.lazyscroll.app.engine.TimerManager
import com.lazyscroll.app.optional.bluetooth.BluetoothKeyHelper
import com.lazyscroll.app.service.ServiceStateBus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Primary ViewModel coordinating LazyScroll settings, real Android permission state,
 * installed apps list, analytics, sleep timer, and diagnostic telemetry.
 */
class LazyScrollViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as LazyScrollApplication
    private val container = app.container

    val settings: StateFlow<LazyScrollSettings> = container.settingsDataStore.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LazyScrollSettings()
        )

    private val _settingsLoaded = MutableStateFlow(false)
    val settingsLoaded: StateFlow<Boolean> = _settingsLoaded.asStateFlow()

    val analytics: StateFlow<AnalyticsSummary> = container.analyticsRepository.summaryFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AnalyticsSummary()
        )

    val timerState: StateFlow<TimerManager.TimerState> = container.timerManager.state

    val diagnostics: StateFlow<DiagnosticSnapshot> = ServiceStateBus.diagnostics
    val learningModeActive: StateFlow<Boolean> = ServiceStateBus.learningModeActive
    val lastLearnedKeyCode: StateFlow<Int?> = ServiceStateBus.lastLearnedKeyCode

    private val _permissionEnabled = MutableStateFlow(AccessibilityHelper.isAccessibilityServiceEnabled(app))
    val permissionEnabled: StateFlow<Boolean> = _permissionEnabled.asStateFlow()

    private val _conflictingServices = MutableStateFlow<List<String>>(emptyList())
    val conflictingServices: StateFlow<List<String>> = _conflictingServices.asStateFlow()

    private val _batteryOptimized = MutableStateFlow(!AccessibilityHelper.isIgnoringBatteryOptimizations(app))
    val batteryOptimized: StateFlow<Boolean> = _batteryOptimized.asStateFlow()

    private val _cameraPermissionGranted = MutableStateFlow(
        ContextCompat.checkSelfPermission(app, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    )
    val cameraPermissionGranted: StateFlow<Boolean> = _cameraPermissionGranted.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    private val _isScanningApps = MutableStateFlow(false)
    val isScanningApps: StateFlow<Boolean> = _isScanningApps.asStateFlow()

    val serviceStatus: StateFlow<ServiceStatus> = combine(
        settings,
        _permissionEnabled,
        ServiceStateBus.serviceConnected
    ) { currentSettings, hasPermission, isConnected ->
        when {
            !hasPermission -> ServiceStatus.WAITING_FOR_PERMISSION
            !isConnected -> ServiceStatus.UNAVAILABLE
            currentSettings.masterEnabled -> ServiceStatus.ACTIVE
            else -> ServiceStatus.PAUSED
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ServiceStatus.WAITING_FOR_PERMISSION
    )

    private val accessibilityManager =
        app.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager

    private val accessibilityStateListener =
        AccessibilityManager.AccessibilityStateChangeListener {
            refreshEnvironmentStatus()
        }

    init {
        accessibilityManager?.addAccessibilityStateChangeListener(accessibilityStateListener)
        viewModelScope.launch {
            container.settingsDataStore.settingsFlow.collect {
                _settingsLoaded.value = true
            }
        }
        refreshEnvironmentStatus()
        refreshInstalledApps()
    }

    override fun onCleared() {
        accessibilityManager?.removeAccessibilityStateChangeListener(accessibilityStateListener)
        super.onCleared()
    }

    fun refreshEnvironmentStatus() {
        _permissionEnabled.value = AccessibilityHelper.isAccessibilityServiceEnabled(app)
        _conflictingServices.value = AccessibilityHelper.getConflictingKeyFilterServices(app)
        _batteryOptimized.value = !AccessibilityHelper.isIgnoringBatteryOptimizations(app)
        _cameraPermissionGranted.value =
            ContextCompat.checkSelfPermission(app, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _isScanningApps.value = true
            _installedApps.value = container.appsScanner.scanInstalledApps()
            _isScanningApps.value = false
        }
    }

    fun loadAppIcon(packageName: String): Drawable? = container.appsScanner.loadAppIcon(packageName)

    fun completeOnboarding() {
        updateSettings { it.copy(onboardingCompleted = true) }
    }

    fun setPermissionConsentGiven(given: Boolean) {
        updateSettings { it.copy(permissionConsentGiven = given) }
    }

    fun openAccessibilitySettingsWithConsent() {
        updateSettings { it.copy(permissionConsentGiven = true) }
        AccessibilityHelper.openAccessibilitySettings(app)
    }

    fun toggleMasterEnabled() {
        val current = settings.value
        val hasPerm = AccessibilityHelper.isAccessibilityServiceEnabled(app)
        _permissionEnabled.value = hasPerm
        if (!hasPerm) return
        updateSettings { it.copy(masterEnabled = !current.masterEnabled) }
    }

    fun setMasterEnabled(enabled: Boolean) {
        updateSettings { it.copy(masterEnabled = enabled) }
    }

    // --- App Manager actions ---

    fun toggleAppEnabled(packageName: String, enabled: Boolean) {
        updateSettings { current ->
            val updated = current.appRules.toMutableMap()
            val existing = updated[packageName] ?: AppRule(packageName = packageName)
            updated[packageName] = existing.copy(enabled = enabled)
            current.copy(appRules = updated)
        }
    }

    fun selectAllSuggestedApps() {
        val suggested = _installedApps.value.filter { it.isSuggested }.map { it.packageName }
        updateSettings { current ->
            val updated = current.appRules.toMutableMap()
            suggested.forEach { pkg ->
                val existing = updated[pkg] ?: AppRule(packageName = pkg)
                updated[pkg] = existing.copy(enabled = true)
            }
            current.copy(appRules = updated)
        }
    }

    fun updateAppRule(rule: AppRule) {
        updateSettings { current ->
            val updated = current.appRules.toMutableMap()
            updated[rule.packageName] = rule
            current.copy(appRules = updated)
        }
    }

    fun resetAppRuleToDefaults(packageName: String) {
        updateSettings { current ->
            val updated = current.appRules.toMutableMap()
            val keepEnabled = updated[packageName]?.enabled ?: true
            updated[packageName] = AppRule(
                packageName = packageName,
                enabled = keepEnabled,
                mode = OperatingMode.APP_WIDE
            )
            current.copy(appRules = updated)
        }
    }

    // --- Button & Gesture customization ---

    fun setButtonAction(isVolumeDown: Boolean, pressType: PressType, action: ButtonAction) {
        updateSettings { current ->
            if (isVolumeDown) {
                val m = current.volumeDownMapping
                val updated = when (pressType) {
                    PressType.SINGLE -> m.copy(singlePress = action)
                    PressType.DOUBLE -> m.copy(doublePress = action)
                    PressType.LONG -> m.copy(longPress = action)
                }
                current.copy(volumeDownMapping = updated)
            } else {
                val m = current.volumeUpMapping
                val updated = when (pressType) {
                    PressType.SINGLE -> m.copy(singlePress = action)
                    PressType.DOUBLE -> m.copy(doublePress = action)
                    PressType.LONG -> m.copy(longPress = action)
                }
                current.copy(volumeUpMapping = updated)
            }
        }
    }

    fun setReverseDirection(reversed: Boolean) {
        updateSettings { it.copy(reverseDirection = reversed) }
    }

    fun setDoublePressEnabled(enabled: Boolean) {
        updateSettings { it.copy(doublePressEnabled = enabled) }
    }

    fun setLongPressEnabled(enabled: Boolean) {
        updateSettings { it.copy(longPressEnabled = enabled) }
    }

    fun setLongPressThreshold(ms: Long) {
        updateSettings { it.copy(longPressThresholdMs = ms) }
    }

    fun setDoublePressThreshold(ms: Long) {
        updateSettings { it.copy(doublePressThresholdMs = ms) }
    }

    fun resetButtonMappings() {
        val defaults = LazyScrollSettings()
        updateSettings { current ->
            current.copy(
                volumeDownMapping = defaults.volumeDownMapping,
                volumeUpMapping = defaults.volumeUpMapping,
                reverseDirection = defaults.reverseDirection,
                doublePressEnabled = defaults.doublePressEnabled,
                longPressEnabled = defaults.longPressEnabled,
                longPressThresholdMs = defaults.longPressThresholdMs,
                doublePressThresholdMs = defaults.doublePressThresholdMs
            )
        }
    }

    fun applyGesturePreset(preset: GesturePreset) {
        updateSettings {
            it.copy(
                gestureDurationMs = preset.durationMs,
                swipeDistance = preset.distance,
                gestureCooldownMs = preset.cooldownMs
            )
        }
    }

    fun setGestureDuration(ms: Long) {
        updateSettings { it.copy(gestureDurationMs = ms) }
    }

    fun setSwipeDistance(distance: Float) {
        updateSettings { it.copy(swipeDistance = distance) }
    }

    fun setSwipeXFraction(xFraction: Float) {
        updateSettings { it.copy(swipeXFraction = xFraction) }
    }

    fun setGestureCooldown(ms: Long) {
        updateSettings { it.copy(gestureCooldownMs = ms) }
    }

    fun resetGestureSettings() {
        val defaults = LazyScrollSettings()
        updateSettings {
            it.copy(
                gestureDurationMs = defaults.gestureDurationMs,
                swipeDistance = defaults.swipeDistance,
                swipeXFraction = defaults.swipeXFraction,
                gestureCooldownMs = defaults.gestureCooldownMs
            )
        }
    }

    fun dispatchTestSwipe(swipeUp: Boolean, onResult: (String) -> Unit) {
        val dispatcher = ServiceStateBus.gestureDispatcher
        if (dispatcher == null) {
            onResult("Enable Accessibility Service first to dispatch real gestures.")
        } else {
            dispatcher(swipeUp, onResult)
        }
    }

    // --- Playground lifecycle ---

    fun setPlaygroundActive(active: Boolean) {
        ServiceStateBus.setPlaygroundActive(active)
    }

    // --- Sleep Timer ---

    fun startSleepTimer(minutes: Int) {
        container.timerManager.start(minutes)
    }

    fun pauseSleepTimer() = container.timerManager.pause()
    fun resumeSleepTimer() = container.timerManager.resume()
    fun cancelSleepTimer() = container.timerManager.cancel()

    fun setSleepTimerNotify(enabled: Boolean) {
        updateSettings { it.copy(sleepTimerNotifyEnabled = enabled) }
    }

    // --- Bed Mode ---

    fun toggleBedMode(enabled: Boolean) {
        updateSettings { current ->
            if (enabled) {
                current.copy(
                    bedModeEnabled = true,
                    themeMode = ThemeMode.DARK,
                    reducedAnimations = true,
                    gestureDurationMs = 300L,
                    gestureCooldownMs = 360L
                )
            } else {
                current.copy(bedModeEnabled = false)
            }
        }
    }

    // --- Theme, Privacy & Settings ---

    fun setThemeMode(mode: ThemeMode) = updateSettings { it.copy(themeMode = mode) }
    fun setDynamicColorEnabled(enabled: Boolean) = updateSettings { it.copy(dynamicColorEnabled = enabled) }
    fun setOledBlackEnabled(enabled: Boolean) = updateSettings { it.copy(oledBlackEnabled = enabled) }
    fun setAccentPreset(preset: AccentPreset) = updateSettings { it.copy(accentPreset = preset) }
    fun setCustomAccentHue(hue: Float) = updateSettings { it.copy(customAccentHue = hue.coerceIn(0f, 360f)) }
    fun setReducedAnimations(enabled: Boolean) = updateSettings { it.copy(reducedAnimations = enabled) }

    fun resetAppearancePreferences() {
        updateSettings {
            it.copy(
                themeMode = ThemeMode.SYSTEM,
                dynamicColorEnabled = true,
                oledBlackEnabled = false,
                accentPreset = AccentPreset.SAGE,
                customAccentHue = 145f,
                reducedAnimations = false
            )
        }
    }
    fun setHapticFeedback(enabled: Boolean) = updateSettings { it.copy(hapticFeedbackEnabled = enabled) }
    fun setAnalyticsEnabled(enabled: Boolean) = updateSettings {
        it.copy(
            analyticsEnabled = enabled,
            analyticsConsentVersion = LazyScrollSettings.CURRENT_ANALYTICS_CONSENT_VERSION
        )
    }

    fun clearAnalytics() {
        viewModelScope.launch { container.analyticsRepository.clearAll() }
    }

    /**
     * Resets user preferences to defaults while preserving analytics opt-in choice
     * and onboarding completion state.
     */
    fun resetPreferencesOnly() {
        updateSettings { current ->
            val defaults = LazyScrollSettings()
            defaults.copy(
                onboardingCompleted = current.onboardingCompleted,
                permissionConsentGiven = current.permissionConsentGiven,
                analyticsEnabled = current.analyticsEnabled
            )
        }
    }

    fun disableLazyScroll() {
        container.timerManager.cancel()
        updateSettings { it.copy(masterEnabled = false, bluetoothEnabled = false) }
    }

    fun clearAllLocalData() {
        viewModelScope.launch {
            container.timerManager.cancel()
            container.analyticsRepository.clearAll()
            container.settingsDataStore.clearAllLocalSettings()
        }
    }

    // --- Optional Bluetooth Remote ---

    fun setBluetoothEnabled(enabled: Boolean) = updateSettings { it.copy(bluetoothEnabled = enabled) }

    fun setBluetoothLearningMode(active: Boolean) {
        ServiceStateBus.setLearningMode(active)
    }

    fun saveBluetoothMapping(keyCode: Int, action: ButtonAction) {
        val label = BluetoothKeyHelper.readableKeyName(keyCode)
        updateSettings { current ->
            val filtered = current.bluetoothMappings.filterNot { it.keyCode == keyCode }
            current.copy(
                bluetoothMappings = filtered + BluetoothKeyMapping(keyCode, label, action)
            )
        }
        ServiceStateBus.clearLearnedKey()
        ServiceStateBus.setLearningMode(false)
    }

    fun removeBluetoothMapping(keyCode: Int) {
        updateSettings { current ->
            current.copy(
                bluetoothMappings = current.bluetoothMappings.filterNot { it.keyCode == keyCode }
            )
        }
    }

    // --- Optional Head Gesture Control ---

    fun setHeadGestureSensitivity(sensitivity: Float) =
        updateSettings { it.copy(headGestureSensitivity = sensitivity) }

    fun setHeadGestureCooldown(ms: Long) =
        updateSettings { it.copy(headGestureCooldownMs = ms) }

    fun setHeadGestureReverse(reverse: Boolean) =
        updateSettings { it.copy(headGestureReverse = reverse) }

    private fun updateSettings(transform: (LazyScrollSettings) -> LazyScrollSettings) {
        viewModelScope.launch {
            container.settingsDataStore.update(transform)
        }
    }
}
