package com.shellspace.desktop.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.shellspace.desktop.core.utils.ThemeMode

private val DarkNavyColorScheme = darkColorScheme(
    primary = ShellSpacePrimaryBlue,
    onPrimary = ShellSpaceBgNavy,
    secondary = ShellSpaceAccentCyan,
    onSecondary = ShellSpaceBgNavy,
    tertiary = ShellSpaceAccentViolet,
    background = ShellSpaceBgNavy,
    surface = ShellSpaceSurfaceNavy,
    surfaceVariant = ShellSpaceSurfaceElevated,
    onBackground = TextWhite,
    onSurface = TextWhite,
    onSurfaceVariant = TextGrey,
    outlineVariant = GlassBorder,
    error = ShellSpaceDanger
)

private val AmoledColorScheme = DarkNavyColorScheme.copy(
    background = Color(0xFF000000),
    surface = Color(0xFF0A0F1A),
    surfaceVariant = Color(0xFF111827)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color.White,
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    tertiary = Color(0xFF7C3AED),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    onSurfaceVariant = Color(0xFF475569),
    outlineVariant = Color(0xFFCBD5E1)
)

@Composable
fun ShellSpaceTheme(
    themeMode: ThemeMode = ThemeMode.DARK_NAVY,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT, ThemeMode.SKY_BREEZE, ThemeMode.MINT_FRESH -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        else -> true
    }

    val colorScheme = when {
        themeMode == ThemeMode.AMOLED_BLACK -> AmoledColorScheme
        themeMode == ThemeMode.DARK_NAVY -> DarkNavyColorScheme
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) {
                dynamicDarkColorScheme(context).copy(
                    primary = ShellSpacePrimaryBlue,
                    onPrimary = ShellSpaceBgNavy,
                    secondary = ShellSpaceAccentCyan,
                    onSecondary = ShellSpaceBgNavy,
                    background = ShellSpaceBgNavy,
                    surface = ShellSpaceSurfaceNavy,
                    onBackground = TextWhite,
                    onSurface = TextWhite,
                    onSurfaceVariant = TextGrey
                )
            } else {
                dynamicLightColorScheme(context)
            }
        }
        darkTheme -> DarkNavyColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
