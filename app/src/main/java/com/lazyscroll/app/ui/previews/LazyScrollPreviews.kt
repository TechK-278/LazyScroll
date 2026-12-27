package com.lazyscroll.app.ui.previews

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lazyscroll.app.core.model.AccentPreset
import com.lazyscroll.app.core.model.AnalyticsSummary
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.core.model.ServiceStatus
import com.lazyscroll.app.core.model.ThemeMode
import com.lazyscroll.app.engine.TimerManager
import com.lazyscroll.app.ui.appearance.AppearanceScreen
import com.lazyscroll.app.ui.home.HomeScreen
import com.lazyscroll.app.ui.theme.LazyScrollTheme

@Preview(name = "Home — Light (Sage)", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomeLightPreview() {
    LazyScrollTheme(themeMode = ThemeMode.LIGHT, dynamicColorEnabled = false, accentPreset = AccentPreset.SAGE) {
        HomeScreen(
            settings = LazyScrollSettings(masterEnabled = true, themeMode = ThemeMode.LIGHT),
            status = ServiceStatus.ACTIVE,
            analytics = AnalyticsSummary(todaySwipes = 24),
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

@Preview(name = "Home — Dark (Ocean)", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomeDarkPreview() {
    LazyScrollTheme(themeMode = ThemeMode.DARK, dynamicColorEnabled = false, accentPreset = AccentPreset.OCEAN) {
        HomeScreen(
            settings = LazyScrollSettings(masterEnabled = true, themeMode = ThemeMode.DARK, bedModeEnabled = true),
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

@Preview(name = "Home — OLED Black (Monochrome)", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomeOledPreview() {
    LazyScrollTheme(
        themeMode = ThemeMode.DARK,
        dynamicColorEnabled = false,
        oledBlackEnabled = true,
        accentPreset = AccentPreset.MONOCHROME
    ) {
        HomeScreen(
            settings = LazyScrollSettings(masterEnabled = false, themeMode = ThemeMode.DARK, oledBlackEnabled = true),
            status = ServiceStatus.PAUSED,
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

@Preview(name = "Appearance — Light", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun AppearanceLightPreview() {
    LazyScrollTheme(themeMode = ThemeMode.LIGHT, dynamicColorEnabled = false, accentPreset = AccentPreset.TERRACOTTA) {
        AppearanceScreen(
            settings = LazyScrollSettings(
                themeMode = ThemeMode.LIGHT,
                dynamicColorEnabled = false,
                accentPreset = AccentPreset.TERRACOTTA
            ),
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
    }
}
