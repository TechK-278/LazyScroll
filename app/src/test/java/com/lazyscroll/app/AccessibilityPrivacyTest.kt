package com.lazyscroll.app

import android.view.KeyEvent
import com.lazyscroll.app.core.model.AppRule
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.core.model.OperatingMode
import com.lazyscroll.app.engine.ForegroundAppDetector
import com.lazyscroll.app.optional.bluetooth.BluetoothKeyHelper
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies privacy boundaries inside foreground detection and key filtering.
 */
class AccessibilityPrivacyTest {

    @Test
    fun smartMode_blocksSensitiveScreensAndUnknownClasses() {
        val detector = ForegroundAppDetector()
        val settings = LazyScrollSettings(
            masterEnabled = true,
            appRules = mapOf(
                "com.instagram.android" to AppRule("com.instagram.android", enabled = true, mode = OperatingMode.SMART_MODE)
            )
        )

        val sensitiveClasses = listOf(
            "com.instagram.direct.ChatActivity",
            "com.instagram.settings.SettingsActivity",
            "com.instagram.login.LoginActivity",
            "com.instagram.profile.ProfileFragment",
            "com.instagram.comments.CommentSheet",
            ""
        )

        sensitiveClasses.forEach { cls ->
            detector.onWindowStateChanged("com.instagram.android", cls)
            assertFalse(
                "Smart Mode must pass normal volume for $cls",
                detector.evaluate(settings, "com.lazyscroll.app", isPlaygroundActive = false).shouldRemap
            )
        }
    }

    @Test
    fun bluetoothHelper_ignoresReservedSystemKeys() {
        assertFalse(BluetoothKeyHelper.isLearnableKey(KeyEvent.KEYCODE_VOLUME_UP))
        assertFalse(BluetoothKeyHelper.isLearnableKey(KeyEvent.KEYCODE_VOLUME_DOWN))
        assertFalse(BluetoothKeyHelper.isLearnableKey(KeyEvent.KEYCODE_POWER))
        assertFalse(BluetoothKeyHelper.isLearnableKey(KeyEvent.KEYCODE_HOME))
        assertFalse(BluetoothKeyHelper.isLearnableKey(KeyEvent.KEYCODE_BACK))
        assertFalse(BluetoothKeyHelper.isLearnableKey(KeyEvent.KEYCODE_UNKNOWN))
        assertTrue(BluetoothKeyHelper.isLearnableKey(KeyEvent.KEYCODE_PAGE_DOWN))
    }

    @Test
    fun unidentifiableForegroundPackage_defaultsToNormalVolume() {
        val detector = ForegroundAppDetector()
        val settings = LazyScrollSettings(
            masterEnabled = true,
            appRules = mapOf("com.instagram.android" to AppRule("com.instagram.android", enabled = true))
        )
        assertFalse(detector.evaluate(settings, "com.lazyscroll.app", isPlaygroundActive = false).shouldRemap)
    }
}
