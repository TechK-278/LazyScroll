package com.lazyscroll.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.lazyscroll.app.core.model.AccentPreset
import com.lazyscroll.app.core.model.ThemeMode

/**
 * Extended design tokens tailored to LazyScroll's calm, night-friendly visual system.
 */
data class LazyScrollColors(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val accent: Color,
    val secondaryAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val divider: Color,
    val isDark: Boolean
)

val LocalLazyScrollColors = staticCompositionLocalOf {
    LazyScrollColors(
        background = Color(0xFF0B0D12),
        surface = Color(0xFF141820),
        surfaceElevated = Color(0xFF1B202B),
        accent = Color(0xFFA78BFA),
        secondaryAccent = Color(0xFF67E8F9),
        textPrimary = Color(0xFFF5F7FA),
        textSecondary = Color(0xFFA1A8B5),
        success = Color(0xFF4ADE80),
        warning = Color(0xFFFBBF24),
        error = Color(0xFFF87171),
        divider = Color(0xFF282E39),
        isDark = true
    )
}

private val LazyScrollTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.25).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun LazyScrollTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentPreset: AccentPreset = AccentPreset.VIOLET,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val accent = Color(if (isDark) accentPreset.darkHex else accentPreset.lightHex)

    val extendedColors = if (isDark) {
        LazyScrollColors(
            background = Color(0xFF0B0D12),
            surface = Color(0xFF141820),
            surfaceElevated = Color(0xFF1B202B),
            accent = accent,
            secondaryAccent = Color(0xFF67E8F9),
            textPrimary = Color(0xFFF5F7FA),
            textSecondary = Color(0xFFA1A8B5),
            success = Color(0xFF4ADE80),
            warning = Color(0xFFFBBF24),
            error = Color(0xFFF87171),
            divider = Color(0xFF282E39),
            isDark = true
        )
    } else {
        LazyScrollColors(
            background = Color(0xFFF7F8FC),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFEEF0F6),
            accent = accent,
            secondaryAccent = Color(0xFF0891B2),
            textPrimary = Color(0xFF171923),
            textSecondary = Color(0xFF626B79),
            success = Color(0xFF16A34A),
            warning = Color(0xFFD97706),
            error = Color(0xFFDC2626),
            divider = Color(0xFFE5E7EB),
            isDark = false
        )
    }

    val materialScheme = if (isDark) {
        darkColorScheme(
            primary = extendedColors.accent,
            onPrimary = Color(0xFF0B0D12),
            secondary = extendedColors.secondaryAccent,
            onSecondary = Color(0xFF0B0D12),
            background = extendedColors.background,
            onBackground = extendedColors.textPrimary,
            surface = extendedColors.surface,
            onSurface = extendedColors.textPrimary,
            surfaceVariant = extendedColors.surfaceElevated,
            onSurfaceVariant = extendedColors.textSecondary,
            outline = extendedColors.divider,
            error = extendedColors.error
        )
    } else {
        lightColorScheme(
            primary = extendedColors.accent,
            onPrimary = Color.White,
            secondary = extendedColors.secondaryAccent,
            onSecondary = Color.White,
            background = extendedColors.background,
            onBackground = extendedColors.textPrimary,
            surface = extendedColors.surface,
            onSurface = extendedColors.textPrimary,
            surfaceVariant = extendedColors.surfaceElevated,
            onSurfaceVariant = extendedColors.textSecondary,
            outline = extendedColors.divider,
            error = extendedColors.error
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

    CompositionLocalProvider(LocalLazyScrollColors provides extendedColors) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = LazyScrollTypography,
            content = content
        )
    }
}

object LazyScrollThemeTokens {
    val colors: LazyScrollColors
        @Composable
        get() = LocalLazyScrollColors.current
}
