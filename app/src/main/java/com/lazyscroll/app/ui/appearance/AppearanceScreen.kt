package com.lazyscroll.app.ui.appearance

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lazyscroll.app.core.model.AccentPreset
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.core.model.ThemeMode
import com.lazyscroll.app.ui.components.ScreenTopBar
import com.lazyscroll.app.ui.components.SecondaryButton
import com.lazyscroll.app.ui.components.SectionCard
import com.lazyscroll.app.ui.components.SectionHeader
import com.lazyscroll.app.ui.components.SettingsToggleRow
import com.lazyscroll.app.ui.theme.LazyScrollSpacing
import com.lazyscroll.app.ui.theme.LazyScrollThemeTokens
import com.lazyscroll.app.ui.theme.customAccentColor
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceScreen(
    settings: LazyScrollSettings,
    onThemeMode: (ThemeMode) -> Unit,
    onDynamicColor: (Boolean) -> Unit,
    onOledBlack: (Boolean) -> Unit,
    onAccentPreset: (AccentPreset) -> Unit,
    onCustomHue: (Float) -> Unit,
    onReducedAnimations: (Boolean) -> Unit,
    onHapticFeedback: (Boolean) -> Unit,
    onResetAppearance: () -> Unit,
    onBack: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    val supportsDynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ScreenTopBar(
            title = "Appearance",
            subtitle = "Theme, colours & motion",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = LazyScrollSpacing.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SectionHeader("Theme")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ThemePreviewCard(
                    label = "Light",
                    mode = ThemeMode.LIGHT,
                    selected = settings.themeMode == ThemeMode.LIGHT,
                    accentColor = colors.primary,
                    modifier = Modifier.weight(1f),
                    onClick = { onThemeMode(ThemeMode.LIGHT) }
                )
                ThemePreviewCard(
                    label = "Dark",
                    mode = ThemeMode.DARK,
                    selected = settings.themeMode == ThemeMode.DARK,
                    accentColor = colors.primary,
                    modifier = Modifier.weight(1f),
                    onClick = { onThemeMode(ThemeMode.DARK) }
                )
                ThemePreviewCard(
                    label = "System",
                    mode = ThemeMode.SYSTEM,
                    selected = settings.themeMode == ThemeMode.SYSTEM,
                    accentColor = colors.primary,
                    modifier = Modifier.weight(1f),
                    onClick = { onThemeMode(ThemeMode.SYSTEM) }
                )
            }

            SectionHeader("Colours")
            SectionCard {
                SettingsToggleRow(
                    title = "Dynamic colours",
                    subtitle = if (supportsDynamic) {
                        "Adapt LazyScroll to your wallpaper (Material You)"
                    } else {
                        "Requires Android 12 or newer; uses selected accent below"
                    },
                    checked = settings.dynamicColorEnabled && supportsDynamic,
                    enabled = supportsDynamic,
                    onCheckedChange = onDynamicColor,
                    icon = Icons.Rounded.AutoAwesome
                )

                HorizontalDivider(color = colors.outline.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 8.dp))

                Text(
                    text = "Accent palette",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (settings.dynamicColorEnabled && supportsDynamic) colors.textSecondary else colors.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (settings.dynamicColorEnabled && supportsDynamic) {
                        "Turn off Dynamic colours to pick a custom preset."
                    } else {
                        "Used across buttons, active switches, and highlights."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AccentPreset.entries.forEach { preset ->
                        val swatch = if (preset == AccentPreset.CUSTOM) {
                            customAccentColor(settings.customAccentHue, colors.isDark)
                        } else {
                            Color(if (colors.isDark) preset.darkHex else preset.lightHex)
                        }
                        val active = !settings.dynamicColorEnabled || !supportsDynamic
                        val selected = active && settings.accentPreset == preset

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) swatch.copy(alpha = 0.16f) else colors.surfaceContainer,
                            border = if (selected) BorderStroke(1.5.dp, swatch) else null,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(role = Role.RadioButton) {
                                    onDynamicColor(false)
                                    onAccentPreset(preset)
                                }
                                .semantics { contentDescription = preset.label }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(swatch),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = if (colors.isDark) Color(0xFF141619) else Color.White,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                }

                if ((!settings.dynamicColorEnabled || !supportsDynamic) && settings.accentPreset == AccentPreset.CUSTOM) {
                    Spacer(modifier = Modifier.height(14.dp))
                    val previewColor = customAccentColor(settings.customAccentHue, colors.isDark)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Custom hue",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "${settings.customAccentHue.roundToInt()}°",
                            style = MaterialTheme.typography.labelLarge,
                            color = previewColor
                        )
                    }
                    Slider(
                        value = settings.customAccentHue,
                        onValueChange = onCustomHue,
                        valueRange = 0f..360f,
                        colors = SliderDefaults.colors(
                            thumbColor = previewColor,
                            activeTrackColor = previewColor
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                // Subtle live preview strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(LazyScrollSpacing.RadiusSmall),
                    color = colors.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Live accent preview",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onPrimaryContainer
                        )
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(colors.primary)
                        )
                    }
                }
            }

            SectionHeader("Display & feedback")
            SectionCard {
                SettingsToggleRow(
                    title = "OLED black mode",
                    subtitle = "Use pure black backgrounds in dark mode",
                    checked = settings.oledBlackEnabled,
                    onCheckedChange = onOledBlack,
                    icon = Icons.Rounded.Contrast
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 4.dp))
                SettingsToggleRow(
                    title = "Reduced animations",
                    subtitle = "Keep transitions minimal and calm",
                    checked = settings.reducedAnimations,
                    onCheckedChange = onReducedAnimations,
                    icon = Icons.Rounded.Animation
                )
                HorizontalDivider(color = colors.outline.copy(alpha = 0.6f), modifier = Modifier.padding(vertical = 4.dp))
                SettingsToggleRow(
                    title = "Haptic feedback",
                    subtitle = "Gentle tap feel when scrolling or toggling",
                    checked = settings.hapticFeedbackEnabled,
                    onCheckedChange = onHapticFeedback,
                    icon = Icons.Rounded.Vibration
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            SecondaryButton(
                text = "Reset appearance preferences",
                onClick = onResetAppearance
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ThemePreviewCard(
    label: String,
    mode: ThemeMode,
    selected: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    val lightBg = Color(0xFFF6F7F5)
    val lightCard = Color(0xFFFFFFFF)
    val darkBg = Color(0xFF111315)
    val darkCard = Color(0xFF1E2126)

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(LazyScrollSpacing.RadiusMedium))
            .clickable(role = Role.RadioButton, onClick = onClick),
        shape = RoundedCornerShape(LazyScrollSpacing.RadiusMedium),
        color = colors.surface,
        border = if (selected) BorderStroke(2.dp, colors.primary) else BorderStroke(1.dp, colors.outline.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Realistic miniature phone preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                when (mode) {
                    ThemeMode.LIGHT -> MiniScreenPreview(lightBg, lightCard, accentColor, Modifier.fillMaxSize())
                    ThemeMode.DARK -> MiniScreenPreview(darkBg, darkCard, accentColor, Modifier.fillMaxSize())
                    ThemeMode.SYSTEM -> {
                        Row(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .background(lightBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(accentColor)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .background(darkBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 18.dp, height = 8.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(darkCard)
                                )
                            }
                        }
                    }
                }
                if (selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(colors.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = colors.onPrimary,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) colors.primary else colors.textPrimary
            )
        }
    }
}

@Composable
private fun MiniScreenPreview(
    bg: Color,
    surface: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(bg)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(surface)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(surface)
        )
    }
}
