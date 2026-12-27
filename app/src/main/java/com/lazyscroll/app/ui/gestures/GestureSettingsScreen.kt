package com.lazyscroll.app.ui.gestures

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lazyscroll.app.core.constants.LazyScrollConstants
import com.lazyscroll.app.core.model.GesturePreset
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.ui.components.ScreenTopBar
import com.lazyscroll.app.ui.components.SectionCard
import com.lazyscroll.app.ui.theme.LazyScrollThemeTokens
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun GestureSettingsScreen(
    settings: LazyScrollSettings,
    onApplyPreset: (GesturePreset) -> Unit,
    onDurationChange: (Long) -> Unit,
    onDistanceChange: (Float) -> Unit,
    onXFractionChange: (Float) -> Unit,
    onCooldownChange: (Long) -> Unit,
    onTestSwipe: (swipeUp: Boolean, onDone: (String) -> Unit) -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    val scope = rememberCoroutineScope()
    val animProgress = remember { Animatable(0f) }
    var lastDirectionUp by remember { mutableStateOf(true) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    fun playPreview(swipeUp: Boolean) {
        lastDirectionUp = swipeUp
        scope.launch {
            animProgress.snapTo(0f)
            animProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = settings.gestureDurationMs.toInt().coerceIn(120, 600),
                    easing = FastOutSlowInEasing
                )
            )
        }
        onTestSwipe(swipeUp) { result ->
            feedbackMessage = "Last test: $result"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ScreenTopBar(
            title = "Gesture Settings",
            subtitle = "Adjust swipe path, speed, and cooldown",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Interactive phone preview canvas
            SectionCard {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(width = 120.dp, height = 196.dp)) {
                        drawRoundRect(
                            color = colors.surfaceElevated,
                            topLeft = Offset.Zero,
                            size = size,
                            cornerRadius = CornerRadius(24f, 24f)
                        )
                        drawRoundRect(
                            color = colors.divider,
                            topLeft = Offset.Zero,
                            size = size,
                            cornerRadius = CornerRadius(24f, 24f),
                            style = Stroke(width = 4f)
                        )

                        // Top & bottom safe area indicators
                        val topSafe = size.height * LazyScrollConstants.MIN_VERTICAL_MARGIN_FRACTION
                        val bottomSafe = size.height * LazyScrollConstants.MAX_VERTICAL_MARGIN_FRACTION
                        drawLine(
                            color = colors.divider.copy(alpha = 0.6f),
                            start = Offset(12f, topSafe),
                            end = Offset(size.width - 12f, topSafe),
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = colors.divider.copy(alpha = 0.6f),
                            start = Offset(12f, bottomSafe),
                            end = Offset(size.width - 12f, bottomSafe),
                            strokeWidth = 2f
                        )

                        // Computed swipe path
                        val x = size.width * settings.swipeXFraction
                        val half = settings.swipeDistance / 2f
                        val topY = size.height * (0.5f - half).coerceAtLeast(LazyScrollConstants.MIN_VERTICAL_MARGIN_FRACTION)
                        val bottomY = size.height * (0.5f + half).coerceAtMost(LazyScrollConstants.MAX_VERTICAL_MARGIN_FRACTION)

                        val startY = if (lastDirectionUp) bottomY else topY
                        val endY = if (lastDirectionUp) topY else bottomY
                        val currentY = startY + (endY - startY) * animProgress.value

                        drawLine(
                            color = colors.accent.copy(alpha = 0.45f),
                            start = Offset(x, startY),
                            end = Offset(x, endY),
                            strokeWidth = 7f,
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = colors.secondaryAccent,
                            radius = 10f,
                            center = Offset(x, startY)
                        )
                        drawCircle(
                            color = colors.accent,
                            radius = 13f,
                            center = Offset(x, currentY)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { playPreview(swipeUp = true) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.background
                        )
                    ) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Test Up", fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = { playPreview(swipeUp = false) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Test Down", color = colors.textPrimary)
                    }
                }
                if (feedbackMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = feedbackMessage.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.secondaryAccent
                    )
                }
            }

            // Speed presets
            SectionCard {
                Text("Quick presets", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GesturePreset.entries.forEach { preset ->
                        val selected = settings.gestureDurationMs == preset.durationMs &&
                            settings.gestureCooldownMs == preset.cooldownMs
                        FilterChip(
                            selected = selected,
                            onClick = { onApplyPreset(preset) },
                            label = { Text(preset.label) },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.accent.copy(alpha = 0.2f),
                                selectedLabelColor = colors.accent
                            )
                        )
                    }
                }
            }

            // Sliders
            SectionCard {
                SliderSetting(
                    label = "Swipe duration",
                    valueText = "${settings.gestureDurationMs} ms",
                    value = settings.gestureDurationMs.toFloat(),
                    range = LazyScrollConstants.MIN_GESTURE_DURATION_MS.toFloat()..LazyScrollConstants.MAX_GESTURE_DURATION_MS.toFloat(),
                    onValueChange = { onDurationChange(it.roundToInt().toLong()) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                SliderSetting(
                    label = "Swipe distance",
                    valueText = "${(settings.swipeDistance * 100).roundToInt()}%",
                    value = settings.swipeDistance,
                    range = LazyScrollConstants.MIN_SWIPE_DISTANCE..LazyScrollConstants.MAX_SWIPE_DISTANCE,
                    onValueChange = onDistanceChange
                )
                Spacer(modifier = Modifier.height(8.dp))
                SliderSetting(
                    label = "Horizontal position",
                    valueText = "${(settings.swipeXFraction * 100).roundToInt()}% from left",
                    value = settings.swipeXFraction,
                    range = LazyScrollConstants.MIN_SWIPE_X_FRACTION..LazyScrollConstants.MAX_SWIPE_X_FRACTION,
                    onValueChange = onXFractionChange
                )
                Spacer(modifier = Modifier.height(8.dp))
                SliderSetting(
                    label = "Gesture cooldown",
                    valueText = "${settings.gestureCooldownMs} ms",
                    value = settings.gestureCooldownMs.toFloat(),
                    range = LazyScrollConstants.MIN_GESTURE_COOLDOWN_MS.toFloat()..LazyScrollConstants.MAX_GESTURE_COOLDOWN_MS.toFloat(),
                    onValueChange = { onCooldownChange(it.roundToInt().toLong()) }
                )
            }

            OutlinedButton(
                onClick = onReset,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Restore default gesture settings", color = colors.textPrimary)
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SliderSetting(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
            Text(valueText, style = MaterialTheme.typography.bodyMedium, color = colors.accent, fontWeight = FontWeight.Medium)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = colors.accent, activeTrackColor = colors.accent)
        )
    }
}
