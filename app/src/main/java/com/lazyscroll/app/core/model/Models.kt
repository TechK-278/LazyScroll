package com.lazyscroll.app.core.model

import com.lazyscroll.app.core.constants.LazyScrollConstants

/**
 * Actions that can be assigned to a physical volume button press or external remote key.
 * LazyScroll intentionally excludes likes, comments, follows, or any content interaction.
 */
enum class ButtonAction(
    val label: String,
    val shortLabel: String,
    val description: String
) {
    SWIPE_UP(
        label = "Swipe Up (Next video)",
        shortLabel = "Next video",
        description = "Scrolls upward to reveal the next reel or short."
    ),
    SWIPE_DOWN(
        label = "Swipe Down (Previous video)",
        shortLabel = "Previous video",
        description = "Scrolls downward to return to the previous video."
    ),
    VOLUME_UP(
        label = "Increase media volume",
        shortLabel = "Volume +",
        description = "Raises media volume by one normal step."
    ),
    VOLUME_DOWN(
        label = "Decrease media volume",
        shortLabel = "Volume −",
        description = "Lowers media volume by one normal step."
    ),
    PAUSE_SCROLLING(
        label = "Pause LazyScroll",
        shortLabel = "Pause",
        description = "Temporarily pauses remapping so volume buttons act normally."
    ),
    RESUME_SCROLLING(
        label = "Resume LazyScroll",
        shortLabel = "Resume",
        description = "Turns remapping back on."
    ),
    DOUBLE_TAP_CENTER(
        label = "Double-tap center",
        shortLabel = "Double-tap",
        description = "Optional user-configured quick double-tap at the swipe anchor point."
    ),
    NONE(
        label = "No action",
        shortLabel = "Off",
        description = "Ignores this press gesture."
    )
}

/**
 * Press types recognized by ButtonEventProcessor.
 */
enum class PressType(val label: String) {
    SINGLE("Single press"),
    DOUBLE("Double press"),
    LONG("Long press")
}

/**
 * How LazyScroll decides whether button remapping should be active in a selected app.
 */
enum class OperatingMode(val label: String, val description: String) {
    APP_WIDE(
        label = "App-wide mode",
        description = "Active anywhere inside this app while LazyScroll is turned on."
    ),
    SMART_MODE(
        label = "Smart mode (Experimental)",
        description = "Attempts to detect vertical video screens using limited window metadata. Passes normal volume when uncertain."
    )
}

enum class ThemeMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System")
}

/**
 * Curated, restrained accent palettes inspired by Pixel Settings, Digital Wellbeing,
 * and Nothing OS. Supports Material You dynamic colours (default on Android 12+)
 * and a user-selectable custom hue.
 */
enum class AccentPreset(
    val label: String,
    val darkHex: Long,
    val lightHex: Long
) {
    MONOCHROME("Monochrome", 0xFFE6E6E6, 0xFF1E1F22),
    SAGE("Sage Green", 0xFF9AC7A5, 0xFF3E6B4C),
    OCEAN("Ocean Blue", 0xFF8AB9D9, 0xFF2B6284),
    TERRACOTTA("Terracotta", 0xFFE0A48C, 0xFF9C5138),
    GRAPHITE("Graphite", 0xFFB0B7C3, 0xFF47505E),
    CUSTOM("Custom", 0xFF9AC7A5, 0xFF3E6B4C);

    companion object {
        /**
         * Safely maps legacy v1 enum names (VIOLET, CYAN, MINT, AMBER) to the
         * redesigned restrained palette so upgrading users never lose preferences.
         */
        fun fromStoredName(raw: String?): AccentPreset {
            return when (raw) {
                "MONOCHROME" -> MONOCHROME
                "SAGE", "MINT" -> SAGE
                "OCEAN", "CYAN" -> OCEAN
                "TERRACOTTA", "AMBER" -> TERRACOTTA
                "GRAPHITE", "VIOLET" -> GRAPHITE
                "CUSTOM" -> CUSTOM
                else -> SAGE
            }
        }
    }
}

/**
 * Honest runtime status shown across the Home dashboard and Quick Settings Tile.
 */
enum class ServiceStatus(val title: String, val subtitle: String) {
    ACTIVE(
        title = "LazyScroll is active",
        subtitle = "Volume buttons are ready in your selected apps."
    ),
    PAUSED(
        title = "LazyScroll is paused",
        subtitle = "Volume buttons control media volume normally."
    ),
    WAITING_FOR_PERMISSION(
        title = "Accessibility access needed",
        subtitle = "Grant permission in Android Settings to enable scrolling."
    ),
    DISABLED(
        title = "Service turned off",
        subtitle = "LazyScroll is off. Volume buttons behave normally."
    ),
    UNAVAILABLE(
        title = "Service unavailable",
        subtitle = "Reconnect LazyScroll in Android Accessibility Settings."
    )
}

enum class GesturePreset(
    val label: String,
    val durationMs: Long,
    val distance: Float,
    val cooldownMs: Long
) {
    SLOW("Slow", 340L, 0.56f, 420L),
    NORMAL("Normal", 220L, 0.50f, 300L),
    FAST("Fast", 140L, 0.44f, 200L)
}

/**
 * Per-button action mapping for single, double, and long presses.
 */
data class ButtonMapping(
    val singlePress: ButtonAction,
    val doublePress: ButtonAction = ButtonAction.NONE,
    val longPress: ButtonAction
) {
    fun actionFor(type: PressType): ButtonAction = when (type) {
        PressType.SINGLE -> singlePress
        PressType.DOUBLE -> doublePress
        PressType.LONG -> longPress
    }
}

/**
 * Per-application configuration rule. Null overrides inherit from global defaults.
 */
data class AppRule(
    val packageName: String,
    val enabled: Boolean = true,
    val mode: OperatingMode = OperatingMode.APP_WIDE,
    val reverseDirection: Boolean? = null,
    val gestureDurationMs: Long? = null,
    val swipeDistance: Float? = null,
    val volumeDownSingle: ButtonAction? = null,
    val volumeUpSingle: ButtonAction? = null
)

/**
 * Optional mapping for an external Bluetooth HID remote / keyboard keyCode.
 */
data class BluetoothKeyMapping(
    val keyCode: Int,
    val keyLabel: String,
    val action: ButtonAction
)

/**
 * Complete immutable settings snapshot persisted in DataStore and cached in memory
 * for zero-IO key handling inside ScrollAccessibilityService.
 */
data class LazyScrollSettings(
    val onboardingCompleted: Boolean = false,
    val masterEnabled: Boolean = false,
    val permissionConsentGiven: Boolean = false,
    val bedModeEnabled: Boolean = false,

    // Button mappings
    val volumeDownMapping: ButtonMapping = ButtonMapping(
        singlePress = LazyScrollConstants.DEFAULT_VOL_DOWN_SINGLE,
        doublePress = LazyScrollConstants.DEFAULT_DOUBLE_PRESS,
        longPress = LazyScrollConstants.DEFAULT_VOL_DOWN_LONG
    ),
    val volumeUpMapping: ButtonMapping = ButtonMapping(
        singlePress = LazyScrollConstants.DEFAULT_VOL_UP_SINGLE,
        doublePress = LazyScrollConstants.DEFAULT_DOUBLE_PRESS,
        longPress = LazyScrollConstants.DEFAULT_VOL_UP_LONG
    ),
    val reverseDirection: Boolean = false,
    val doublePressEnabled: Boolean = false,
    val longPressEnabled: Boolean = true,

    // Timings
    val longPressThresholdMs: Long = LazyScrollConstants.DEFAULT_LONG_PRESS_MS,
    val doublePressThresholdMs: Long = LazyScrollConstants.DEFAULT_DOUBLE_PRESS_MS,
    val gestureDurationMs: Long = LazyScrollConstants.DEFAULT_GESTURE_DURATION_MS,
    val gestureCooldownMs: Long = LazyScrollConstants.DEFAULT_GESTURE_COOLDOWN_MS,

    // Gesture geometry
    val swipeDistance: Float = LazyScrollConstants.DEFAULT_SWIPE_DISTANCE,
    val swipeXFraction: Float = LazyScrollConstants.DEFAULT_SWIPE_X_FRACTION,

    // Feedback & privacy
    val hapticFeedbackEnabled: Boolean = true,
    val analyticsEnabled: Boolean = false,
    val analyticsConsentVersion: Int = 0,
    val sleepTimerNotifyEnabled: Boolean = true,

    // Appearance
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColorEnabled: Boolean = true,
    val oledBlackEnabled: Boolean = false,
    val accentPreset: AccentPreset = AccentPreset.SAGE,
    val customAccentHue: Float = 145f,
    val reducedAnimations: Boolean = false,

    // Selected apps & overrides
    val appRules: Map<String, AppRule> = emptyMap(),

    // Optional Bluetooth remote support
    val bluetoothEnabled: Boolean = false,
    val bluetoothMappings: List<BluetoothKeyMapping> = emptyList(),

    // Optional Head Gesture Control (off by default, isolated)
    val headGestureSensitivity: Float = 0.55f,
    val headGestureCooldownMs: Long = 900L,
    val headGestureReverse: Boolean = false
) {
    /**
     * Resolves the effective ButtonMapping for Volume Down or Volume Up,
     * applying both reverse-direction and any per-app override cleanly.
     */
    fun effectiveMappingFor(isVolumeDown: Boolean, appRule: AppRule?): ButtonMapping {
        val base = if (isVolumeDown) volumeDownMapping else volumeUpMapping
        val shouldReverse = appRule?.reverseDirection ?: reverseDirection

        val overrideSingle = if (isVolumeDown) appRule?.volumeDownSingle else appRule?.volumeUpSingle
        var single = overrideSingle ?: base.singlePress

        if (shouldReverse && overrideSingle == null) {
            single = when (single) {
                ButtonAction.SWIPE_UP -> ButtonAction.SWIPE_DOWN
                ButtonAction.SWIPE_DOWN -> ButtonAction.SWIPE_UP
                else -> single
            }
        }

        return base.copy(
            singlePress = single,
            doublePress = if (doublePressEnabled) base.doublePress else ButtonAction.NONE,
            longPress = if (longPressEnabled) base.longPress else ButtonAction.NONE
        )
    }

    companion object {
        /**
         * Increment whenever analytics consent must be explicitly re-confirmed.
         * Installations written before v1 (when analytics defaulted to true) are
         * migrated safely to disabled without losing any other preferences.
         */
        const val CURRENT_ANALYTICS_CONSENT_VERSION = 1

        fun isAnalyticsConsented(rawEnabled: Boolean, storedConsentVersion: Int): Boolean {
            return rawEnabled && storedConsentVersion >= CURRENT_ANALYTICS_CONSENT_VERSION
        }
    }
}

/**
 * Live diagnostic telemetry shown only inside Test Playground (in-memory, never persisted).
 */
data class DiagnosticSnapshot(
    val lastButton: String = "None",
    val lastPressType: String = "—",
    val lastAction: String = "—",
    val gestureStatus: String = "Waiting for button press",
    val responseTimeMs: Long? = null,
    val foregroundPackage: String = "",
    val smartModeMatched: Boolean = false,
    val timestampMs: Long = 0L
)

/**
 * Metadata for an installed app shown in Application Manager.
 */
data class InstalledAppInfo(
    val packageName: String,
    val appName: String,
    val isSuggested: Boolean,
    val compatibilityHint: String,
    val compatibilityNote: String
)

/**
 * Aggregated analytics snapshot emitted from Room database.
 */
data class DailyCount(
    val dateKey: String,
    val label: String,
    val swipeUpCount: Int,
    val swipeDownCount: Int
) {
    val total: Int get() = swipeUpCount + swipeDownCount
}

data class AnalyticsSummary(
    val totalSwipes: Int = 0,
    val todaySwipes: Int = 0,
    val weeklySwipes: Int = 0,
    val totalNextCount: Int = 0,
    val totalPreviousCount: Int = 0,
    val totalActiveDurationSec: Long = 0L,
    val dailySeries: List<DailyCount> = emptyList()
)
