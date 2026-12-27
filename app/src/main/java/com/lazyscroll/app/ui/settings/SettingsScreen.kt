package com.lazyscroll.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lazyscroll.app.BuildConfig
import com.lazyscroll.app.R
import com.lazyscroll.app.core.model.AccentPreset
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.core.model.ThemeMode
import com.lazyscroll.app.core.utils.AccessibilityHelper
import com.lazyscroll.app.ui.components.ScreenTopBar
import com.lazyscroll.app.ui.components.SectionCard
import com.lazyscroll.app.ui.components.SectionHeader
import com.lazyscroll.app.ui.components.SettingsNavRow
import com.lazyscroll.app.ui.components.SettingsToggleRow
import com.lazyscroll.app.ui.theme.LazyScrollThemeTokens

@Composable
fun SettingsScreen(
    settings: LazyScrollSettings,
    permissionEnabled: Boolean,
    batteryOptimized: Boolean,
    onThemeMode: (ThemeMode) -> Unit,
    onAccentPreset: (AccentPreset) -> Unit,
    onReducedAnimations: (Boolean) -> Unit,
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
    onClearAllData: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    val context = LocalContext.current
    var showClearDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ScreenTopBar(
            title = "Settings",
            subtitle = "Appearance, privacy & advanced features"
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SectionHeader("Appearance")
            SectionCard {
                Text("Theme", style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { onThemeMode(mode) },
                            label = { Text(mode.label) },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.accent.copy(alpha = 0.2f),
                                selectedLabelColor = colors.accent
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("Accent colour", style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AccentPreset.entries.forEach { preset ->
                        val swatch = Color(if (colors.isDark) preset.darkHex else preset.lightHex)
                        FilterChip(
                            selected = settings.accentPreset == preset,
                            onClick = { onAccentPreset(preset) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                )
                            },
                            label = { Text(preset.label.substringAfter(' ')) },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = swatch.copy(alpha = 0.18f),
                                selectedLabelColor = swatch
                            )
                        )
                    }
                }
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 8.dp))
                SettingsToggleRow(
                    title = "Reduced animations",
                    subtitle = "Minimises pulsing and decorative motion",
                    checked = settings.reducedAnimations,
                    onCheckedChange = onReducedAnimations,
                    icon = Icons.Rounded.Animation
                )
            }

            SectionHeader("Behaviour")
            SectionCard {
                SettingsToggleRow(
                    title = "Bed Mode",
                    subtitle = "Dark theme, reduced motion & calmer swipe speed",
                    checked = settings.bedModeEnabled,
                    onCheckedChange = onBedMode,
                    icon = Icons.Rounded.Bedtime
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 4.dp))
                SettingsToggleRow(
                    title = "Haptic feedback",
                    subtitle = "Subtle vibration when a gesture completes",
                    checked = settings.hapticFeedbackEnabled,
                    onCheckedChange = onHapticFeedback,
                    icon = Icons.Rounded.Vibration
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 4.dp))
                SettingsToggleRow(
                    title = "Reverse button direction",
                    subtitle = if (settings.reverseDirection) "Vol Up → Next · Vol Down → Prev" else "Vol Down → Next · Vol Up → Prev",
                    checked = settings.reverseDirection,
                    onCheckedChange = onReverseDirection,
                    icon = Icons.Rounded.SwapVert
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 4.dp))
                SettingsNavRow(
                    title = "Sleep Timer",
                    subtitle = "Auto-pause remapping after a set duration",
                    icon = Icons.Rounded.Timer,
                    onClick = onOpenTimer
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 4.dp))
                SettingsNavRow(
                    title = "Battery optimisation",
                    subtitle = if (batteryOptimized) "Restricted — tap to allow reliable background service" else "Unrestricted",
                    icon = Icons.Rounded.BatteryChargingFull,
                    iconTint = if (batteryOptimized) colors.warning else colors.success,
                    onClick = { AccessibilityHelper.openBatteryOptimizationSettings(context) }
                )
            }

            SectionHeader("Optional features")
            SectionCard {
                SettingsNavRow(
                    title = "Bluetooth remote support",
                    subtitle = "Map compatible HID clickers & presentation remotes",
                    icon = Icons.Rounded.Bluetooth,
                    iconTint = colors.secondaryAccent,
                    onClick = onOpenBluetooth
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 4.dp))
                SettingsNavRow(
                    title = "Head gesture control (Experimental)",
                    subtitle = "On-device CameraX + ML Kit head tilt demo & calibration",
                    icon = Icons.Rounded.Face,
                    iconTint = colors.warning,
                    onClick = onOpenHeadGesture
                )
            }

            SectionHeader("Privacy")
            SectionCard {
                SettingsToggleRow(
                    title = "Local usage analytics",
                    subtitle = "Store daily swipe counts locally on this device",
                    checked = settings.analyticsEnabled,
                    onCheckedChange = onAnalyticsEnabled
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 4.dp))
                SettingsNavRow(
                    title = "View analytics",
                    subtitle = "Daily & weekly charts, top apps",
                    icon = Icons.Rounded.BarChart,
                    onClick = onOpenAnalytics
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 4.dp))
                SettingsNavRow(
                    title = "Permission management",
                    subtitle = if (permissionEnabled) "Accessibility Service enabled" else "Not enabled",
                    icon = Icons.Rounded.AccessibilityNew,
                    iconTint = if (permissionEnabled) colors.success else colors.warning,
                    onClick = onOpenPermissions
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 4.dp))
                SettingsNavRow(
                    title = "Privacy policy",
                    subtitle = "How LazyScroll keeps your data offline",
                    icon = Icons.Rounded.Policy,
                    onClick = onOpenPrivacyPolicy
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 4.dp))
                SettingsNavRow(
                    title = "Clear all local data",
                    subtitle = "Resets preferences and analytics",
                    icon = Icons.Rounded.DeleteForever,
                    iconTint = colors.error,
                    onClick = { showClearDialog = true }
                )
            }

            SectionHeader("Support")
            SectionCard {
                SettingsNavRow(
                    title = "Help & troubleshooting",
                    subtitle = "FAQs, restricted settings & manufacturer tips",
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    onClick = onOpenHelp
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 4.dp))
                SettingsNavRow(
                    title = "About LazyScroll",
                    subtitle = "Version ${BuildConfig.VERSION_NAME}",
                    icon = Icons.Rounded.Info,
                    onClick = { showAboutDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Clear all local data?", color = colors.textPrimary) },
            text = {
                Text(
                    "This resets all LazyScroll settings, app rules, remote mappings, and analytics stored on your device.",
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onClearAllData()
                    showClearDialog = false
                }) {
                    Text("Reset everything", color = colors.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text("LazyScroll", color = colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.app_tagline), color = colors.accent)
                    Text("Version ${BuildConfig.VERSION_NAME} (Offline-first)", color = colors.textSecondary)
                    Text(
                        "Built with Kotlin, Jetpack Compose, Material Design 3, and Android AccessibilityService. No root, no backend, no internet permission.",
                        color = colors.textSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close", color = colors.accent)
                }
            }
        )
    }
}
