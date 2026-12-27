package com.lazyscroll.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.lazyscroll.app.core.model.AccentPreset
import com.lazyscroll.app.core.model.LazyScrollSettings
import com.lazyscroll.app.core.model.ThemeMode
import com.lazyscroll.app.ui.theme.buildLazyScrollColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

/**
 * Verifies theme defaults, legacy accent migration, OLED Black surfaces,
 * and WCAG AA text contrast across all curated palettes.
 */
class ThemePreferencesTest {

    private fun contrastRatio(fg: Color, bg: Color): Double {
        val l1 = max(fg.luminance(), bg.luminance()).toDouble()
        val l2 = min(fg.luminance(), bg.luminance()).toDouble()
        return (l1 + 0.05) / (l2 + 0.05)
    }

    @Test
    fun defaults_useSystemThemeAndDynamicColorsWithoutOled() {
        val defaults = LazyScrollSettings()
        assertEquals(ThemeMode.SYSTEM, defaults.themeMode)
        assertTrue(defaults.dynamicColorEnabled)
        assertFalse(defaults.oledBlackEnabled)
        assertEquals(AccentPreset.SAGE, defaults.accentPreset)
    }

    @Test
    fun legacyAccentNames_mapSafelyToRedesignedPresets() {
        assertEquals(AccentPreset.GRAPHITE, AccentPreset.fromStoredName("VIOLET"))
        assertEquals(AccentPreset.OCEAN, AccentPreset.fromStoredName("CYAN"))
        assertEquals(AccentPreset.SAGE, AccentPreset.fromStoredName("MINT"))
        assertEquals(AccentPreset.TERRACOTTA, AccentPreset.fromStoredName("AMBER"))
        assertEquals(AccentPreset.MONOCHROME, AccentPreset.fromStoredName("MONOCHROME"))
        assertEquals(AccentPreset.CUSTOM, AccentPreset.fromStoredName("CUSTOM"))
        assertEquals(AccentPreset.SAGE, AccentPreset.fromStoredName("UNKNOWN"))
    }

    @Test
    fun oledBlackMode_usesPureBlackBackground() {
        val oled = buildLazyScrollColors(
            isDark = true,
            isOled = true,
            dynamicScheme = null,
            accentPreset = AccentPreset.MONOCHROME,
            customAccentHue = 145f
        )
        assertEquals(Color(0xFF000000), oled.background)
        assertTrue(oled.isOled)
        assertTrue(oled.isDark)
    }

    @Test
    fun primaryAndSecondaryText_meetWcagAaContrastInAllModes() {
        val modes = listOf(
            false to false, // Light
            true to false,  // Dark
            true to true    // OLED Black
        )
        for ((isDark, isOled) in modes) {
            for (preset in AccentPreset.entries) {
                val c = buildLazyScrollColors(
                    isDark = isDark,
                    isOled = isOled,
                    dynamicScheme = null,
                    accentPreset = preset,
                    customAccentHue = 210f
                )
                assertTrue(
                    "Primary text contrast failed for $preset dark=$isDark oled=$isOled",
                    contrastRatio(c.textPrimary, c.background) >= 7.0
                )
                assertTrue(
                    "Secondary text contrast failed for $preset dark=$isDark oled=$isOled",
                    contrastRatio(c.textSecondary, c.background) >= 4.5
                )
                assertTrue(
                    "onPrimary contrast failed for $preset dark=$isDark oled=$isOled",
                    contrastRatio(c.onPrimary, c.primary) >= 4.5
                )
            }
        }
    }
}
