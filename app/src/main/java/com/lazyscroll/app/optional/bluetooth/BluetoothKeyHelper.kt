package com.lazyscroll.app.optional.bluetooth

import android.view.KeyEvent

/**
 * Helper utilities for optional Bluetooth HID remote / keyboard support.
 *
 * No Bluetooth runtime permission is required because Android delivers paired
 * HID device button presses as standard KeyEvents to AccessibilityService.onKeyEvent().
 * Note: Not every Bluetooth remote sends interceptable key events (some remotes
 * emulate camera shutters or raw mouse events).
 */
object BluetoothKeyHelper {

    private val RESERVED_SYSTEM_KEYS = setOf(
        KeyEvent.KEYCODE_VOLUME_UP,
        KeyEvent.KEYCODE_VOLUME_DOWN,
        KeyEvent.KEYCODE_VOLUME_MUTE,
        KeyEvent.KEYCODE_POWER,
        KeyEvent.KEYCODE_HOME,
        KeyEvent.KEYCODE_BACK,
        KeyEvent.KEYCODE_APP_SWITCH,
        KeyEvent.KEYCODE_CALL,
        KeyEvent.KEYCODE_ENDCALL,
        KeyEvent.KEYCODE_ASSIST,
        KeyEvent.KEYCODE_VOICE_ASSIST
    )

    fun isLearnableKey(keyCode: Int): Boolean {
        return keyCode != KeyEvent.KEYCODE_UNKNOWN && keyCode !in RESERVED_SYSTEM_KEYS
    }

    fun readableKeyName(keyCode: Int): String {
        val raw = KeyEvent.keyCodeToString(keyCode)
        return raw.removePrefix("KEYCODE_")
            .replace('_', ' ')
            .lowercase()
            .split(' ')
            .joinToString(" ") { word ->
                word.replaceFirstChar { it.titlecase() }
            }
            .ifBlank { "Key $keyCode" }
    }
}
