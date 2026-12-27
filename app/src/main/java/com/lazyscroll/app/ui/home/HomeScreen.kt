package com.lazyscroll.app.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwipeVertical
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lazyscroll.app.R
import com.lazyscroll.app.core.model.AnalyticsSummary
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.core.model.ServiceStatus
import com.lazyscroll.app.core.utils.FormatUtils
import com.lazyscroll.app.engine.TimerManager
import com.lazyscroll.app.ui.components.SectionCard
import com.lazyscroll.app.ui.components.StatusPill
import com.lazyscroll.app.ui.theme.LazyScrollSpacing
import com.lazyscroll.app.ui.theme.LazyScrollThemeTokens

@Composable
fun HomeScreen(
    settings: LazyScrollSettings,
    status: ServiceStatus,
    analytics: AnalyticsSummary,
    timerState: TimerManager.TimerState,
    conflictingServices: List<String>,
    onMasterToggle: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenApps: () -> Unit,
    onOpenControls: () -> Unit,
    onOpenPlayground: () -> Unit,
    onOpenTimer: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleBedMode: (Boolean) -> Unit,
    onOpenAppearance: () -> Unit = onOpenSettings
) {
    val colors = LazyScrollThemeTokens.colors
    val haptic = LocalHapticFeedback.current
    val isActive = status == ServiceStatus.ACTIVE
    val selectedAppsCount = settings.appRules.values.count { it.enabled }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = LazyScrollSpacing.ScreenHorizontal),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        // Minimal header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_lazyscroll_monochrome),
                contentDescription = "LazyScroll logo",
                tint = colors.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "LazyScroll",
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onOpenAppearance,
                modifier = Modifier.size(LazyScrollSpacing.MinTouchTarget)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = "Appearance",
                    tint = colors.textSecondary
                )
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.size(LazyScrollSpacing.MinTouchTarget)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = colors.textSecondary
                )
            }
        }

        // Honest permission / reconnect warning banner
        if (status == ServiceStatus.WAITING_FOR_PERMISSION || status == ServiceStatus.UNAVAILABLE) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(LazyScrollSpacing.RadiusMedium),
                color = colors.warning.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, colors.warning.copy(alpha = 0.30f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = colors.warning,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (status == ServiceStatus.WAITING_FOR_PERMISSION) {
                                "Accessibility permission required"
                            } else {
                                "Waiting for service reconnect"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (status == ServiceStatus.WAITING_FOR_PERMISSION) {
                            "Grant Accessibility access so LazyScroll can turn volume presses into vertical swipes."
                        } else {
                            "Permission is enabled in Android Settings, but the service is waiting to reconnect (common after an update or restart). If it stays unavailable, toggle LazyScroll off and back on in Accessibility Settings."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onOpenPermissions,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.warning,
                            contentColor = colors.background
                        )
                    ) {
                        Text("Open Setup", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        if (conflictingServices.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(LazyScrollSpacing.RadiusSmall),
                color = colors.surfaceContainer
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = colors.warning,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Possible key-event conflict with: ${conflictingServices.joinToString(", ")}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }
        }

        // Calm central circular power control (no continuous pulsing glow)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PowerToggleControl(
                active = isActive,
                reducedAnimations = settings.reducedAnimations,
                onClick = {
                    if (settings.hapticFeedbackEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    if (status == ServiceStatus.WAITING_FOR_PERMISSION || status == ServiceStatus.UNAVAILABLE) {
                        onOpenPermissions()
                    } else {
                        onMasterToggle()
                    }
                }
            )

            Spacer(modifier = Modifier.height(18.dp))
            StatusPill(status = status)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = status.title,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = when {
                    timerState.isActive -> "Sleep timer · ${FormatUtils.formatCountdown(timerState.remainingSeconds)} left"
                    isActive && selectedAppsCount > 0 -> "Active in $selectedAppsCount selected ${if (selectedAppsCount == 1) "app" else "apps"}"
                    isActive -> "Select an app to start scrolling"
                    else -> status.subtitle
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
        }

        // Quick Controls 2x2 tonal grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickTile(
                title = "Manage Apps",
                subtitle = "$selectedAppsCount selected",
                icon = Icons.Rounded.Apps,
                active = false,
                modifier = Modifier.weight(1f),
                onClick = onOpenApps
            )
            QuickTile(
                title = "Sleep Timer",
                subtitle = if (timerState.isActive) FormatUtils.formatCountdown(timerState.remainingSeconds) else "Auto-pause",
                icon = Icons.Rounded.Timer,
                active = timerState.isActive,
                modifier = Modifier.weight(1f),
                onClick = onOpenTimer
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickTile(
                title = "Test Gestures",
                subtitle = "12-page feed",
                icon = Icons.Rounded.SwipeVertical,
                active = false,
                modifier = Modifier.weight(1f),
                onClick = onOpenPlayground
            )
            QuickTile(
                title = "Bed Mode",
                subtitle = if (settings.bedModeEnabled) "On · calm speed" else "Night preset",
                icon = Icons.Rounded.Bedtime,
                active = settings.bedModeEnabled,
                modifier = Modifier.weight(1f),
                onClick = { onToggleBedMode(!settings.bedModeEnabled) }
            )
        }

        // Clean Volume Button Guide
        val downSingle = settings.effectiveMappingFor(isVolumeDown = true, appRule = null).singlePress.shortLabel
        val upSingle = settings.effectiveMappingFor(isVolumeDown = false, appRule = null).singlePress.shortLabel
        SectionCard(onClick = onOpenControls) {
            Text(
                text = "Volume button guide",
                style = MaterialTheme.typography.labelLarge,
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            GuideRow(Icons.AutoMirrored.Rounded.VolumeDown, "Volume Down", downSingle)
            HorizontalDivider(color = colors.outline.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 8.dp))
            GuideRow(Icons.AutoMirrored.Rounded.VolumeUp, "Volume Up", upSingle)
            HorizontalDivider(color = colors.outline.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 8.dp))
            GuideRow(
                Icons.Rounded.TouchApp,
                "Long press",
                if (settings.longPressEnabled) "Adjust volume" else "Disabled"
            )
        }

        // Optional compact analytics card shown ONLY when opt-in analytics is enabled
        if (settings.analyticsEnabled) {
            SectionCard(onClick = onOpenAnalytics) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BarChart,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Today's activity",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Details",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CompactStat("Swipes today", analytics.todaySwipes.toString())
                    CompactStat("Active time", FormatUtils.formatDurationHuman(analytics.totalActiveDurationSec))
                    CompactStat("Apps", selectedAppsCount.toString())
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun PowerToggleControl(
    active: Boolean,
    reducedAnimations: Boolean,
    onClick: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    val duration = if (reducedAnimations) 0 else 220

    val fillColor by animateColorAsState(
        targetValue = if (active) colors.primary else colors.surface,
        animationSpec = tween(duration),
        label = "power_fill"
    )
    val iconColor by animateColorAsState(
        targetValue = if (active) colors.onPrimary else colors.textSecondary,
        animationSpec = tween(duration),
        label = "power_icon"
    )
    val ringColor by animateColorAsState(
        targetValue = if (active) colors.primaryContainer else colors.outline,
        animationSpec = tween(duration),
        label = "power_ring"
    )
    val ringWidth by animateDpAsState(
        targetValue = if (active) 8.dp else 1.5.dp,
        animationSpec = tween(duration),
        label = "power_ring_width"
    )

    Surface(
        modifier = Modifier
            .size(138.dp)
            .clip(CircleShape)
            .clickable(role = Role.Switch, onClick = onClick)
            .semantics {
                contentDescription = if (active) "Turn LazyScroll off" else "Turn LazyScroll on"
            },
        shape = CircleShape,
        color = fillColor,
        border = BorderStroke(ringWidth, ringColor)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.PowerSettingsNew,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(48.dp)
            )
        }
    }
}

@Composable
private fun QuickTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(LazyScrollSpacing.RadiusMedium))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(LazyScrollSpacing.RadiusMedium),
        color = if (active) colors.primaryContainer else colors.surface
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) colors.onPrimaryContainer else colors.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (active) colors.onPrimaryContainer else colors.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = if (active) colors.onPrimaryContainer.copy(alpha = 0.8f) else colors.textSecondary
            )
        }
    }
}

@Composable
private fun GuideRow(icon: ImageVector, label: String, action: String) {
    val colors = LazyScrollThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = action,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun CompactStat(label: String, value: String) {
    val colors = LazyScrollThemeTokens.colors
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary
        )
    }
}
