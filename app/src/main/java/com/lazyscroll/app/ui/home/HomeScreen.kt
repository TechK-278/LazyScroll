package com.lazyscroll.app.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwipeVertical
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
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
import com.lazyscroll.app.ui.components.IconBadge
import com.lazyscroll.app.ui.components.SectionCard
import com.lazyscroll.app.ui.components.StatusPill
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
    onToggleBedMode: (Boolean) -> Unit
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
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Header bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_lazyscroll_logo),
                contentDescription = "LazyScroll logo",
                tint = androidx.compose.ui.graphics.Color.Unspecified,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "LazyScroll",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                StatusPill(status = status)
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = colors.textSecondary
                )
            }
        }

        // Permission warning card when missing
        if (status == ServiceStatus.WAITING_FOR_PERMISSION || status == ServiceStatus.UNAVAILABLE) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = colors.warning.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, colors.warning.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = colors.warning
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (status == ServiceStatus.WAITING_FOR_PERMISSION) {
                                "Accessibility permission required"
                            } else {
                                "Service is not connected"
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (status == ServiceStatus.WAITING_FOR_PERMISSION) {
                            "LazyScroll needs Accessibility access to detect volume buttons and perform vertical swipes."
                        } else {
                            "Permission is enabled in Android Settings, but the service is waiting to reconnect (common after an update or restart). If it stays unavailable, toggle LazyScroll off and back on in Accessibility Settings."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onOpenPermissions,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.warning,
                            contentColor = colors.background
                        )
                    ) {
                        Text("Set Up Permission", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Conflict notice if another key-filtering accessibility service is active
        if (conflictingServices.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceElevated,
                border = BorderStroke(1.dp, colors.divider)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = colors.warning,
                        modifier = Modifier.size(20.dp)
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

        // Center circular power button
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MasterPowerButton(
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
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = status.title,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (timerState.isActive) {
                    "Sleep timer active · ${FormatUtils.formatCountdown(timerState.remainingSeconds)} left"
                } else {
                    status.subtitle
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (timerState.isActive) colors.secondaryAccent else colors.textSecondary,
                textAlign = TextAlign.Center
            )
        }

        // Active mapping summary
        val downSingle = settings.effectiveMappingFor(isVolumeDown = true, appRule = null).singlePress.shortLabel
        val upSingle = settings.effectiveMappingFor(isVolumeDown = false, appRule = null).singlePress.shortLabel
        SectionCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MappingSummaryRow("Volume Down", downSingle)
                MappingSummaryRow("Volume Up", upSingle)
                MappingSummaryRow(
                    "Hold Volume",
                    if (settings.longPressEnabled) "Adjust media volume" else "Disabled"
                )
            }
        }

        // Quick action 2x2 grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                title = "Manage Apps",
                subtitle = "$selectedAppsCount selected",
                icon = Icons.Rounded.Apps,
                modifier = Modifier.weight(1f),
                onClick = onOpenApps
            )
            QuickActionCard(
                title = "Button Controls",
                subtitle = if (settings.reverseDirection) "Reversed" else "Default",
                icon = Icons.Rounded.Tune,
                modifier = Modifier.weight(1f),
                onClick = onOpenControls
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                title = "Test Gestures",
                subtitle = "12-page feed",
                icon = Icons.Rounded.SwipeVertical,
                modifier = Modifier.weight(1f),
                onClick = onOpenPlayground
            )
            QuickActionCard(
                title = "Sleep Timer",
                subtitle = if (timerState.isActive) FormatUtils.formatCountdown(timerState.remainingSeconds) else "Auto-pause",
                icon = Icons.Rounded.Timer,
                modifier = Modifier.weight(1f),
                onClick = onOpenTimer
            )
        }

        // Bed Mode quick toggle card
        SectionCard(onClick = { onToggleBedMode(!settings.bedModeEnabled) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(
                    icon = Icons.Rounded.Bedtime,
                    tint = if (settings.bedModeEnabled) colors.secondaryAccent else colors.accent
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bed Mode",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = if (settings.bedModeEnabled) {
                            "On · Dark, gentle swipes, reduced motion"
                        } else {
                            "Calm nighttime preset for comfortable scrolling"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
                Text(
                    text = if (settings.bedModeEnabled) "ON" else "OFF",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (settings.bedModeEnabled) colors.secondaryAccent else colors.textSecondary
                )
            }
        }

        // Daily summary when analytics are enabled
        if (settings.analyticsEnabled) {
            SectionCard(onClick = onOpenAnalytics) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconBadge(icon = Icons.Rounded.BarChart, tint = colors.secondaryAccent)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Today's summary",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "View all",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.accent
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatColumn("Swipes today", analytics.todaySwipes.toString())
                    StatColumn("Active time", FormatUtils.formatDurationHuman(analytics.totalActiveDurationSec))
                    StatColumn("Selected apps", selectedAppsCount.toString())
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun MasterPowerButton(
    active: Boolean,
    reducedAnimations: Boolean,
    onClick: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    val pulseScale = if (active && !reducedAnimations) {
        val transition = rememberInfiniteTransition(label = "power_pulse")
        val s by transition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(1600, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ring_scale"
        )
        s
    } else {
        1.0f
    }

    val ringColor by animateColorAsState(
        targetValue = if (active) colors.accent else colors.divider,
        label = "ring_color"
    )
    val iconColor by animateColorAsState(
        targetValue = if (active) colors.background else colors.textSecondary,
        label = "icon_color"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(164.dp)
    ) {
        // Outer glow ring
        Box(
            modifier = Modifier
                .size(156.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(
                    if (active) {
                        Brush.radialGradient(
                            colors = listOf(
                                colors.accent.copy(alpha = 0.28f),
                                colors.accent.copy(alpha = 0.04f)
                            )
                        )
                    } else {
                        Brush.radialGradient(
                            colors = listOf(
                                colors.surfaceElevated.copy(alpha = 0.5f),
                                colors.background
                            )
                        )
                    }
                )
        )

        // Interactive button surface
        Surface(
            modifier = Modifier
                .size(122.dp)
                .clip(CircleShape)
                .clickable(role = Role.Switch, onClick = onClick)
                .semantics {
                    contentDescription = if (active) "Turn LazyScroll off" else "Turn LazyScroll on"
                },
            shape = CircleShape,
            color = if (active) colors.accent else colors.surface,
            border = BorderStroke(2.5.dp, ringColor)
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
}

@Composable
private fun MappingSummaryRow(label: String, action: String) {
    val colors = LazyScrollThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )
        Text(
            text = "→  $action",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textPrimary,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    SectionCard(modifier = modifier, onClick = onClick) {
        IconBadge(icon = icon, tint = colors.accent)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary
        )
    }
}

@Composable
private fun StatColumn(label: String, value: String) {
    val colors = LazyScrollThemeTokens.colors
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary
        )
    }
}
