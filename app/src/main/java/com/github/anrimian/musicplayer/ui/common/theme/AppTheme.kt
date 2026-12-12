package com.github.anrimian.musicplayer.ui.common.theme

import androidx.annotation.StyleRes
import com.github.anrimian.musicplayer.R

enum class ThemeMode {
    LIGHT,
    DARK,
    SYSTEM
}

/**
 * The resolved theme: a surface style plus whether it is dark. The eighteen hand-written themes
 * that used to live here were only ever colour sets, so what is left is the mode; the accent colour
 * is applied on top at runtime.
 */
class AppTheme(
    @StyleRes val themeResId: Int,
    val isDark: Boolean
) {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AppTheme) return false
        return themeResId == other.themeResId
    }

    override fun hashCode(): Int = themeResId

    companion object {
        val LIGHT = AppTheme(R.style.AudiooLight, false)
        val DARK = AppTheme(R.style.AudiooDark, true)

        fun resolve(mode: ThemeMode, systemNightMode: Boolean): AppTheme = when (mode) {
            ThemeMode.LIGHT -> LIGHT
            ThemeMode.DARK -> DARK
            ThemeMode.SYSTEM -> if (systemNightMode) DARK else LIGHT
        }
    }
}
