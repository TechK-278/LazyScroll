package com.lazyscroll.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.SwipeVertical
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lazyscroll.app.BuildConfig
import com.lazyscroll.app.R
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.core.utils.AccessibilityHelper
import com.lazyscroll.app.ui.components.ConfirmationDialog
import com.lazyscroll.app.ui.components.ScreenTopBar
import com.lazyscroll.app.ui.components.SectionCard
import com.lazyscroll.app.ui.components.SectionHeader
import com.lazyscroll.app.ui.components.SettingsNavRow
import com.lazyscroll.app.ui.components.SettingsToggleRow
import com.lazyscroll.app.ui.theme.LazyScrollSpacing
import com.lazyscroll.app.ui.theme.LazyScrollThemeTokens

@Composable
fun SettingsScreen(
    settings: LazyScrollSettings,
    permissionEnabled: Boolean,
    batteryOptimized: Boolean,
    cameraPermissionGranted: Boolean,
    onOpenAppearance: () -> Unit,
    onOpenGestures: () -> Unit,
    onOpenPlayground: () -> Unit,
    onHapticFeedback: (Boolean) -> Unit,
    onReverseDirection: (Boolean) -> Unit,
    onBedMode: (Boolean) -> Unit,
    onAnalyticsEnabled: (Boolean) -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenTimer: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenHeadGesture: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onClearAnalytics: () -> Unit,
    onResetPreferences: () -> Unit,
    onDisableLazyScroll: () -> Unit,
    onClearAllData: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    val context = LocalContext.current
    var showClearDialog by remember { mutableStateOf(false) }
    var showClearAnalyticsDialog by remember { mutableStateOf(false) }
    var showResetPrefsDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val appearanceSummary = buildList {
        add(settings.themeMode.label)
        if (settings.dynamicColorEnabled) add("Dynamic") else add(settings.accentPreset.label)
        if (settings.oledBlackEnabled) add("OLED")
    }.joinToString(" · ")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ScreenTopBar(
            title = "Settings",
            subtitle = "Preferences, privacy & support"
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = LazyScrollSpacing.ScreenHorizontal)
        ) {
            SectionHeader("Appearance")
            SectionCard {
                SettingsNavRow(
                    title = "Theme & colours",
                    subtitle = appearanceSummary,
                    icon = Icons.Rounded.Palette,
                    onClick = onOpenAppearance
                )
            }

            SectionHeader("Scrolling")
            SectionCard {
                SettingsNavRow(
                    title = "Gesture settings",
                    subtitle = "${settings.gestureDurationMs} ms · ${(settings.swipeDistance * 100).toInt()}% distance",
                    icon = Icons.Rounded.Gesture,
                    onClick = onOpenGestures
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                SettingsToggleRow(
                    title = "Reverse button direction",
                    subtitle = if (settings.reverseDirection) "Vol Up → Next · Vol Down → Prev" else "Vol Down → Next · Vol Up → Prev",
                    checked = settings.reverseDirection,
                    onCheckedChange = onReverseDirection,
                    icon = Icons.Rounded.SwapVert
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                SettingsToggleRow(
                    title = "Bed Mode",
                    subtitle = "Dark theme, calm motion & gentle swipes",
                    checked = settings.bedModeEnabled,
                    onCheckedChange = onBedMode,
                    icon = Icons.Rounded.Bedtime
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                SettingsToggleRow(
                    title = "Haptic feedback",
                    subtitle = "Subtle tap feel when a gesture completes",
                    checked = settings.hapticFeedbackEnabled,
                    onCheckedChange = onHapticFeedback,
                    icon = Icons.Rounded.Vibration
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                SettingsNavRow(
                    title = "Sleep Timer",
                    subtitle = "Auto-pause scrolling after a set time",
                    icon = Icons.Rounded.Timer,
                    onClick = onOpenTimer
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                SettingsNavRow(
                    title = "Battery optimisation",
                    subtitle = if (batteryOptimized) "Restricted · tap to review" else "Unrestricted",
                    icon = Icons.Rounded.BatteryChargingFull,
                    iconTint = if (batteryOptimized) colors.warning else colors.success,
                    onClick = { AccessibilityHelper.openBatteryOptimizationSettings(context) }
                )
            }

            SectionHeader("Advanced features")
            SectionCard {
                SettingsNavRow(
                    title = "Test Playground",
                    subtitle = "Try volume buttons on a 12-page sample feed",
                    icon = Icons.Rounded.SwipeVertical,
                    onClick = onOpenPlayground
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                SettingsNavRow(
                    title = "Bluetooth remote",
                    subtitle = if (settings.bluetoothEnabled) "${settings.bluetoothMappings.size} key(s) mapped" else "Optional HID clickers & remotes",
                    icon = Icons.Rounded.Bluetooth,
                    onClick = onOpenBluetooth
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                SettingsNavRow(
                    title = "Head gesture control",
                    subtitle = "Experimental · in-app on-device demo",
                    icon = Icons.Rounded.Face,
                    onClick = onOpenHeadGesture
                )
            }

            SectionHeader("Privacy & security")
            SectionCard {
                PrivacyStatusRow(
                    icon = Icons.Rounded.AccessibilityNew,
                    label = "Accessibility Service",
                    value = if (permissionEnabled) "Enabled in Settings" else "Not enabled",
                    accentColor = if (permissionEnabled) colors.success else colors.warning
                )
                Spacer(modifier = Modifier.height(8.dp))
                PrivacyStatusRow(
                    icon = Icons.Rounded.CameraAlt,
                    label = "Camera permission",
                    value = if (cameraPermissionGranted) "Granted (demo only)" else "Not granted (default)",
                    accentColor = if (cameraPermissionGranted) colors.warning else colors.success
                )
                Spacer(modifier = Modifier.height(8.dp))
                PrivacyStatusRow(
                    icon = Icons.Rounded.WifiOff,
                    label = "Network permissions",
                    value = "Absent (blocked)",
                    accentColor = colors.success
                )
                Spacer(modifier = Modifier.height(8.dp))
                PrivacyStatusRow(
                    icon = Icons.Rounded.CloudOff,
                    label = "Cloud & device backup",
                    value = "Disabled",
                    accentColor = colors.success
                )
                Spacer(modifier = Modifier.height(8.dp))
                PrivacyStatusRow(
                    icon = Icons.Rounded.Storage,
                    label = "Local storage",
                    value = "Private DataStore + Room",
                    accentColor = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                PrivacyStatusRow(
                    icon = Icons.Rounded.Lock,
                    label = "Active optional features",
                    value = buildList {
                        if (settings.bluetoothEnabled) add("Bluetooth")
                        if (settings.analyticsEnabled) add("Analytics")
                        if (cameraPermissionGranted) add("Camera perm")
                    }.ifEmpty { listOf("None") }.joinToString(", "),
                    accentColor = colors.primary
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 10.dp))
                Text(
                    text = "Button events and gestures stay local in memory. Window content retrieval is disabled. Optional anonymous analytics are kept for at most 30 days.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 6.dp))
                SettingsToggleRow(
                    title = "Local usage analytics (opt-in)",
                    subtitle = if (settings.analyticsEnabled) "Enabled · anonymous counts, 30-day retention" else "Disabled by default",
                    checked = settings.analyticsEnabled,
                    onCheckedChange = onAnalyticsEnabled
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                SettingsNavRow(
                    title = "View analytics",
                    subtitle = "Anonymous daily & weekly counts",
                    icon = Icons.Rounded.BarChart,
                    onClick = onOpenAnalytics
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                SettingsNavRow(
                    title = "Manage permissions",
                    subtitle = if (permissionEnabled) "Accessibility enabled" else "Not enabled",
                    icon = Icons.Rounded.AccessibilityNew,
                    iconTint = if (permissionEnabled) colors.success else colors.warning,
                    onClick = onOpenPermissions
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                SettingsNavRow(
                    title = "Privacy policy",
                    subtitle = "Offline design, retention & permissions",
                    icon = Icons.Rounded.Policy,
                    onClick = onOpenPrivacyPolicy
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                SettingsNavRow(
                    title = "Disable LazyScroll",
                    subtitle = "Pause remapping and external remote keys immediately",
                    icon = Icons.Rounded.PowerSettingsNew,
                    iconTint = colors.warning,
                    onClick = onDisableLazyScroll
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                SettingsNavRow(
                    title = "Clear analytics data",
                    subtitle = "Delete stored daily swipe counters only",
                    icon = Icons.Rounded.DeleteOutline,
                    iconTint = colors.error,
                    onClick = { showClearAnalyticsDialog = true }
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                SettingsNavRow(
                    title = "Reset application preferences",
                    subtitle = "Restore default controls, theme & gestures",
                    icon = Icons.Rounded.RestartAlt,
                    iconTint = colors.warning,
                    onClick = { showResetPrefsDialog = true }
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                SettingsNavRow(
                    title = "Delete all local application data",
                    subtitle = "Clears preferences, app rules, remote keys & analytics",
                    icon = Icons.Rounded.DeleteForever,
                    iconTint = colors.error,
                    onClick = { showClearDialog = true }
                )
            }

            SectionHeader("Support")
            SectionCard {
                SettingsNavRow(
                    title = "Help & troubleshooting",
                    subtitle = "FAQs, restricted settings & OEM tips",
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    onClick = onOpenHelp
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                SettingsNavRow(
                    title = "About LazyScroll",
                    subtitle = "Version ${BuildConfig.VERSION_NAME}",
                    icon = Icons.Rounded.Info,
                    onClick = { showAboutDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showClearDialog) {
        ConfirmationDialog(
            title = "Clear all local data?",
            body = "Resets all LazyScroll settings, app rules, remote mappings, and analytics stored on your device.",
            confirmLabel = "Reset everything",
            isDestructive = true,
            onConfirm = {
                onClearAllData()
                showClearDialog = false
            },
            onDismiss = { showClearDialog = false }
        )
    }

    if (showClearAnalyticsDialog) {
        ConfirmationDialog(
            title = "Clear analytics data?",
            body = "Deletes all anonymous swipe counters stored in the local Room database. Your preferences stay intact.",
            confirmLabel = "Clear analytics",
            isDestructive = true,
            onConfirm = {
                onClearAnalytics()
                showClearAnalyticsDialog = false
            },
            onDismiss = { showClearAnalyticsDialog = false }
        )
    }

    if (showResetPrefsDialog) {
        ConfirmationDialog(
            title = "Reset preferences?",
            body = "Restores button mappings, gesture settings, theme, and optional toggles to defaults. Your analytics consent choice is preserved.",
            confirmLabel = "Reset",
            onConfirm = {
                onResetPreferences()
                showResetPrefsDialog = false
            },
            onDismiss = { showResetPrefsDialog = false }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = colors.surfaceContainer,
            title = { Text("LazyScroll", color = colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.app_tagline), color = colors.primary)
                    Text("Version ${BuildConfig.VERSION_NAME} · Offline-first", color = colors.textSecondary)
                    Text(
                        "Built with Kotlin, Jetpack Compose, Material Design 3, and Android AccessibilityService.",
                        color = colors.textSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close", color = colors.primary)
                }
            }
        )
    }
}

@Composable
private fun PrivacyStatusRow(
    icon: ImageVector,
    label: String,
    value: String,
    accentColor: Color
) {
    val colors = LazyScrollThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = accentColor
        )
    }
}
