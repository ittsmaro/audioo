package com.github.anrimian.musicplayer.ui.common.theme

import androidx.annotation.StringRes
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
/**
 * How deep dark mode goes. Every step shifts every dark surface by the same amount, so the four
 * steps stay one family: darkest, darker, dark (the original), soft dark.
 */
enum class DarkShade(@StyleRes val themeResId: Int, @StringRes val titleRes: Int) {
    DARKEST(R.style.AudiooDarkDarkest, R.string.dark_shade_darkest),
    DARKER(R.style.AudiooDarkDarker, R.string.dark_shade_darker),
    DARK(R.style.AudiooDarkDark, R.string.dark_shade_dark),
    SOFT(R.style.AudiooDarkSoft, R.string.dark_shade_soft);

    companion object {
        fun fromName(name: String?): DarkShade = entries.firstOrNull { it.name == name } ?: DARK
    }
}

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

        fun resolve(mode: ThemeMode, systemNightMode: Boolean, shade: DarkShade): AppTheme = when (mode) {
            ThemeMode.LIGHT -> LIGHT
            ThemeMode.DARK -> dark(shade)
            ThemeMode.SYSTEM -> if (systemNightMode) dark(shade) else LIGHT
        }

        private fun dark(shade: DarkShade) = AppTheme(shade.themeResId, true)
    }
}
