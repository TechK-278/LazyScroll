package com.lazyscroll.app.ui.apps

import android.graphics.drawable.Drawable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lazyscroll.app.core.constants.LazyScrollConstants
import com.lazyscroll.app.core.model.AppRule
import com.lazyscroll.app.core.model.ButtonAction
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.core.model.OperatingMode
import com.lazyscroll.app.core.utils.FormatUtils
import com.lazyscroll.app.ui.components.ScreenTopBar
import com.lazyscroll.app.ui.components.SectionCard
import com.lazyscroll.app.ui.components.SettingsToggleRow
import com.lazyscroll.app.ui.theme.LazyScrollThemeTokens
import kotlin.math.roundToInt

@Composable
fun AppConfigScreen(
    packageName: String,
    appName: String,
    globalSettings: LazyScrollSettings,
    loadIcon: (String) -> Drawable?,
    onUpdateRule: (AppRule) -> Unit,
    onResetDefaults: () -> Unit,
    onBack: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    val rule = globalSettings.appRules[packageName] ?: AppRule(packageName = packageName, enabled = false)
    val knownProfile = LazyScrollConstants.KNOWN_APPS[packageName]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ScreenTopBar(
            title = appName.ifBlank { FormatUtils.appLabelFromPackage(packageName) },
            subtitle = "App-specific scrolling rules",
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIconImage(packageName = packageName, appName = appName, loadIcon = loadIcon)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = appName,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = packageName,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = knownProfile?.note
                        ?: "LazyScroll uses App-wide mode by default. If you prefer normal volume control in this app, turn the switch off.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsToggleRow(
                    title = "Enable LazyScroll in this app",
                    checked = rule.enabled,
                    onCheckedChange = { onUpdateRule(rule.copy(enabled = it)) }
                )
            }

            SectionCard {
                Text(
                    text = "Operating mode",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                OperatingMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        RadioButton(
                            selected = rule.mode == mode,
                            onClick = { onUpdateRule(rule.copy(mode = mode)) },
                            colors = RadioButtonDefaults.colors(selectedColor = colors.accent)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Column(modifier = Modifier.padding(top = 8.dp)) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = mode.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            SectionCard {
                Text(
                    text = "Direction & custom buttons",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsToggleRow(
                    title = "Reverse direction for this app",
                    subtitle = if (rule.reverseDirection == null) "Inheriting global setting" else "Overridden for this app",
                    checked = rule.reverseDirection ?: globalSettings.reverseDirection,
                    onCheckedChange = { onUpdateRule(rule.copy(reverseDirection = it)) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Volume Down single press",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(null to "Global", ButtonAction.SWIPE_UP to "Next", ButtonAction.SWIPE_DOWN to "Prev").forEach { (action, label) ->
                        FilterChip(
                            selected = rule.volumeDownSingle == action,
                            onClick = { onUpdateRule(rule.copy(volumeDownSingle = action)) },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.accent.copy(alpha = 0.2f),
                                selectedLabelColor = colors.accent
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Volume Up single press",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(null to "Global", ButtonAction.SWIPE_DOWN to "Prev", ButtonAction.SWIPE_UP to "Next").forEach { (action, label) ->
                        FilterChip(
                            selected = rule.volumeUpSingle == action,
                            onClick = { onUpdateRule(rule.copy(volumeUpSingle = action)) },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.accent.copy(alpha = 0.2f),
                                selectedLabelColor = colors.accent
                            )
                        )
                    }
                }
            }

            SectionCard {
                Text(
                    text = "Swipe tuning (optional override)",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                val effectiveDuration = (rule.gestureDurationMs ?: globalSettings.gestureDurationMs).toFloat()
                Text(
                    text = "Swipe duration: ${effectiveDuration.roundToInt()} ms" +
                        if (rule.gestureDurationMs == null) " (global)" else "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Slider(
                    value = effectiveDuration,
                    onValueChange = { onUpdateRule(rule.copy(gestureDurationMs = it.roundToInt().toLong())) },
                    valueRange = LazyScrollConstants.MIN_GESTURE_DURATION_MS.toFloat()..LazyScrollConstants.MAX_GESTURE_DURATION_MS.toFloat(),
                    colors = SliderDefaults.colors(thumbColor = colors.accent, activeTrackColor = colors.accent)
                )

                val effectiveDistance = rule.swipeDistance ?: globalSettings.swipeDistance
                Text(
                    text = "Swipe distance: ${(effectiveDistance * 100).roundToInt()}% of height" +
                        if (rule.swipeDistance == null) " (global)" else "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Slider(
                    value = effectiveDistance,
                    onValueChange = { onUpdateRule(rule.copy(swipeDistance = it)) },
                    valueRange = LazyScrollConstants.MIN_SWIPE_DISTANCE..LazyScrollConstants.MAX_SWIPE_DISTANCE,
                    colors = SliderDefaults.colors(thumbColor = colors.accent, activeTrackColor = colors.accent)
                )
            }

            OutlinedButton(
                onClick = onResetDefaults,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Reset to global defaults", color = colors.textPrimary)
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
