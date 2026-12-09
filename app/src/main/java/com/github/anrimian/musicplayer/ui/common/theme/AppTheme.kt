package com.github.anrimian.musicplayer.ui.common.theme

import com.github.anrimian.musicplayer.R

class AppTheme(
    val id: Int,
    val themeResId: Int,
    val primaryColorId: Int,
    val backgroundColorId: Int,
    val accentColorId: Int,
    val rippleColorId: Int,
    val isDark: Boolean
) {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as AppTheme

        return id == other.id
    }

    override fun hashCode(): Int {
        return id
    }

    companion object {
        val LIGHT = AppTheme(
            0,
            R.style.PrimaryLightTheme,
            R.color.apple_light_text,
            R.color.apple_light_bg,
            R.color.apple_light_text,
            R.color.apple_light_ripple,
            false
        )
        val DARK = AppTheme(
            1,
            R.style.PrimaryDarkTheme,
            R.color.apple_dark_text,
            R.color.apple_dark_bg,
            R.color.apple_dark_text,
            R.color.apple_dark_ripple,
            true
        )

        fun getTheme(id: Int): AppTheme = if (id == DARK.id) DARK else LIGHT

        fun appThemes() = arrayOf(LIGHT, DARK)
    }
}
