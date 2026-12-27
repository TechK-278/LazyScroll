package com.lazyscroll.app.ui.controls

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lazyscroll.app.core.constants.LazyScrollConstants
import com.lazyscroll.app.core.model.ButtonAction
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.core.model.PressType
import com.lazyscroll.app.ui.components.ScreenTopBar
import com.lazyscroll.app.ui.components.SectionCard
import com.lazyscroll.app.ui.components.SettingsNavRow
import com.lazyscroll.app.ui.components.SettingsToggleRow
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
    var sheetTarget by remember { mutableStateOf<SheetTarget?>(null) }

    val volDownEffective = settings.effectiveMappingFor(isVolumeDown = true, appRule = null)
    val volUpEffective = settings.effectiveMappingFor(isVolumeDown = false, appRule = null)

    val hasConflict = volDownEffective.singlePress == volUpEffective.singlePress &&
        volDownEffective.singlePress != ButtonAction.NONE

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ScreenTopBar(
            title = "Controls",
            subtitle = "Customise press, hold, and double-press actions"
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (hasConflict) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.warning.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, colors.warning.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = colors.warning)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Both volume buttons share the same single-press action (${volDownEffective.singlePress.shortLabel}).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                    }
                }
            }

            // Visual Volume Up card
            ButtonMappingCard(
                title = "Volume Up",
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                singleAction = volUpEffective.singlePress,
                doubleAction = settings.volumeUpMapping.doublePress,
                longAction = settings.volumeUpMapping.longPress,
                doubleEnabled = settings.doublePressEnabled,
                longEnabled = settings.longPressEnabled,
                onPick = { pressType -> sheetTarget = SheetTarget(isVolumeDown = false, pressType = pressType) }
            )

            // Visual Volume Down card
            ButtonMappingCard(
                title = "Volume Down",
                icon = Icons.AutoMirrored.Rounded.VolumeDown,
                singleAction = volDownEffective.singlePress,
                doubleAction = settings.volumeDownMapping.doublePress,
                longAction = settings.volumeDownMapping.longPress,
                doubleEnabled = settings.doublePressEnabled,
                longEnabled = settings.longPressEnabled,
                onPick = { pressType -> sheetTarget = SheetTarget(isVolumeDown = true, pressType = pressType) }
            )

            // Behavior switches & sliders
            SectionCard {
                SettingsToggleRow(
                    title = "Reverse button direction",
                    subtitle = if (settings.reverseDirection) "Vol Up → Next · Vol Down → Previous" else "Vol Down → Next · Vol Up → Previous",
                    checked = settings.reverseDirection,
                    onCheckedChange = onReverseDirection,
                    icon = Icons.Rounded.SwapVert
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 4.dp))
                SettingsToggleRow(
                    title = "Long press actions",
                    subtitle = "Hold volume buttons to adjust normal media volume",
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
                        colors = SliderDefaults.colors(thumbColor = colors.accent, activeTrackColor = colors.accent)
                    )
                }
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 4.dp))
                SettingsToggleRow(
                    title = "Double press actions",
                    subtitle = "Off by default to keep single-press navigation instant",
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
                        colors = SliderDefaults.colors(thumbColor = colors.accent, activeTrackColor = colors.accent)
                    )
                }
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 4.dp))
                SettingsToggleRow(
                    title = "Haptic feedback",
                    subtitle = "Subtle vibration when a swipe completes",
                    checked = settings.hapticFeedbackEnabled,
                    onCheckedChange = onHapticEnabled,
                    icon = Icons.Rounded.Vibration
                )
            }

            // Navigation to Gesture Settings & Bluetooth Remotes
            SectionCard {
                SettingsNavRow(
                    title = "Gesture settings & preview",
                    subtitle = "Tune swipe speed, distance, horizontal position & cooldown",
                    icon = Icons.Rounded.Gesture,
                    onClick = onOpenGestureSettings
                )
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 4.dp))
                SettingsNavRow(
                    title = "Bluetooth remote & external keys",
                    subtitle = if (settings.bluetoothEnabled) "${settings.bluetoothMappings.size} key(s) mapped" else "Optional HID remote support",
                    icon = Icons.Rounded.Bluetooth,
                    iconTint = colors.secondaryAccent,
                    onClick = onOpenBluetooth
                )
            }

            OutlinedButton(
                onClick = onResetDefaults,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Reset button mappings to defaults", color = colors.textPrimary)
            }

            Spacer(modifier = Modifier.height(16.dp))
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
            containerColor = colors.surfaceElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                ButtonAction.entries.forEach { action ->
                    val selected = action == currentSelection
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) colors.accent.copy(alpha = 0.14f) else colors.surface)
                            .clickable {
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
                                color = if (selected) colors.accent else colors.textPrimary,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                            Text(
                                text = action.description,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary
                            )
                        }
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = colors.accent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ButtonMappingCard(
    title: String,
    icon: ImageVector,
    singleAction: ButtonAction,
    doubleAction: ButtonAction,
    longAction: ButtonAction,
    doubleEnabled: Boolean,
    longEnabled: Boolean,
    onPick: (PressType) -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    SectionCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = colors.accent)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )
        }

        ActionPickerRow("Single press", singleAction.shortLabel) { onPick(PressType.SINGLE) }
        Spacer(modifier = Modifier.height(6.dp))
        ActionPickerRow(
            "Double press",
            if (doubleEnabled) doubleAction.shortLabel else "Disabled",
            dimmed = !doubleEnabled
        ) { onPick(PressType.DOUBLE) }
        Spacer(modifier = Modifier.height(6.dp))
        ActionPickerRow(
            "Long press",
            if (longEnabled) longAction.shortLabel else "Disabled",
            dimmed = !longEnabled
        ) { onPick(PressType.LONG) }
    }
}

@Composable
private fun ActionPickerRow(
    label: String,
    value: String,
    dimmed: Boolean = false,
    onClick: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfaceElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = if (dimmed) colors.textSecondary else colors.accent,
            fontWeight = FontWeight.SemiBold
        )
    }
}
