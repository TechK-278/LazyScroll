package com.lazyscroll.app.ui.timer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lazyscroll.app.core.utils.FormatUtils
import com.lazyscroll.app.engine.TimerManager
import com.lazyscroll.app.ui.components.ScreenTopBar
import com.lazyscroll.app.ui.components.SectionCard
import com.lazyscroll.app.ui.components.SettingsToggleRow
import com.lazyscroll.app.ui.theme.LazyScrollThemeTokens

private val presetMinutes = listOf(5, 10, 15, 30, 45, 60)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SleepTimerScreen(
    timerState: TimerManager.TimerState,
    notifyEnabled: Boolean,
    onStartMinutes: (Int) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onCancel: () -> Unit,
    onNotifyToggle: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    var showCustomDialog by remember { mutableStateOf(false) }
    var customInput by remember { mutableStateOf("20") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ScreenTopBar(
            title = "Sleep Timer",
            subtitle = "Auto-pause scrolling & restore normal volume",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Circular countdown dial
            Box(
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .size(220.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 14.dp.toPx()
                    drawArc(
                        color = colors.surfaceElevated,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    if (timerState.isActive) {
                        drawArc(
                            color = if (timerState.isPaused) colors.warning else colors.accent,
                            startAngle = -90f,
                            sweepAngle = 360f * timerState.progress,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (timerState.isActive) {
                            FormatUtils.formatCountdown(timerState.remainingSeconds)
                        } else {
                            "00:00"
                        },
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = when {
                            timerState.isRunning -> "Running"
                            timerState.isPaused -> "Paused"
                            else -> "Choose a duration"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }

            // Playback controls when active
            if (timerState.isActive) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { if (timerState.isRunning) onPause() else onResume() },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.background
                        )
                    ) {
                        Icon(
                            imageVector = if (timerState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (timerState.isRunning) "Pause" else "Resume", fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Stop, contentDescription = null, tint = colors.error)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cancel", color = colors.error)
                    }
                }
            }

            SectionCard {
                Text(
                    text = "Preset durations",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetMinutes.forEach { minutes ->
                        FilterChip(
                            selected = timerState.totalSeconds == minutes * 60L && timerState.isActive,
                            onClick = { onStartMinutes(minutes) },
                            label = { Text("$minutes min") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.accent.copy(alpha = 0.2f),
                                selectedLabelColor = colors.accent
                            )
                        )
                    }
                    FilterChip(
                        selected = false,
                        onClick = { showCustomDialog = true },
                        label = { Text("Custom…") }
                    )
                }
            }

            SectionCard {
                SettingsToggleRow(
                    title = "Notify when timer ends",
                    subtitle = "LazyScroll pauses remapping and never locks your phone or closes apps",
                    checked = notifyEnabled,
                    onCheckedChange = onNotifyToggle,
                    icon = Icons.Rounded.Notifications
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showCustomDialog) {
        AlertDialog(
            onDismissRequest = { showCustomDialog = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Custom duration (minutes)", color = colors.textPrimary) },
            text = {
                OutlinedTextField(
                    value = customInput,
                    onValueChange = { if (it.length <= 3) customInput = it.filter(Char::isDigit) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    label = { Text("Minutes (1–180)") }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val mins = customInput.toIntOrNull()?.coerceIn(1, 180)
                        if (mins != null) onStartMinutes(mins)
                        showCustomDialog = false
                    }
                ) {
                    Text("Start", color = colors.accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDialog = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }
}
