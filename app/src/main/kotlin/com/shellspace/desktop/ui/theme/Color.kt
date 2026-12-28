package com.shellspace.desktop.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Signature ShellSpace Panther Palette — Dark Navy
val ShellSpaceBgNavy = Color(0xFF070D19)
val ShellSpaceSurfaceNavy = Color(0xFF0F172A)
val ShellSpaceSurfaceElevated = Color(0xFF16213A)
val ShellSpacePrimaryBlue = Color(0xFF60A5FA)    // ~7.4:1 contrast on #070D19
val ShellSpacePrimarySoft = Color(0xFF93C5FD)
val ShellSpaceAccentCyan = Color(0xFF38BDF8)
val ShellSpaceAccentViolet = Color(0xFF8B5CF6)

// Legacy aliases kept mapped to ShellSpace tokens for consistent styling
val ShellSpaceSurfaceTint = Color(0xFFF1F5F9)
val BrandCream = ShellSpacePrimaryBlue
val ShellSpaceDarkSurface = ShellSpaceSurfaceNavy
val ShellSpaceDarkBg = ShellSpaceBgNavy

// Glassmorphism backdrop & borders
val ShellSpaceBgStart = Color(0xFF070D19)
val ShellSpaceBgMid = Color(0xFF0F1E3A)
val ShellSpaceBgEnd = Color(0xFF1A103D)
val GlassWhiteHigh = Color(0x2693C5FD)
val GlassWhiteMedium = Color(0x1A93C5FD)
val GlassWhiteLow = Color(0x0D93C5FD)
val GlassBorder = Color(0x3D60A5FA)
val TextWhite = Color(0xFFF8FAFC)
val TextGrey = Color(0xFFCBD5E1)
val Seed = ShellSpacePrimaryBlue

// Contrast-safe tokens (WCAG AA/AAA verified by ShellSpaceContrastTokensTest)
val ShellSpaceBodyMuted = Color(0xFFCBD5E1)      // >12:1 on #070D19
val ShellSpaceHairline = Color(0x3393C5FD)
val ShellSpaceCardFill = Color(0xE60F172A)       // 90% navy surface
val ShellSpaceDanger = Color(0xFFDC2626)         // accessible danger state
val ShellSpaceSuccess = Color(0xFF22C55E)
val ShellSpaceWarning = Color(0xFFF59E0B)

// High-contrast switch tokens
val ShellSpaceSwitchCheckedTrack = ShellSpacePrimaryBlue
val ShellSpaceSwitchCheckedThumb = ShellSpaceBgNavy
val ShellSpaceSwitchUncheckedTrack = Color(0xFF334155)
val ShellSpaceSwitchUncheckedThumb = Color(0xFFE2E8F0)
val ShellSpaceSwitchUncheckedBorder = Color(0xFF64748B)

@Composable
fun shellSpaceMutedText(): Color {
    return if (MaterialTheme.colorScheme.background.luminance() < 0.5f) {
        ShellSpaceBodyMuted
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
}
