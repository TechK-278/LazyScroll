package com.lazyscroll.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import com.lazyscroll.app.core.model.AccentPreset
import com.lazyscroll.app.core.model.ThemeMode
import androidx.compose.foundation.shape.RoundedCornerShape

/**
 * Centralized semantic colour tokens for LazyScroll.
 * Every screen reads from [LazyScrollThemeTokens.colors] or [MaterialTheme.colorScheme] —
 * zero random hardcoded colours inside UI components.
 */
data class LazyScrollColors(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val background: Color,
    val surface: Color,
    val surfaceContainer: Color,
    val surfaceVariant: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val outline: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val disabled: Color,
    val isDark: Boolean,
    val isOled: Boolean
) {
    // Compatibility aliases so existing components migrate smoothly while sharing one semantic source.
    val accent: Color get() = primary
    val secondaryAccent: Color get() = primary
    val surfaceElevated: Color get() = surfaceVariant
    val divider: Color get() = outline
}

object LazyScrollSpacing {
    val ScreenHorizontal = 20.dp
    val SectionGap = 24.dp
    val ItemGap = 12.dp
    val CardPadding = 16.dp
    val RadiusSmall = 12.dp
    val RadiusMedium = 16.dp
    val RadiusLarge = 20.dp
    val MinTouchTarget = 48.dp
}

private val LazyScrollShapes = Shapes(
    small = RoundedCornerShape(LazyScrollSpacing.RadiusSmall),
    medium = RoundedCornerShape(LazyScrollSpacing.RadiusMedium),
    large = RoundedCornerShape(LazyScrollSpacing.RadiusLarge)
)

val LazyScrollTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.25).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    )
)

/**
 * Pure-Kotlin HSL -> Color conversion (no Android framework dependency so theme
 * contrast math is 100% testable in JVM unit tests).
 */
private fun hslToColor(hue: Float, saturation: Float, lightness: Float): Color {
    val h = ((hue % 360f) + 360f) % 360f
    val s = saturation.coerceIn(0f, 1f)
    val l = lightness.coerceIn(0f, 1f)
    val c = (1f - abs(2f * l - 1f)) * s
    val x = c * (1f - abs((h / 60f) % 2f - 1f))
    val m = l - c / 2f
    val (r1, g1, b1) = when {
        h < 60f -> Triple(c, x, 0f)
        h < 120f -> Triple(x, c, 0f)
        h < 180f -> Triple(0f, c, x)
        h < 240f -> Triple(0f, x, c)
        h < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(
        red = (r1 + m).coerceIn(0f, 1f),
        green = (g1 + m).coerceIn(0f, 1f),
        blue = (b1 + m).coerceIn(0f, 1f)
    )
}

private fun colorToHsl(color: Color): FloatArray {
    val r = color.red
    val g = color.green
    val b = color.blue
    val maxC = max(r, max(g, b))
    val minC = min(r, min(g, b))
    val delta = maxC - minC
    val l = (maxC + minC) / 2f
    val s = if (delta == 0f) 0f else delta / (1f - abs(2f * l - 1f))
    val h = when {
        delta == 0f -> 0f
        maxC == r -> 60f * (((g - b) / delta) % 6f)
        maxC == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
    }
    return floatArrayOf((h + 360f) % 360f, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))
}

/**
 * Generates an accessible HSL-based accent pair from a user-selected hue (0f..360f).
 */
fun customAccentColor(hue: Float, isDark: Boolean): Color {
    val saturation = if (isDark) 0.36f else 0.44f
    val lightness = if (isDark) 0.72f else 0.36f
    return hslToColor(hue, saturation, lightness)
}

fun accessibleOnColor(background: Color): Color {
    return if (background.luminance() > 0.42f) Color(0xFF141619) else Color(0xFFFDFDFD)
}

fun tonalContainerColor(accent: Color, isDark: Boolean, isOled: Boolean): Color {
    val hsl = colorToHsl(accent)
    val saturation = (hsl[1] * 0.55f).coerceAtMost(0.38f)
    val lightness = when {
        isOled -> 0.17f
        isDark -> 0.22f
        else -> 0.90f
    }
    return hslToColor(hsl[0], saturation, lightness)
}

val LocalLazyScrollColors = staticCompositionLocalOf {
    buildLazyScrollColors(
        isDark = false,
        isOled = false,
        dynamicScheme = null,
        accentPreset = AccentPreset.SAGE,
        customAccentHue = 145f
    )
}

fun buildLazyScrollColors(
    isDark: Boolean,
    isOled: Boolean,
    dynamicScheme: ColorScheme?,
    accentPreset: AccentPreset,
    customAccentHue: Float
): LazyScrollColors {
    val background: Color
    val surface: Color
    val surfaceContainer: Color
    val surfaceVariant: Color
    val textPrimary: Color
    val textSecondary: Color
    val outline: Color
    val disabled: Color

    if (dynamicScheme != null && !isOled) {
        background = dynamicScheme.background
        surface = dynamicScheme.surface
        surfaceContainer = dynamicScheme.surfaceContainer
        surfaceVariant = dynamicScheme.surfaceContainerHigh
        textPrimary = dynamicScheme.onBackground
        textSecondary = dynamicScheme.onSurfaceVariant
        outline = dynamicScheme.outlineVariant
        disabled = dynamicScheme.onSurface.copy(alpha = 0.38f)
    } else if (isDark && isOled) {
        background = Color(0xFF000000)
        surface = Color(0xFF0D0D0F)
        surfaceContainer = Color(0xFF131316)
        surfaceVariant = Color(0xFF1B1B1F)
        textPrimary = Color(0xFFF2F2F3)
        textSecondary = Color(0xFF9EA0A6)
        outline = Color(0xFF26262B)
        disabled = Color(0xFF606269)
    } else if (isDark) {
        background = Color(0xFF111315)
        surface = Color(0xFF181A1E)
        surfaceContainer = Color(0xFF1E2126)
        surfaceVariant = Color(0xFF25292F)
        textPrimary = Color(0xFFEDEEF0)
        textSecondary = Color(0xFFA0A5AE)
        outline = Color(0xFF2F333A)
        disabled = Color(0xFF696E77)
    } else {
        background = Color(0xFFF6F7F5)
        surface = Color(0xFFFFFFFF)
        surfaceContainer = Color(0xFFEEF0EC)
        surfaceVariant = Color(0xFFE5E7E3)
        textPrimary = Color(0xFF191C1B)
        textSecondary = Color(0xFF5D6360)
        outline = Color(0xFFDADDD8)
        disabled = Color(0xFF949996)
    }

    val primary: Color
    val onPrimary: Color
    val primaryContainer: Color
    val onPrimaryContainer: Color

    if (dynamicScheme != null) {
        primary = dynamicScheme.primary
        onPrimary = dynamicScheme.onPrimary
        primaryContainer = dynamicScheme.primaryContainer
        onPrimaryContainer = dynamicScheme.onPrimaryContainer
    } else {
        primary = when (accentPreset) {
            AccentPreset.CUSTOM -> customAccentColor(customAccentHue, isDark)
            else -> Color(if (isDark) accentPreset.darkHex else accentPreset.lightHex)
        }
        onPrimary = accessibleOnColor(primary)
        primaryContainer = tonalContainerColor(primary, isDark, isOled)
        onPrimaryContainer = accessibleOnColor(primaryContainer)
    }

    return LazyScrollColors(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        background = background,
        surface = surface,
        surfaceContainer = surfaceContainer,
        surfaceVariant = surfaceVariant,
        textPrimary = textPrimary,
        textSecondary = textSecondary,
        outline = outline,
        success = if (isDark) Color(0xFF7BC492) else Color(0xFF2E6F45),
        warning = if (isDark) Color(0xFFDDB76D) else Color(0xFF8C6214),
        error = if (isDark) Color(0xFFE28C8C) else Color(0xFFB33A3A),
        disabled = disabled,
        isDark = isDark,
        isOled = isOled
    )
}

@Composable
fun LazyScrollTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColorEnabled: Boolean = true,
    oledBlackEnabled: Boolean = false,
    accentPreset: AccentPreset = AccentPreset.SAGE,
    customAccentHue: Float = 145f,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemDark
    }
    val isOled = isDark && oledBlackEnabled

    val context = LocalContext.current
    val useDynamic = dynamicColorEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val dynamicScheme = if (useDynamic) {
        if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        null
    }

    val extended = buildLazyScrollColors(
        isDark = isDark,
        isOled = isOled,
        dynamicScheme = dynamicScheme,
        accentPreset = accentPreset,
        customAccentHue = customAccentHue
    )

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = extended.primary,
            onPrimary = extended.onPrimary,
            primaryContainer = extended.primaryContainer,
            onPrimaryContainer = extended.onPrimaryContainer,
            secondary = extended.primary,
            onSecondary = extended.onPrimary,
            secondaryContainer = extended.surfaceVariant,
            onSecondaryContainer = extended.textPrimary,
            background = extended.background,
            onBackground = extended.textPrimary,
            surface = extended.surface,
            onSurface = extended.textPrimary,
            surfaceContainer = extended.surfaceContainer,
            surfaceContainerLow = extended.surface,
            surfaceContainerHigh = extended.surfaceVariant,
            surfaceVariant = extended.surfaceVariant,
            onSurfaceVariant = extended.textSecondary,
            outline = extended.outline,
            outlineVariant = extended.outline.copy(alpha = 0.7f),
            error = extended.error,
            onError = accessibleOnColor(extended.error)
        )
    } else {
        lightColorScheme(
            primary = extended.primary,
            onPrimary = extended.onPrimary,
            primaryContainer = extended.primaryContainer,
            onPrimaryContainer = extended.onPrimaryContainer,
            secondary = extended.primary,
            onSecondary = extended.onPrimary,
            secondaryContainer = extended.surfaceVariant,
            onSecondaryContainer = extended.textPrimary,
            background = extended.background,
            onBackground = extended.textPrimary,
            surface = extended.surface,
            onSurface = extended.textPrimary,
            surfaceContainer = extended.surfaceContainer,
            surfaceContainerLow = extended.surface,
            surfaceContainerHigh = extended.surfaceVariant,
            surfaceVariant = extended.surfaceVariant,
            onSurfaceVariant = extended.textSecondary,
            outline = extended.outline,
            outlineVariant = extended.outline.copy(alpha = 0.7f),
            error = extended.error,
            onError = accessibleOnColor(extended.error)
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalLazyScrollColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LazyScrollTypography,
            shapes = LazyScrollShapes,
            content = content
        )
    }
}

object LazyScrollThemeTokens {
    val colors: LazyScrollColors
        @Composable
        get() = LocalLazyScrollColors.current
}
