package com.lazyscroll.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lazyscroll.app.core.constants.LazyScrollConstants
import com.lazyscroll.app.core.model.AccentPreset
import com.lazyscroll.app.core.model.AppRule
import com.lazyscroll.app.core.model.BluetoothKeyMapping
import com.lazyscroll.app.core.model.ButtonAction
import com.lazyscroll.app.core.model.ButtonMapping
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.core.model.OperatingMode
import com.lazyscroll.app.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.lazyScrollDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lazyscroll_settings"
)

/**
 * Persists all user preferences locally using AndroidX Preferences DataStore.
 * Uses built-in org.json to serialize small lists (per-app rules & external remote mappings)
 * without pulling in an extra serialization dependency.
 */
class SettingsDataStore(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val MASTER_ENABLED = booleanPreferencesKey("master_enabled")
        val PERMISSION_CONSENT_GIVEN = booleanPreferencesKey("permission_consent_given")
        val BED_MODE_ENABLED = booleanPreferencesKey("bed_mode_enabled")

        val VOL_DOWN_SINGLE = stringPreferencesKey("vol_down_single")
        val VOL_DOWN_DOUBLE = stringPreferencesKey("vol_down_double")
        val VOL_DOWN_LONG = stringPreferencesKey("vol_down_long")
        val VOL_UP_SINGLE = stringPreferencesKey("vol_up_single")
        val VOL_UP_DOUBLE = stringPreferencesKey("vol_up_double")
        val VOL_UP_LONG = stringPreferencesKey("vol_up_long")

        val REVERSE_DIRECTION = booleanPreferencesKey("reverse_direction")
        val DOUBLE_PRESS_ENABLED = booleanPreferencesKey("double_press_enabled")
        val LONG_PRESS_ENABLED = booleanPreferencesKey("long_press_enabled")

        val LONG_PRESS_MS = longPreferencesKey("long_press_ms")
        val DOUBLE_PRESS_MS = longPreferencesKey("double_press_ms")
        val GESTURE_DURATION_MS = longPreferencesKey("gesture_duration_ms")
        val GESTURE_COOLDOWN_MS = longPreferencesKey("gesture_cooldown_ms")

        val SWIPE_DISTANCE = floatPreferencesKey("swipe_distance")
        val SWIPE_X_FRACTION = floatPreferencesKey("swipe_x_fraction")

        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val ANALYTICS_ENABLED = booleanPreferencesKey("analytics_enabled")
        val ANALYTICS_CONSENT_VERSION = intPreferencesKey("analytics_consent_version")
        val SLEEP_TIMER_NOTIFY = booleanPreferencesKey("sleep_timer_notify")

        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR_ENABLED = booleanPreferencesKey("dynamic_color_enabled")
        val OLED_BLACK_ENABLED = booleanPreferencesKey("oled_black_enabled")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val CUSTOM_ACCENT_HUE = floatPreferencesKey("custom_accent_hue")
        val REDUCED_ANIMATIONS = booleanPreferencesKey("reduced_animations")

        val APP_RULES_JSON = stringPreferencesKey("app_rules_json")

        val BLUETOOTH_ENABLED = booleanPreferencesKey("bluetooth_enabled")
        val BLUETOOTH_MAPPINGS_JSON = stringPreferencesKey("bluetooth_mappings_json")

        val HEAD_SENSITIVITY = floatPreferencesKey("head_sensitivity")
        val HEAD_COOLDOWN_MS = longPreferencesKey("head_cooldown_ms")
        val HEAD_REVERSE = booleanPreferencesKey("head_reverse")
    }

    val settingsFlow: Flow<LazyScrollSettings> = context.lazyScrollDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs -> prefs.toSettings() }

    suspend fun update(transform: (LazyScrollSettings) -> LazyScrollSettings) {
        context.lazyScrollDataStore.edit { prefs ->
            val current = prefs.toSettings()
            val updated = transform(current)
            prefs.applySettings(updated)
        }
    }

    suspend fun clearAllLocalSettings() {
        context.lazyScrollDataStore.edit { it.clear() }
    }

    private fun Preferences.toSettings(): LazyScrollSettings {
        val defaults = LazyScrollSettings()
        val volDown = ButtonMapping(
            singlePress = parseEnum(this[Keys.VOL_DOWN_SINGLE], defaults.volumeDownMapping.singlePress),
            doublePress = parseEnum(this[Keys.VOL_DOWN_DOUBLE], defaults.volumeDownMapping.doublePress),
            longPress = parseEnum(this[Keys.VOL_DOWN_LONG], defaults.volumeDownMapping.longPress)
        )
        val volUp = ButtonMapping(
            singlePress = parseEnum(this[Keys.VOL_UP_SINGLE], defaults.volumeUpMapping.singlePress),
            doublePress = parseEnum(this[Keys.VOL_UP_DOUBLE], defaults.volumeUpMapping.doublePress),
            longPress = parseEnum(this[Keys.VOL_UP_LONG], defaults.volumeUpMapping.longPress)
        )

        val storedAppRules = this[Keys.APP_RULES_JSON]
        val appRules = if (storedAppRules == null) {
            // Default to Instagram & YouTube pre-selected (user can toggle anytime)
            mapOf(
                "com.instagram.android" to AppRule("com.instagram.android", enabled = true),
                "com.google.android.youtube" to AppRule("com.google.android.youtube", enabled = true)
            )
        } else {
            decodeAppRules(storedAppRules)
        }

        return LazyScrollSettings(
            onboardingCompleted = this[Keys.ONBOARDING_COMPLETED] ?: false,
            masterEnabled = this[Keys.MASTER_ENABLED] ?: false,
            permissionConsentGiven = this[Keys.PERMISSION_CONSENT_GIVEN] ?: false,
            bedModeEnabled = this[Keys.BED_MODE_ENABLED] ?: false,
            volumeDownMapping = volDown,
            volumeUpMapping = volUp,
            reverseDirection = this[Keys.REVERSE_DIRECTION] ?: false,
            doublePressEnabled = this[Keys.DOUBLE_PRESS_ENABLED] ?: false,
            longPressEnabled = this[Keys.LONG_PRESS_ENABLED] ?: true,
            longPressThresholdMs = (this[Keys.LONG_PRESS_MS] ?: LazyScrollConstants.DEFAULT_LONG_PRESS_MS)
                .coerceIn(LazyScrollConstants.MIN_LONG_PRESS_MS, LazyScrollConstants.MAX_LONG_PRESS_MS),
            doublePressThresholdMs = (this[Keys.DOUBLE_PRESS_MS] ?: LazyScrollConstants.DEFAULT_DOUBLE_PRESS_MS)
                .coerceIn(LazyScrollConstants.MIN_DOUBLE_PRESS_MS, LazyScrollConstants.MAX_DOUBLE_PRESS_MS),
            gestureDurationMs = (this[Keys.GESTURE_DURATION_MS] ?: LazyScrollConstants.DEFAULT_GESTURE_DURATION_MS)
                .coerceIn(LazyScrollConstants.MIN_GESTURE_DURATION_MS, LazyScrollConstants.MAX_GESTURE_DURATION_MS),
            gestureCooldownMs = (this[Keys.GESTURE_COOLDOWN_MS] ?: LazyScrollConstants.DEFAULT_GESTURE_COOLDOWN_MS)
                .coerceIn(LazyScrollConstants.MIN_GESTURE_COOLDOWN_MS, LazyScrollConstants.MAX_GESTURE_COOLDOWN_MS),
            swipeDistance = (this[Keys.SWIPE_DISTANCE] ?: LazyScrollConstants.DEFAULT_SWIPE_DISTANCE)
                .coerceIn(LazyScrollConstants.MIN_SWIPE_DISTANCE, LazyScrollConstants.MAX_SWIPE_DISTANCE),
            swipeXFraction = (this[Keys.SWIPE_X_FRACTION] ?: LazyScrollConstants.DEFAULT_SWIPE_X_FRACTION)
                .coerceIn(LazyScrollConstants.MIN_SWIPE_X_FRACTION, LazyScrollConstants.MAX_SWIPE_X_FRACTION),
            hapticFeedbackEnabled = this[Keys.HAPTIC_ENABLED] ?: true,
            analyticsEnabled = LazyScrollSettings.isAnalyticsConsented(
                rawEnabled = this[Keys.ANALYTICS_ENABLED] ?: false,
                storedConsentVersion = this[Keys.ANALYTICS_CONSENT_VERSION] ?: 0
            ),
            analyticsConsentVersion = this[Keys.ANALYTICS_CONSENT_VERSION] ?: 0,
            sleepTimerNotifyEnabled = this[Keys.SLEEP_TIMER_NOTIFY] ?: true,
            themeMode = parseEnum(this[Keys.THEME_MODE], ThemeMode.SYSTEM),
            dynamicColorEnabled = this[Keys.DYNAMIC_COLOR_ENABLED] ?: true,
            oledBlackEnabled = this[Keys.OLED_BLACK_ENABLED] ?: false,
            accentPreset = AccentPreset.fromStoredName(this[Keys.ACCENT_PRESET]),
            customAccentHue = (this[Keys.CUSTOM_ACCENT_HUE] ?: 145f).coerceIn(0f, 360f),
            reducedAnimations = this[Keys.REDUCED_ANIMATIONS] ?: false,
            appRules = appRules,
            bluetoothEnabled = this[Keys.BLUETOOTH_ENABLED] ?: false,
            bluetoothMappings = decodeBluetoothMappings(this[Keys.BLUETOOTH_MAPPINGS_JSON]),
            headGestureSensitivity = (this[Keys.HEAD_SENSITIVITY] ?: 0.55f).coerceIn(0.2f, 1.0f),
            headGestureCooldownMs = (this[Keys.HEAD_COOLDOWN_MS] ?: 900L).coerceIn(400L, 2500L),
            headGestureReverse = this[Keys.HEAD_REVERSE] ?: false
        )
    }

    private fun androidx.datastore.preferences.core.MutablePreferences.applySettings(s: LazyScrollSettings) {
        this[Keys.ONBOARDING_COMPLETED] = s.onboardingCompleted
        this[Keys.MASTER_ENABLED] = s.masterEnabled
        this[Keys.PERMISSION_CONSENT_GIVEN] = s.permissionConsentGiven
        this[Keys.BED_MODE_ENABLED] = s.bedModeEnabled

        this[Keys.VOL_DOWN_SINGLE] = s.volumeDownMapping.singlePress.name
        this[Keys.VOL_DOWN_DOUBLE] = s.volumeDownMapping.doublePress.name
        this[Keys.VOL_DOWN_LONG] = s.volumeDownMapping.longPress.name
        this[Keys.VOL_UP_SINGLE] = s.volumeUpMapping.singlePress.name
        this[Keys.VOL_UP_DOUBLE] = s.volumeUpMapping.doublePress.name
        this[Keys.VOL_UP_LONG] = s.volumeUpMapping.longPress.name

        this[Keys.REVERSE_DIRECTION] = s.reverseDirection
        this[Keys.DOUBLE_PRESS_ENABLED] = s.doublePressEnabled
        this[Keys.LONG_PRESS_ENABLED] = s.longPressEnabled

        this[Keys.LONG_PRESS_MS] = s.longPressThresholdMs
        this[Keys.DOUBLE_PRESS_MS] = s.doublePressThresholdMs
        this[Keys.GESTURE_DURATION_MS] = s.gestureDurationMs
        this[Keys.GESTURE_COOLDOWN_MS] = s.gestureCooldownMs

        this[Keys.SWIPE_DISTANCE] = s.swipeDistance
        this[Keys.SWIPE_X_FRACTION] = s.swipeXFraction

        this[Keys.HAPTIC_ENABLED] = s.hapticFeedbackEnabled
        this[Keys.ANALYTICS_ENABLED] = s.analyticsEnabled
        this[Keys.ANALYTICS_CONSENT_VERSION] = s.analyticsConsentVersion
        this[Keys.SLEEP_TIMER_NOTIFY] = s.sleepTimerNotifyEnabled

        this[Keys.THEME_MODE] = s.themeMode.name
        this[Keys.DYNAMIC_COLOR_ENABLED] = s.dynamicColorEnabled
        this[Keys.OLED_BLACK_ENABLED] = s.oledBlackEnabled
        this[Keys.ACCENT_PRESET] = s.accentPreset.name
        this[Keys.CUSTOM_ACCENT_HUE] = s.customAccentHue
        this[Keys.REDUCED_ANIMATIONS] = s.reducedAnimations

        this[Keys.APP_RULES_JSON] = encodeAppRules(s.appRules)

        this[Keys.BLUETOOTH_ENABLED] = s.bluetoothEnabled
        this[Keys.BLUETOOTH_MAPPINGS_JSON] = encodeBluetoothMappings(s.bluetoothMappings)

        this[Keys.HEAD_SENSITIVITY] = s.headGestureSensitivity
        this[Keys.HEAD_COOLDOWN_MS] = s.headGestureCooldownMs
        this[Keys.HEAD_REVERSE] = s.headGestureReverse
    }

    private inline fun <reified T : Enum<T>> parseEnum(raw: String?, fallback: T): T {
        if (raw.isNullOrBlank()) return fallback
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
    }

    private fun encodeAppRules(rules: Map<String, AppRule>): String {
        val array = JSONArray()
        rules.values.forEach { rule ->
            val obj = JSONObject()
                .put("packageName", rule.packageName)
                .put("enabled", rule.enabled)
                .put("mode", rule.mode.name)
            rule.reverseDirection?.let { obj.put("reverseDirection", it) }
            rule.gestureDurationMs?.let { obj.put("gestureDurationMs", it) }
            rule.swipeDistance?.let { obj.put("swipeDistance", it.toDouble()) }
            rule.volumeDownSingle?.let { obj.put("volumeDownSingle", it.name) }
            rule.volumeUpSingle?.let { obj.put("volumeUpSingle", it.name) }
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeAppRules(json: String): Map<String, AppRule> {
        return runCatching {
            val array = JSONArray(json)
            buildMap {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val pkg = obj.optString("packageName")
                    if (pkg.isNotBlank()) {
                        put(
                            pkg,
                            AppRule(
                                packageName = pkg,
                                enabled = obj.optBoolean("enabled", true),
                                mode = parseEnum(obj.optString("mode"), OperatingMode.APP_WIDE),
                                reverseDirection = if (obj.has("reverseDirection")) obj.optBoolean("reverseDirection") else null,
                                gestureDurationMs = if (obj.has("gestureDurationMs")) obj.optLong("gestureDurationMs") else null,
                                swipeDistance = if (obj.has("swipeDistance")) obj.optDouble("swipeDistance").toFloat() else null,
                                volumeDownSingle = if (obj.has("volumeDownSingle")) parseEnum(obj.optString("volumeDownSingle"), ButtonAction.SWIPE_UP) else null,
                                volumeUpSingle = if (obj.has("volumeUpSingle")) parseEnum(obj.optString("volumeUpSingle"), ButtonAction.SWIPE_DOWN) else null
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeBluetoothMappings(mappings: List<BluetoothKeyMapping>): String {
        val array = JSONArray()
        mappings.forEach { m ->
            array.put(
                JSONObject()
                    .put("keyCode", m.keyCode)
                    .put("keyLabel", m.keyLabel)
                    .put("action", m.action.name)
            )
        }
        return array.toString()
    }

    private fun decodeBluetoothMappings(json: String?): List<BluetoothKeyMapping> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        BluetoothKeyMapping(
                            keyCode = obj.getInt("keyCode"),
                            keyLabel = obj.optString("keyLabel", "Key ${obj.getInt("keyCode")}"),
                            action = parseEnum(obj.optString("action"), ButtonAction.SWIPE_UP)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
