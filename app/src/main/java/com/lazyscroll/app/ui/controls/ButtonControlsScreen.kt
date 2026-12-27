package com.lazyscroll.app.ui.controls

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.lazyscroll.app.core.constants.LazyScrollConstants
import com.lazyscroll.app.core.model.ButtonAction
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.core.model.PressType
import com.lazyscroll.app.ui.components.ScreenTopBar
import com.lazyscroll.app.ui.components.SecondaryButton
import com.lazyscroll.app.ui.components.SectionCard
import com.lazyscroll.app.ui.components.SectionHeader
import com.lazyscroll.app.ui.components.SettingsNavRow
import com.lazyscroll.app.ui.components.SettingsToggleRow
import com.lazyscroll.app.ui.theme.LazyScrollSpacing
import com.lazyscroll.app.ui.theme.LazyScrollThemeTokens
import kotlin.math.roundToInt

private data class SheetTarget(
    val isVolumeDown: Boolean,
    val pressType: PressType
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ButtonControlsScreen(
    settings: LazyScrollSettings,
    onSelectAction: (isVolumeDown: Boolean, pressType: PressType, action: ButtonAction) -> Unit,
    onReverseDirection: (Boolean) -> Unit,
    onDoublePressEnabled: (Boolean) -> Unit,
    onLongPressEnabled: (Boolean) -> Unit,
    onLongPressThreshold: (Long) -> Unit,
    onDoublePressThreshold: (Long) -> Unit,
    onHapticEnabled: (Boolean) -> Unit,
    onResetDefaults: () -> Unit,
    onOpenGestureSettings: () -> Unit,
    onOpenBluetooth: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    var selectedVolumeDown by remember { mutableStateOf(true) }
    var sheetTarget by remember { mutableStateOf<SheetTarget?>(null) }
    var showAdvanced by remember { mutableStateOf(false) }

    val volDownEffective = settings.effectiveMappingFor(isVolumeDown = true, appRule = null)
    val volUpEffective = settings.effectiveMappingFor(isVolumeDown = false, appRule = null)
    val activeMapping = if (selectedVolumeDown) volDownEffective else volUpEffective
    val rawMapping = if (selectedVolumeDown) settings.volumeDownMapping else settings.volumeUpMapping

    val hasConflict = volDownEffective.singlePress == volUpEffective.singlePress &&
        volDownEffective.singlePress != ButtonAction.NONE

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ScreenTopBar(
            title = "Controls",
            subtitle = "Physical volume buttons & gestures"
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = LazyScrollSpacing.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (hasConflict) {
                Surface(
                    shape = RoundedCornerShape(LazyScrollSpacing.RadiusSmall),
                    color = colors.warning.copy(alpha = 0.12f),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = colors.warning, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Both volume buttons perform ${volDownEffective.singlePress.shortLabel} on single press.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                    }
                }
            }

            // Minimal smartphone illustration highlighting selected physical volume button
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Canvas(modifier = Modifier.size(width = 76.dp, height = 128.dp)) {
                        val phoneW = size.width - 14f
                        drawRoundRect(
                            color = colors.surfaceContainer,
                            topLeft = Offset(0f, 4f),
                            size = Size(phoneW, size.height - 8f),
                            cornerRadius = CornerRadius(18f, 18f)
                        )
                        drawRoundRect(
                            color = colors.outline,
                            topLeft = Offset(0f, 4f),
                            size = Size(phoneW, size.height - 8f),
                            cornerRadius = CornerRadius(18f, 18f),
                            style = Stroke(width = 2.5f)
                        )
                        // Highlighted Volume Up button
                        drawLine(
                            color = if (!selectedVolumeDown) colors.primary else colors.outline,
                            start = Offset(phoneW + 7f, size.height * 0.24f),
                            end = Offset(phoneW + 7f, size.height * 0.39f),
                            strokeWidth = if (!selectedVolumeDown) 7f else 4f,
                            cap = StrokeCap.Round
                        )
                        // Highlighted Volume Down button
                        drawLine(
                            color = if (selectedVolumeDown) colors.primary else colors.outline,
                            start = Offset(phoneW + 7f, size.height * 0.45f),
                            end = Offset(phoneW + 7f, size.height * 0.60f),
                            strokeWidth = if (selectedVolumeDown) 7f else 4f,
                            cap = StrokeCap.Round
                        )
                        // Minimal swipe preview line inside phone
                        val singleAction = activeMapping.singlePress
                        if (singleAction == ButtonAction.SWIPE_UP || singleAction == ButtonAction.SWIPE_DOWN) {
                            val cx = phoneW / 2f
                            val topY = size.height * 0.30f
                            val botY = size.height * 0.72f
                            val targetY = if (singleAction == ButtonAction.SWIPE_UP) topY else botY
                            drawLine(
                                color = colors.primary.copy(alpha = 0.4f),
                                start = Offset(cx, topY),
                                end = Offset(cx, botY),
                                strokeWidth = 4f,
                                cap = StrokeCap.Round
                            )
                            drawCircle(
                                color = colors.primary,
                                radius = 6.5f,
                                center = Offset(cx, targetY)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (selectedVolumeDown) "Volume Down" else "Volume Up",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Tap a button below to edit its press actions.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = selectedVolumeDown,
                                onClick = { selectedVolumeDown = true },
                                label = { Text("Vol Down") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.primaryContainer,
                                    selectedLabelColor = colors.onPrimaryContainer
                                )
                            )
                            FilterChip(
                                selected = !selectedVolumeDown,
                                onClick = { selectedVolumeDown = false },
                                label = { Text("Vol Up") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.primaryContainer,
                                    selectedLabelColor = colors.onPrimaryContainer
                                )
                            )
                        }
                    }
                }
            }

            SectionHeader("${if (selectedVolumeDown) "Volume Down" else "Volume Up"} actions")
            SectionCard {
                MappingRow("Single press", activeMapping.singlePress.label) {
                    sheetTarget = SheetTarget(selectedVolumeDown, PressType.SINGLE)
                }
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                MappingRow(
                    "Double press",
                    if (settings.doublePressEnabled) rawMapping.doublePress.label else "Disabled (keeps tap instant)",
                    dimmed = !settings.doublePressEnabled
                ) {
                    sheetTarget = SheetTarget(selectedVolumeDown, PressType.DOUBLE)
                }
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                MappingRow(
                    "Long press",
                    if (settings.longPressEnabled) rawMapping.longPress.label else "Disabled",
                    dimmed = !settings.longPressEnabled
                ) {
                    sheetTarget = SheetTarget(selectedVolumeDown, PressType.LONG)
                }
            }

            SectionHeader("General behaviour")
            SectionCard {
                SettingsToggleRow(
                    title = "Reverse direction",
                    subtitle = if (settings.reverseDirection) "Vol Up → Next · Vol Down → Previous" else "Vol Down → Next · Vol Up → Previous",
                    checked = settings.reverseDirection,
                    onCheckedChange = onReverseDirection,
                    icon = Icons.Rounded.SwapVert
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                SettingsToggleRow(
                    title = "Haptic feedback",
                    subtitle = "Subtle vibration when a swipe completes",
                    checked = settings.hapticFeedbackEnabled,
                    onCheckedChange = onHapticEnabled,
                    icon = Icons.Rounded.Vibration
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                SettingsNavRow(
                    title = "Gesture settings & preview",
                    subtitle = "${settings.gestureDurationMs} ms · ${(settings.swipeDistance * 100).roundToInt()}% distance",
                    icon = Icons.Rounded.Gesture,
                    onClick = onOpenGestureSettings
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                SettingsNavRow(
                    title = "Bluetooth remote",
                    subtitle = if (settings.bluetoothEnabled) "${settings.bluetoothMappings.size} key(s) mapped" else "Optional HID keys",
                    icon = Icons.Rounded.Bluetooth,
                    onClick = onOpenBluetooth
                )
            }

            // Collapsible Advanced timing section
            SectionCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable(role = Role.Button) { showAdvanced = !showAdvanced },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Advanced timing", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                        Text("Long-press & double-press detection windows", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                    }
                    Icon(
                        imageVector = if (showAdvanced) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (showAdvanced) "Collapse" else "Expand",
                        tint = colors.textSecondary
                    )
                }

                AnimatedVisibility(visible = showAdvanced) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                        SettingsToggleRow(
                            title = "Long press actions",
                            subtitle = "Hold volume buttons to adjust media volume",
                            checked = settings.longPressEnabled,
                            onCheckedChange = onLongPressEnabled
                        )
                        if (settings.longPressEnabled) {
                            Text(
                                text = "Long press threshold: ${settings.longPressThresholdMs} ms",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                            Slider(
                                value = settings.longPressThresholdMs.toFloat(),
                                onValueChange = { onLongPressThreshold(it.roundToInt().toLong()) },
                                valueRange = LazyScrollConstants.MIN_LONG_PRESS_MS.toFloat()..LazyScrollConstants.MAX_LONG_PRESS_MS.toFloat(),
                                colors = SliderDefaults.colors(thumbColor = colors.primary, activeTrackColor = colors.primary)
                            )
                        }
                        HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                        SettingsToggleRow(
                            title = "Double press actions",
                            subtitle = "Disabled by default to prevent single-press delay",
                            checked = settings.doublePressEnabled,
                            onCheckedChange = onDoublePressEnabled
                        )
                        if (settings.doublePressEnabled) {
                            Text(
                                text = "Double press window: ${settings.doublePressThresholdMs} ms",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                            Slider(
                                value = settings.doublePressThresholdMs.toFloat(),
                                onValueChange = { onDoublePressThreshold(it.roundToInt().toLong()) },
                                valueRange = LazyScrollConstants.MIN_DOUBLE_PRESS_MS.toFloat()..LazyScrollConstants.MAX_DOUBLE_PRESS_MS.toFloat(),
                                colors = SliderDefaults.colors(thumbColor = colors.primary, activeTrackColor = colors.primary)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            SecondaryButton(text = "Restore default mappings", onClick = onResetDefaults)
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    val currentTarget = sheetTarget
    if (currentTarget != null) {
        val currentSelection = if (currentTarget.isVolumeDown) {
            settings.volumeDownMapping.actionFor(currentTarget.pressType)
        } else {
            settings.volumeUpMapping.actionFor(currentTarget.pressType)
        }
        val title = "${if (currentTarget.isVolumeDown) "Volume Down" else "Volume Up"} · ${currentTarget.pressType.label}"

        ModalBottomSheet(
            onDismissRequest = { sheetTarget = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.surfaceContainer
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                ButtonAction.entries.forEach { action ->
                    val selected = action == currentSelection
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(LazyScrollSpacing.RadiusSmall))
                            .background(if (selected) colors.primaryContainer else colors.surface)
                            .clickable(role = Role.RadioButton) {
                                onSelectAction(currentTarget.isVolumeDown, currentTarget.pressType, action)
                                sheetTarget = null
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = action.label,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (selected) colors.onPrimaryContainer else colors.textPrimary
                            )
                            Text(
                                text = action.description,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) colors.onPrimaryContainer.copy(alpha = 0.8f) else colors.textSecondary
                            )
                        }
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = colors.onPrimaryContainer)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MappingRow(
    title: String,
    value: String,
    dimmed: Boolean = false,
    onClick: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textPrimary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = if (dimmed) colors.textSecondary else colors.primary
        )
    }
}
