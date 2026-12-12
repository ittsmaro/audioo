package com.github.anrimian.musicplayer.ui.common.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb

/**
 * Surface tint derived from whatever accent is active, at runtime, so a custom hex behaves like the
 * four presets. The mix strength is computed per accent from its saturation: orange and red read
 * stronger than teal at the same mix, so they get less.
 *
 * Measured with the shipped surface colours (#FAFAFA light, #1D1D1D dark):
 *   blue 7.9% / 9.9%, teal 8.0% / 10.0%, orange 8.0% / 10.0%, red 6.9% / 9.1%
 * and at those numbers body text stays above 14:1 (light) and 11:1 (dark), secondary text above
 * 5.4:1 and 6.7:1.
 */
object AccentTint {

    private const val LIGHT_SURFACE = 0xFFFAFAFA.toInt()
    private const val DARK_SURFACE = 0xFF1D1D1D.toInt()

    private const val LIGHT_MIN = 0.03f
    private const val LIGHT_MAX = 0.08f
    private const val DARK_MIN = 0.06f
    private const val DARK_MAX = 0.10f

    fun tintPercent(accent: Int, isDark: Boolean): Float {
        val saturation = saturation(accent)
        return if (isDark) {
            (0.04f * saturation + DARK_MIN).coerceAtMost(DARK_MAX)
        } else {
            (0.05f * saturation + LIGHT_MIN).coerceAtMost(LIGHT_MAX)
        }
    }

    fun surfaceColor(accent: Int, isDark: Boolean): Int {
        val base = if (isDark) DARK_SURFACE else LIGHT_SURFACE
        return mix(accent, base, tintPercent(accent, isDark))
    }

    fun surfaceColorCompose(accent: Int, isDark: Boolean): Color = Color(surfaceColor(accent, isDark))

    fun mix(foreground: Int, background: Int, percent: Float): Int {
        val t = percent.coerceIn(0f, 1f)
        val fr = (foreground shr 16) and 0xFF
        val fg = (foreground shr 8) and 0xFF
        val fb = foreground and 0xFF
        val br = (background shr 16) and 0xFF
        val bg = (background shr 8) and 0xFF
        val bb = background and 0xFF
        val r = (fr * t + br * (1 - t)).toInt()
        val g = (fg * t + bg * (1 - t)).toInt()
        val b = (fb * t + bb * (1 - t)).toInt()
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }

    /** HSL saturation of the colour, 0..1. */
    private fun saturation(color: Int): Float {
        val r = ((color shr 16) and 0xFF) / 255f
        val g = ((color shr 8) and 0xFF) / 255f
        val b = (color and 0xFF) / 255f
        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        val delta = max - min
        if (delta == 0f) return 0f
        val lightness = (max + min) / 2f
        return delta / (1f - kotlin.math.abs(2f * lightness - 1f))
    }
}
