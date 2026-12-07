package com.kaktus.nothingbook.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.kaktus.nothingbook.data.AppTheme

@Immutable
data class NothingThemeColors(
    val isDark: Boolean,
    val background: Color,
    val dotGrid: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val classicSheet: Color,
    val classicRule: Color,
    val border: Color,
    val borderStrong: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val red: Color,
    val redPressed: Color,
    val redBright: Color,
    val redSoft: Color
)

private val DarkNothingColors = NothingThemeColors(
    isDark = true,
    background = NothingPalette.DarkBackground,
    dotGrid = NothingPalette.DarkDotGrid,
    surface = NothingPalette.DarkSurface,
    surfaceElevated = NothingPalette.DarkSurfaceElevated,
    classicSheet = NothingPalette.DarkClassicSheet,
    classicRule = NothingPalette.DarkClassicRule,
    border = NothingPalette.DarkBorder,
    borderStrong = NothingPalette.DarkBorderStrong,
    textPrimary = NothingPalette.DarkTextPrimary,
    textSecondary = NothingPalette.DarkTextSecondary,
    textTertiary = NothingPalette.DarkTextTertiary,
    red = NothingPalette.Red,
    redPressed = NothingPalette.RedPressed,
    redBright = NothingPalette.RedBright,
    redSoft = NothingPalette.RedSoftDark
)

private val LightNothingColors = NothingThemeColors(
    isDark = false,
    background = NothingPalette.LightBackground,
    dotGrid = NothingPalette.LightDotGrid,
    surface = NothingPalette.LightSurface,
    surfaceElevated = NothingPalette.LightSurfaceElevated,
    classicSheet = NothingPalette.LightClassicSheet,
    classicRule = NothingPalette.LightClassicRule,
    border = NothingPalette.LightBorder,
    borderStrong = NothingPalette.LightBorderStrong,
    textPrimary = NothingPalette.LightTextPrimary,
    textSecondary = NothingPalette.LightTextSecondary,
    textTertiary = NothingPalette.LightTextTertiary,
    red = NothingPalette.Red,
    redPressed = NothingPalette.RedPressed,
    redBright = NothingPalette.RedBright,
    redSoft = NothingPalette.RedSoftLight
)

val LocalNothingColors = staticCompositionLocalOf { DarkNothingColors }

@Composable
fun NothingBookTheme(
    appTheme: AppTheme,
    content: @Composable () -> Unit
) {
    val isDark = when (appTheme) {
        AppTheme.DARK -> true
        AppTheme.LIGHT -> false
        AppTheme.SYSTEM -> isSystemInDarkTheme()
    }
    val colors = if (isDark) DarkNothingColors else LightNothingColors

    val materialScheme = if (isDark) {
        darkColorScheme(
            primary = colors.red,
            onPrimary = Color.White,
            background = colors.background,
            onBackground = colors.textPrimary,
            surface = colors.surface,
            onSurface = colors.textPrimary,
            surfaceVariant = colors.surfaceElevated,
            onSurfaceVariant = colors.textSecondary,
            outline = colors.border
        )
    } else {
        lightColorScheme(
            primary = colors.red,
            onPrimary = Color.White,
            background = colors.background,
            onBackground = colors.textPrimary,
            surface = colors.surface,
            onSurface = colors.textPrimary,
            surfaceVariant = colors.surfaceElevated,
            onSurfaceVariant = colors.textSecondary,
            outline = colors.border
        )
    }

    CompositionLocalProvider(LocalNothingColors provides colors) {
        MaterialTheme(
            colorScheme = materialScheme,
            content = content
        )
    }
}
