package com.lazyscroll.app.core.utils

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.KeyguardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import com.lazyscroll.app.service.ScrollAccessibilityService

/**
 * Helper utilities for checking real Android Accessibility Service status,
 * detecting potential conflicts with other key-filtering services,
 * and guarding phone calls / locked screens.
 */
object AccessibilityHelper {

    fun serviceComponentName(context: Context): ComponentName =
        ComponentName(context.packageName, ScrollAccessibilityService::class.java.name)

    /**
     * Checks Android's actual enabled accessibility services list.
     * Never trusts an in-app toggle alone.
     */
    fun isAccessibilityServiceEnabled(context: Context): Boolean {
        val expected = serviceComponentName(context)
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        return enabledServices
            .split(':')
            .any { entry ->
                ComponentName.unflattenFromString(entry) == expected
            }
    }

    /**
     * Detects whether another enabled accessibility service also requests key event filtering.
     * Android can have conflicts when multiple services intercept hardware volume keys.
     */
    fun getConflictingKeyFilterServices(context: Context): List<String> {
        return try {
            val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
                ?: return emptyList()
            val myPkg = context.packageName
            am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
                .filter { info ->
                    val pkg = info.resolveInfo?.serviceInfo?.packageName
                    val requestsKeys = (info.flags and AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS) != 0
                    pkg != null && pkg != myPkg && requestsKeys
                }
                .mapNotNull { info ->
                    info.resolveInfo?.loadLabel(context.packageManager)?.toString()
                        ?: info.resolveInfo?.serviceInfo?.packageName
                }
                .distinct()
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Returns true when the device is currently ringing or in a voice/VoIP call.
     * LazyScroll must NEVER intercept volume buttons during calls.
     */
    fun isInPhoneCall(context: Context): Boolean {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        return am.mode == AudioManager.MODE_IN_CALL ||
            am.mode == AudioManager.MODE_IN_COMMUNICATION ||
            am.mode == AudioManager.MODE_RINGTONE
    }

    /**
     * Returns true when the screen is off or locked on the keyguard.
     */
    fun isScreenLockedOrOff(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isInteractive = pm?.isInteractive ?: true
        if (!isInteractive) return true

        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        return km?.isKeyguardLocked == true
    }

    /**
     * Opens Android Accessibility Settings. Called only after explicit user consent.
     */
    fun openAccessibilitySettings(context: Context) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    /**
     * Opens the app's system details page (useful for checking Restricted Settings on Android 13+
     * or battery optimization).
     */
    fun openAppDetailsSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return true
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun openBatteryOptimizationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}
