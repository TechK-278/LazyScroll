package com.lazyscroll.app

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lazyscroll.app.core.model.AccentPreset
import com.lazyscroll.app.core.model.AnalyticsSummary
import com.lazyscroll.app.core.model.AppRule
import com.lazyscroll.app.core.model.DailyCount
import com.lazyscroll.app.core.model.InstalledAppInfo
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.core.model.OperatingMode
import com.lazyscroll.app.core.model.ServiceStatus
import com.lazyscroll.app.core.model.ThemeMode
import com.lazyscroll.app.engine.TimerManager
import com.lazyscroll.app.ui.appearance.AppearanceScreen
import com.lazyscroll.app.ui.apps.AppManagerScreen
import com.lazyscroll.app.ui.controls.ButtonControlsScreen
import com.lazyscroll.app.ui.home.HomeScreen
import com.lazyscroll.app.ui.settings.SettingsScreen
import com.lazyscroll.app.ui.theme.LazyScrollTheme
import com.lazyscroll.app.ui.timer.SleepTimerScreen
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * Generates real rendered Compose PNG previews strictly on an Android EMULATOR
 * using 100% synthetic data when `-e captureScreenshots true` is explicitly passed.
 *
 * Refuses to execute on any physical device.
 */
@RunWith(AndroidJUnit4::class)
class EmulatorVisualPreviewTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun isEmulator(): Boolean {
        return Build.FINGERPRINT.startsWith("generic") ||
            Build.MODEL.contains("sdk_gphone", ignoreCase = true) ||
            Build.MODEL.contains("Emulator", ignoreCase = true) ||
            Build.HARDWARE.contains("ranchu", ignoreCase = true) ||
            Build.HARDWARE.contains("goldfish", ignoreCase = true)
    }

    @Test
    fun generateEmulatorScreenshots() {
        val args = InstrumentationRegistry.getArguments()
        val enabled = args.getString("captureScreenshots") == "true"
        assumeTrue("Skipped unless -e captureScreenshots true is set on an emulator", enabled && isEmulator())

        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val outDir = File(context.getExternalFilesDir(null), "screenshots").apply { mkdirs() }

        val syntheticApps = listOf(
            InstalledAppInfo("com.example.reels", "Short Clips", true, "Vertical video", ""),
            InstalledAppInfo("com.example.shorts", "Video Stream", true, "Shorts feed", ""),
            InstalledAppInfo("com.example.social", "Social Feed", true, "Stories & reels", ""),
            InstalledAppInfo("com.example.reader", "Article Reader", false, "Vertical reading", ""),
            InstalledAppInfo("com.example.news", "Daily Digest", false, "Timeline", "")
        )
        val syntheticRules = mapOf(
            "com.example.reels" to AppRule("com.example.reels", enabled = true, mode = OperatingMode.APP_WIDE),
            "com.example.shorts" to AppRule("com.example.shorts", enabled = true, mode = OperatingMode.SMART_MODE)
        )
        val syntheticAnalytics = AnalyticsSummary(
            totalSwipes = 184,
            todaySwipes = 36,
            weeklySwipes = 184,
            totalNextCount = 152,
            totalPreviousCount = 32,
            totalActiveDurationSec = 1420L,
            dailySeries = listOf(
                DailyCount("2026-12-21", "Mon", 18, 4),
                DailyCount("2026-12-22", "Tue", 24, 5),
                DailyCount("2026-12-23", "Wed", 20, 4),
                DailyCount("2026-12-24", "Thu", 28, 6),
                DailyCount("2026-12-25", "Fri", 22, 4),
                DailyCount("2026-12-26", "Sat", 14, 3),
                DailyCount("2026-12-27", "Sun", 26, 6)
            )
        )

        var currentKey by mutableStateOf("home_light")
        var currentTheme by mutableStateOf(ThemeMode.LIGHT)
        var currentOled by mutableStateOf(false)
        var currentAccent by mutableStateOf(AccentPreset.SAGE)

        composeRule.setContent {
            LazyScrollTheme(
                themeMode = currentTheme,
                dynamicColorEnabled = false,
                oledBlackEnabled = currentOled,
                accentPreset = currentAccent
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    val s = LazyScrollSettings(
                        masterEnabled = true,
                        themeMode = currentTheme,
                        dynamicColorEnabled = false,
                        oledBlackEnabled = currentOled,
                        accentPreset = currentAccent,
                        analyticsEnabled = true,
                        appRules = syntheticRules
                    )
                    when (currentKey.substringBefore("_")) {
                        "home" -> HomeScreen(
                            settings = s,
                            status = ServiceStatus.ACTIVE,
                            analytics = syntheticAnalytics,
                            timerState = TimerManager.TimerState(),
                            conflictingServices = emptyList(),
                            onMasterToggle = {},
                            onOpenPermissions = {},
                            onOpenApps = {},
                            onOpenControls = {},
                            onOpenPlayground = {},
                            onOpenTimer = {},
                            onOpenAnalytics = {},
                            onOpenSettings = {},
                            onToggleBedMode = {}
                        )
                        "apps" -> AppManagerScreen(
                            installedApps = syntheticApps,
                            appRules = syntheticRules,
                            isScanning = false,
                            loadIcon = { null },
                            onToggleApp = { _, _ -> },
                            onSelectAllSuggested = {},
                            onRefresh = {},
                            onOpenAppConfig = {}
                        )
                        "controls" -> ButtonControlsScreen(
                            settings = s,
                            onSelectAction = { _, _, _ -> },
                            onReverseDirection = {},
                            onDoublePressEnabled = {},
                            onLongPressEnabled = {},
                            onLongPressThreshold = {},
                            onDoublePressThreshold = {},
                            onHapticEnabled = {},
                            onResetDefaults = {},
                            onOpenGestureSettings = {},
                            onOpenBluetooth = {}
                        )
                        "settings", "privacy" -> SettingsScreen(
                            settings = s,
                            permissionEnabled = true,
                            batteryOptimized = false,
                            cameraPermissionGranted = false,
                            onOpenAppearance = {},
                            onOpenGestures = {},
                            onOpenPlayground = {},
                            onHapticFeedback = {},
                            onReverseDirection = {},
                            onBedMode = {},
                            onAnalyticsEnabled = {},
                            onOpenPermissions = {},
                            onOpenTimer = {},
                            onOpenAnalytics = {},
                            onOpenBluetooth = {},
                            onOpenHeadGesture = {},
                            onOpenHelp = {},
                            onOpenPrivacyPolicy = {},
                            onClearAnalytics = {},
                            onResetPreferences = {},
                            onDisableLazyScroll = {},
                            onClearAllData = {}
                        )
                        "appearance" -> AppearanceScreen(
                            settings = s,
                            onThemeMode = {},
                            onDynamicColor = {},
                            onOledBlack = {},
                            onAccentPreset = {},
                            onCustomHue = {},
                            onReducedAnimations = {},
                            onHapticFeedback = {},
                            onResetAppearance = {},
                            onBack = {}
                        )
                        "timer" -> SleepTimerScreen(
                            timerState = TimerManager.TimerState(
                                totalSeconds = 900L,
                                remainingSeconds = 642L,
                                isRunning = true,
                                isPaused = false
                            ),
                            notifyEnabled = true,
                            onStartMinutes = {},
                            onPause = {},
                            onResume = {},
                            onCancel = {},
                            onNotifyToggle = {},
                            onBack = {}
                        )
                    }
                }
            }
        }

        val variants = listOf(
            Triple("light", ThemeMode.LIGHT, false) to AccentPreset.SAGE,
            Triple("dark", ThemeMode.DARK, false) to AccentPreset.OCEAN,
            Triple("oled", ThemeMode.DARK, true) to AccentPreset.MONOCHROME
        )
        val screens = listOf("home", "apps", "controls", "settings", "appearance", "privacy", "timer")

        for (screen in screens) {
            for ((variant, accent) in variants) {
                val (suffix, mode, oled) = variant
                val key = "${screen}_${suffix}"
                composeRule.runOnIdle {
                    currentTheme = mode
                    currentOled = oled
                    currentAccent = accent
                    currentKey = key
                }
                composeRule.waitForIdle()
                if (screen == "privacy") {
                    runCatching {
                        composeRule.onNodeWithText("Clear analytics data").performScrollTo()
                        composeRule.waitForIdle()
                    }
                }
                Thread.sleep(280) // allow theme transition to settle
                val bitmap = composeRule.onRoot().captureToImage().asAndroidBitmap()
                val file = File(outDir, "$key.png")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
                }
            }
        }
    }
}
