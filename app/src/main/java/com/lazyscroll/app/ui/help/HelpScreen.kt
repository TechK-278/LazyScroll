package com.lazyscroll.app.ui.help

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lazyscroll.app.core.utils.AccessibilityHelper
import com.lazyscroll.app.ui.components.ScreenTopBar
import com.lazyscroll.app.ui.components.SectionCard
import com.lazyscroll.app.ui.theme.LazyScrollThemeTokens

private data class HelpTopic(val question: String, val answer: String)

private val helpTopics = listOf(
    HelpTopic(
        "Accessibility Service is not enabled",
        "Go to Android Settings → Accessibility → Installed apps / Downloaded services → LazyScroll Button Scrolling, and turn it on. If it is greyed out as a 'Restricted setting' on Android 13+, open App Info → tap the ⋮ menu → Allow restricted settings."
    ),
    HelpTopic(
        "Volume buttons still change volume instead of scrolling",
        "Check three things: (1) Master switch on the Home screen is ON, (2) the app you are watching is enabled under the Apps tab, and (3) if Smart mode is enabled, try switching that app back to App-wide mode."
    ),
    HelpTopic(
        "Swipe gestures do not move the video",
        "Open Controls → Gesture settings and try increasing swipe distance (e.g. 55%–62%) or duration (240–320 ms). Also verify that LazyScroll is not blocked by battery optimization."
    ),
    HelpTopic(
        "Another accessibility service filters key events",
        "Android can have conflicts when two accessibility apps both intercept hardware volume keys. Temporarily disable the other key-filtering service to confirm."
    ),
    HelpTopic(
        "Instagram & YouTube screen compatibility",
        "Instagram contains Reels, chats, stories, and profiles in one package, and YouTube contains Shorts and regular videos. Use App-wide mode while watching Reels/Shorts, hold volume buttons to adjust volume, or pause quickly via the Quick Settings tile."
    ),
    HelpTopic(
        "Android 16 sensitive views restriction",
        "On Android 16 (API 36), system-hardened sensitive views may reject injected gestures from non-disability utility apps. LazyScroll intentionally does not falsely declare itself as a disability tool."
    ),
    HelpTopic(
        "Battery & manufacturer restrictions (Xiaomi, OnePlus, Samsung, Oppo, Vivo)",
        "Some OEM skins kill background accessibility services aggressively. Open Settings → Battery optimisation → set LazyScroll to Unrestricted, and lock it in your recent apps if needed."
    ),
    HelpTopic(
        "How to disable LazyScroll or reset defaults",
        "Tap the large power button on Home, toggle the Quick Settings tile, or turn off the service in Android Accessibility Settings. To reset mappings, use 'Reset button mappings to defaults' inside Controls."
    )
)

@Composable
fun HelpScreen(onBack: () -> Unit) {
    val colors = LazyScrollThemeTokens.colors
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ScreenTopBar(
            title = "Help & Troubleshooting",
            subtitle = "Quick fixes for common Android quirks",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            helpTopics.forEach { topic ->
                ExpandableHelpCard(topic)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { AccessibilityHelper.openAccessibilitySettings(context) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Accessibility", color = colors.textPrimary)
                }
                OutlinedButton(
                    onClick = { AccessibilityHelper.openAppDetailsSettings(context) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("App Info", color = colors.textPrimary)
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun ExpandableHelpCard(topic: HelpTopic) {
    val colors = LazyScrollThemeTokens.colors
    var expanded by remember { mutableStateOf(false) }

    SectionCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = topic.question,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = colors.textSecondary
            )
        }
        AnimatedVisibility(visible = expanded) {
            Text(
                text = topic.answer,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    val colors = LazyScrollThemeTokens.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ScreenTopBar(
            title = "Privacy Policy",
            subtitle = "Offline-first · Zero data collection",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PolicySection(
                "1. Offline by design",
                "LazyScroll does not include the INTERNET permission. It has no backend, no analytics SDK, no advertising SDK, and no cloud database."
            )
            PolicySection(
                "2. Accessibility Service usage",
                "LazyScroll uses Android's AccessibilityService solely to detect physical Volume Up/Down presses (and optional user-mapped HID remote keys) and dispatch vertical swipe gestures in user-selected apps. Window content retrieval (canRetrieveWindowContent) is disabled, so LazyScroll cannot read screen text, messages, or passwords."
            )
            PolicySection(
                "3. Local storage",
                "Your preferences and optional per-app rules are stored locally via AndroidX DataStore. If you keep analytics enabled, only aggregated daily swipe counts per app package are stored in a local Room database on your device."
            )
            PolicySection(
                "4. Optional Head Gesture Control",
                "Camera permission is requested only if you explicitly open and start the experimental Head Gesture Control demo. Frames are analysed in memory using on-device ML Kit Face Detection and immediately discarded — never recorded, saved, or uploaded."
            )
            PolicySection(
                "5. Deleting your data",
                "You can clear analytics or reset all local data anytime inside Settings → Privacy → Clear all local data, or simply uninstall LazyScroll."
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun PolicySection(title: String, body: String) {
    val colors = LazyScrollThemeTokens.colors
    SectionCard {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )
    }
}
