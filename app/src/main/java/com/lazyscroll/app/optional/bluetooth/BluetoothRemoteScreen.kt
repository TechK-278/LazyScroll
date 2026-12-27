package com.lazyscroll.app.optional.bluetooth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lazyscroll.app.core.model.ButtonAction
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.ui.components.ScreenTopBar
import com.lazyscroll.app.ui.components.SectionCard
import com.lazyscroll.app.ui.components.SettingsToggleRow
import com.lazyscroll.app.ui.theme.LazyScrollThemeTokens

private val allowedRemoteActions = listOf(
    ButtonAction.SWIPE_UP,
    ButtonAction.SWIPE_DOWN,
    ButtonAction.PAUSE_SCROLLING,
    ButtonAction.RESUME_SCROLLING
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BluetoothRemoteScreen(
    settings: LazyScrollSettings,
    permissionEnabled: Boolean,
    learningModeActive: Boolean,
    lastLearnedKeyCode: Int?,
    onToggleEnabled: (Boolean) -> Unit,
    onSetLearningMode: (Boolean) -> Unit,
    onSaveMapping: (Int, ButtonAction) -> Unit,
    onRemoveMapping: (Int) -> Unit,
    onBack: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    var selectedAction by remember { mutableStateOf(ButtonAction.SWIPE_UP) }

    DisposableEffect(Unit) {
        onDispose { onSetLearningMode(false) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ScreenTopBar(
            title = "Bluetooth Remote",
            subtitle = "Optional HID keyboards & presentation remotes",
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
                    title = "Enable external remote keys",
                    subtitle = "No extra Bluetooth permission needed — uses standard Android key events",
                    checked = settings.bluetoothEnabled,
                    onCheckedChange = onToggleEnabled,
                    icon = Icons.Rounded.Bluetooth
                )
            }

            SectionCard {
                Text(
                    text = "Learn a remote button",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (permissionEnabled) {
                        "Pick an action, tap \"Start learning\", then press any button on your paired Bluetooth remote."
                    } else {
                        "Enable Accessibility Service first so LazyScroll can detect your external remote's button press."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    allowedRemoteActions.forEach { action ->
                        FilterChip(
                            selected = selectedAction == action,
                            onClick = { selectedAction = action },
                            label = { Text(action.shortLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.accent.copy(alpha = 0.2f),
                                selectedLabelColor = colors.accent
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                if (lastLearnedKeyCode != null) {
                    Text(
                        text = "Detected key: ${BluetoothKeyHelper.readableKeyName(lastLearnedKeyCode)} (code $lastLearnedKeyCode)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryAccent,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onSaveMapping(lastLearnedKeyCode, selectedAction) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.background
                        )
                    ) {
                        Text("Save mapping → ${selectedAction.shortLabel}")
                    }
                } else {
                    Button(
                        onClick = { onSetLearningMode(!learningModeActive) },
                        enabled = permissionEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (learningModeActive) colors.warning else colors.accent,
                            contentColor = colors.background
                        )
                    ) {
                        Text(if (learningModeActive) "Listening… tap to cancel" else "Start learning button")
                    }
                }
            }

            SectionCard {
                Text(
                    text = "Mapped keys (${settings.bluetoothMappings.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (settings.bluetoothMappings.isEmpty()) {
                    Text(
                        text = "No external buttons mapped yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        settings.bluetoothMappings.forEach { mapping ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mapping.keyLabel,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "→ ${mapping.action.label}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.secondaryAccent
                                    )
                                }
                                IconButton(onClick = { onRemoveMapping(mapping.keyCode) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove ${mapping.keyLabel}",
                                        tint = colors.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            SectionCard {
                Text(
                    text = "Compatibility note",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Compatible with most Bluetooth keyboards, page turners, and presentation clickers that send standard Android key codes. Some camera-shutter remotes send mouse or volume-only signals and may not expose separate keys.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
