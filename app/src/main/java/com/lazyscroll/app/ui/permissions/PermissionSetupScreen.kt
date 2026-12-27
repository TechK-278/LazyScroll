package com.lazyscroll.app.ui.permissions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SwipeVertical
import androidx.compose.material.icons.rounded.ToggleOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lazyscroll.app.ui.components.IconBadge
import com.lazyscroll.app.ui.components.ScreenTopBar
import com.lazyscroll.app.ui.components.SectionCard
import com.lazyscroll.app.ui.theme.LazyScrollThemeTokens

@Composable
fun PermissionSetupScreen(
    permissionEnabled: Boolean,
    consentGiven: Boolean,
    onEnableClick: () -> Unit,
    onMaybeLater: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    val colors = LazyScrollThemeTokens.colors
    var agreed by remember(consentGiven) { mutableStateOf(consentGiven) }
    var showInstructions by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ScreenTopBar(
            title = "Accessibility Access",
            subtitle = "Transparent, local-only permission setup",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (permissionEnabled) {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = colors.success,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Accessibility Service is enabled",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.success
                            )
                            Text(
                                text = "You can return home and toggle LazyScroll anytime.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            SectionCard {
                Text(
                    text = "Why LazyScroll needs this",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Android only lets an Accessibility Service detect physical volume button presses and perform swipe gestures over other apps without root access.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }

            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    DisclosureRow(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        title = "Button press detection",
                        body = "Listens for Volume Up/Down presses (and optional Bluetooth remote keys) only while a selected app is open."
                    )
                    DisclosureRow(
                        icon = Icons.Rounded.SwipeVertical,
                        title = "Swipe gestures",
                        body = "Dispatches vertical swipe gestures on screen so you can move to the next or previous short video."
                    )
                    DisclosureRow(
                        icon = Icons.Rounded.Lock,
                        title = "What stays private",
                        body = "Window content retrieval is turned OFF. LazyScroll never reads screen text, messages, passwords, or uploads anything online."
                    )
                    DisclosureRow(
                        icon = Icons.Rounded.ToggleOff,
                        title = "Easy to turn off",
                        body = "Disable LazyScroll from the Home screen, the Quick Settings tile, or Android Accessibility Settings at any time."
                    )
                }
            }

            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = agreed,
                        onCheckedChange = { agreed = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = colors.accent,
                            checkmarkColor = colors.background
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "I understand how LazyScroll uses Accessibility Service locally on my device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onEnableClick,
                enabled = agreed || permissionEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = colors.background
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccessibilityNew,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (permissionEnabled) "Open Accessibility Settings" else "Enable Accessibility Service",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedButton(
                onClick = { showInstructions = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("View Instructions", color = colors.textPrimary)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TextButton(onClick = onMaybeLater) {
                    Text(
                        text = if (permissionEnabled) "Done" else "Maybe Later",
                        color = colors.textSecondary
                    )
                }
                TextButton(onClick = onOpenPrivacyPolicy) {
                    Text("Privacy Policy", color = colors.accent)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showInstructions) {
        AlertDialog(
            onDismissRequest = { showInstructions = false },
            containerColor = colors.surfaceElevated,
            title = {
                Text("How to enable LazyScroll", color = colors.textPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("1. Tap \"Enable Accessibility Service\" to open Android Settings.", color = colors.textSecondary)
                    Text("2. Select \"Installed apps\" or \"Downloaded services\".", color = colors.textSecondary)
                    Text("3. Tap \"LazyScroll Button Scrolling\".", color = colors.textSecondary)
                    Text("4. Turn the switch ON and confirm the Android dialog.", color = colors.textSecondary)
                    Text(
                        "Android 13+ sideload tip: If the toggle is greyed out as \"Restricted setting\", open App Info → ⋮ menu → Allow restricted settings, then return here.",
                        color = colors.warning,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showInstructions = false }) {
                    Text("Got it", color = colors.accent)
                }
            }
        )
    }
}

@Composable
private fun DisclosureRow(
    icon: ImageVector,
    title: String,
    body: String
) {
    val colors = LazyScrollThemeTokens.colors
    Row(verticalAlignment = Alignment.Top) {
        IconBadge(icon = icon, tint = colors.accent)
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textPrimary,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        }
    }
}
