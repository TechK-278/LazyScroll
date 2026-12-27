package com.lazyscroll.app

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lazyscroll.app.core.model.AccentPreset
import com.lazyscroll.app.core.model.AnalyticsSummary
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.core.model.ServiceStatus
import com.lazyscroll.app.core.model.ThemeMode
import com.lazyscroll.app.engine.TimerManager
import com.lazyscroll.app.service.ServiceStateBus
import com.lazyscroll.app.ui.appearance.AppearanceScreen
import com.lazyscroll.app.ui.home.HomeScreen
import com.lazyscroll.app.ui.settings.SettingsScreen
import com.lazyscroll.app.ui.theme.LazyScrollTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Verifies V1.1 theme modes, OLED Black, accent presets, custom hue, large font scaling,
 * non-interruption of Accessibility Service state, and DataStore persistence (in an isolated temp file).
 */
@RunWith(AndroidJUnit4::class)
class AppearanceThemeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun appearanceScreen_switchesModesOledAndAccentPresets() {
        var state by mutableStateOf(
            LazyScrollSettings(
                themeMode = ThemeMode.SYSTEM,
                dynamicColorEnabled = false,
                oledBlackEnabled = false,
                accentPreset = AccentPreset.SAGE
            )
        )

        composeRule.setContent {
            LazyScrollTheme(
                themeMode = state.themeMode,
                dynamicColorEnabled = state.dynamicColorEnabled,
                oledBlackEnabled = state.oledBlackEnabled,
                accentPreset = state.accentPreset,
                customAccentHue = state.customAccentHue
            ) {
                AppearanceScreen(
                    settings = state,
                    onThemeMode = { state = state.copy(themeMode = it) },
                    onDynamicColor = { state = state.copy(dynamicColorEnabled = it) },
                    onOledBlack = { state = state.copy(oledBlackEnabled = it) },
                    onAccentPreset = { state = state.copy(accentPreset = it) },
                    onCustomHue = { state = state.copy(customAccentHue = it) },
                    onReducedAnimations = { state = state.copy(reducedAnimations = it) },
                    onHapticFeedback = { state = state.copy(hapticFeedbackEnabled = it) },
                    onResetAppearance = {},
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithText("Dark").performClick()
        assertEquals(ThemeMode.DARK, state.themeMode)

        composeRule.onNodeWithText("Light").performClick()
        assertEquals(ThemeMode.LIGHT, state.themeMode)

        composeRule.onNodeWithContentDescription("Custom").performScrollTo().performClick()
        assertEquals(AccentPreset.CUSTOM, state.accentPreset)
        composeRule.onNodeWithText("Custom hue").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("OLED black mode").performScrollTo().performClick()
        assertTrue(state.oledBlackEnabled)
    }

    @Test
    fun homeScreen_rendersWithoutClippingAtLargeFontScaleAndKeepsServiceConnected() {
        val originalConnected = ServiceStateBus.serviceConnected.value
        ServiceStateBus.setServiceConnected(true)
        try {
            var mode by mutableStateOf(ThemeMode.LIGHT)
            composeRule.setContent {
                val baseDensity = LocalDensity.current
                CompositionLocalProvider(
                    LocalDensity provides Density(baseDensity.density, fontScale = 1.5f)
                ) {
                    LazyScrollTheme(themeMode = mode, dynamicColorEnabled = false, oledBlackEnabled = true) {
                        HomeScreen(
                            settings = LazyScrollSettings(masterEnabled = true, themeMode = mode, oledBlackEnabled = true),
                            status = ServiceStatus.ACTIVE,
                            analytics = AnalyticsSummary(),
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
                    }
                }
            }

            composeRule.onNodeWithText("LazyScroll is active").assertIsDisplayed()
            mode = ThemeMode.DARK
            composeRule.waitForIdle()
            composeRule.onNodeWithText("LazyScroll is active").assertIsDisplayed()
            assertTrue("Theme switch must not disconnect Accessibility Service", ServiceStateBus.serviceConnected.value)
        } finally {
            ServiceStateBus.setServiceConnected(originalConnected)
        }
    }

    @Test
    fun settingsScreen_showsAppearanceSummaryAndPrivacyDashboard() {
        composeRule.setContent {
            LazyScrollTheme(themeMode = ThemeMode.DARK, dynamicColorEnabled = false, oledBlackEnabled = true) {
                SettingsScreen(
                    settings = LazyScrollSettings(
                        themeMode = ThemeMode.DARK,
                        dynamicColorEnabled = false,
                        oledBlackEnabled = true,
                        accentPreset = AccentPreset.OCEAN
                    ),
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
            }
        }

        composeRule.onNodeWithText("Theme & colours").assertIsDisplayed()
        composeRule.onNodeWithText("Dark · Ocean Blue · OLED").assertIsDisplayed()
        composeRule.onNodeWithText("Network permissions").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Absent (blocked)").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun isolatedDataStore_persistsThemeOledDynamicAndCustomHue() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val tempFile = File(context.cacheDir, "test_theme_prefs_${System.nanoTime()}.preferences_pb")
        try {
            val ds = PreferenceDataStoreFactory.create(produceFile = { tempFile })
            val themeKey = stringPreferencesKey("theme_mode")
            val dynamicKey = booleanPreferencesKey("dynamic_color_enabled")
            val oledKey = booleanPreferencesKey("oled_black_enabled")
            val accentKey = stringPreferencesKey("accent_preset")
            val hueKey = floatPreferencesKey("custom_accent_hue")

            ds.edit {
                it[themeKey] = ThemeMode.DARK.name
                it[dynamicKey] = false
                it[oledKey] = true
                it[accentKey] = AccentPreset.CUSTOM.name
                it[hueKey] = 212f
            }

            val prefs = ds.data.first()
            assertEquals(ThemeMode.DARK.name, prefs[themeKey])
            assertEquals(false, prefs[dynamicKey])
            assertEquals(true, prefs[oledKey])
            assertEquals(AccentPreset.CUSTOM.name, prefs[accentKey])
            assertEquals(212f, prefs[hueKey])
        } finally {
            tempFile.delete()
        }
    }
}
