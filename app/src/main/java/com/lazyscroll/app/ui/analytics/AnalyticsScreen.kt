package com.lazyscroll.app.ui.analytics

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lazyscroll.app.core.model.AnalyticsSummary
import com.lazyscroll.app.core.utils.FormatUtils
import com.lazyscroll.app.ui.components.ScreenTopBar
import com.lazyscroll.app.ui.components.SectionCard
import com.lazyscroll.app.ui.components.SettingsToggleRow
import com.lazyscroll.app.ui.theme.LazyScrollThemeTokens

@Composable
fun AnalyticsScreen(
    analytics: AnalyticsSummary,
    analyticsEnabled: Boolean,
    onToggleAnalytics: (Boolean) -> Unit,
    onClearAnalytics: () -> Unit,
    onBack: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    var confirmClear by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ScreenTopBar(
            title = "Local Analytics",
            subtitle = "Stored strictly on this device",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard {
                SettingsToggleRow(
                    title = "Record local usage stats",
                    subtitle = "Only counts swipe totals per app & day — never content or keys",
                    checked = analyticsEnabled,
                    onCheckedChange = onToggleAnalytics
                )
            }

            if (analytics.totalSwipes == 0) {
                SectionCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BarChart,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No usage data yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Real swipe totals will appear here once you scroll inside an enabled app.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                // Summary metrics grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard("Total swipes", analytics.totalSwipes.toString(), Modifier.weight(1f))
                    MetricCard("Today", analytics.todaySwipes.toString(), Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard("Last 7 days", analytics.weeklySwipes.toString(), Modifier.weight(1f))
                    MetricCard("Active time", FormatUtils.formatDurationHuman(analytics.totalActiveDurationSec), Modifier.weight(1f))
                }

                // Next vs Previous ratio bar
                SectionCard {
                    Text("Direction breakdown", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    Spacer(modifier = Modifier.height(10.dp))
                    val total = (analytics.totalNextCount + analytics.totalPreviousCount).coerceAtLeast(1)
                    val nextFraction = analytics.totalNextCount.toFloat() / total.toFloat()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.surfaceElevated)
                    ) {
                        if (nextFraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .weight(nextFraction)
                                    .height(14.dp)
                                    .background(colors.accent)
                            )
                        }
                        if (nextFraction < 1f) {
                            Box(
                                modifier = Modifier
                                    .weight(1f - nextFraction)
                                    .height(14.dp)
                                    .background(colors.secondaryAccent)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Next: ${analytics.totalNextCount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.accent
                        )
                        Text(
                            text = "Previous: ${analytics.totalPreviousCount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.secondaryAccent
                        )
                    }
                }

                // 7-day bar chart
                SectionCard {
                    Text("Last 7 days", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    Spacer(modifier = Modifier.height(14.dp))
                    val maxVal = (analytics.dailySeries.maxOfOrNull { it.total } ?: 1).coerceAtLeast(1)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                    ) {
                        val count = analytics.dailySeries.size.coerceAtLeast(1)
                        val slotWidth = size.width / count
                        val barWidth = (slotWidth * 0.48f).coerceAtMost(36f)
                        analytics.dailySeries.forEachIndexed { idx, day ->
                            val frac = day.total.toFloat() / maxVal.toFloat()
                            val barH = (size.height * frac).coerceAtLeast(if (day.total > 0) 8f else 4f)
                            val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                            drawRoundRect(
                                color = if (day.total > 0) colors.accent else colors.surfaceElevated,
                                topLeft = Offset(left, size.height - barH),
                                size = Size(barWidth, barH),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        analytics.dailySeries.forEach { day ->
                            Text(
                                text = day.label.take(3),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary
                            )
                        }
                    }
                }

                // Top enabled apps
                if (analytics.topApps.isNotEmpty()) {
                    SectionCard {
                        Text("Most used apps", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            analytics.topApps.forEach { stat ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = FormatUtils.appLabelFromPackage(stat.packageName),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = FormatUtils.formatDurationHuman(stat.activeDurationSec),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.textSecondary
                                        )
                                    }
                                    Text(
                                        text = "${stat.totalSwipes} swipes",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.accent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { confirmClear = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = colors.error)
                Spacer(modifier = Modifier.size(6.dp))
                Text("Clear analytics data", color = colors.error)
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Clear local analytics?", color = colors.textPrimary) },
            text = { Text("This removes all swipe counters stored on your device. Your settings stay unchanged.", color = colors.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    onClearAnalytics()
                    confirmClear = false
                }) {
                    Text("Clear", color = colors.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = LazyScrollThemeTokens.colors
    SectionCard(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = colors.textPrimary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary
        )
    }
}
