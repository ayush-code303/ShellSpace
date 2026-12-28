package com.shellspace.desktop.core.utils

import android.content.Context
import android.content.SharedPreferences

enum class ThemeMode {
    DARK_NAVY,
    LIGHT,
    DARK,
    GRUVBOX,
    NORD,
    DRACULA,
    SOLARIZED,
    MONOKAI,
    SKY_BREEZE,
    LAVENDER_DREAM,
    MINT_FRESH,
    AMOLED_BLACK,
    SYSTEM
}

class ThemePreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)

    fun getThemeMode(): ThemeMode {
        val modeName = prefs.getString("theme_mode", ThemeMode.DARK_NAVY.name)
        return try {
            ThemeMode.valueOf(modeName ?: ThemeMode.DARK_NAVY.name)
        } catch (_: IllegalArgumentException) {
            ThemeMode.DARK_NAVY
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString("theme_mode", mode.name).apply()
    }
}
