package com.github.anrimian.musicplayer.ui.player_screen.nowplaying

import android.graphics.Bitmap
import android.graphics.Color
import androidx.palette.graphics.Palette
import kotlin.math.max
import kotlin.math.min

/**
 * Two colours taken from the artwork: a brighter one for the top of the gradient
 * and a deeper one for the bottom, the way the now playing screen is lit.
 */
object ArtworkColors {

    private const val SAMPLE_SIZE = 96

    fun of(bitmap: Bitmap?): IntArray {
        if (bitmap == null || bitmap.isRecycled) return intArrayOf(DEFAULT_TOP, DEFAULT_BOTTOM)
        val sample = scale(bitmap)
        val palette = try {
            Palette.from(sample).maximumColorCount(12).generate()
        } catch (ignored: Throwable) {
            null
        }
        if (sample !== bitmap) sample.recycle()
        if (palette == null) return intArrayOf(DEFAULT_TOP, DEFAULT_BOTTOM)

        val vibrant = palette.getVibrantColor(0)
        val dark = palette.getDarkVibrantColor(0)
        val muted = palette.getMutedColor(0)
        val darkMuted = palette.getDarkMutedColor(0)

        val top = firstColor(vibrant, muted, DEFAULT_TOP)
        val bottom = firstColor(dark, darkMuted, darken(top))
        return intArrayOf(top, bottom)
    }

    private fun firstColor(first: Int, second: Int, fallback: Int): Int {
        if (first != 0) return first
        if (second != 0) return second
        return fallback
    }

    private fun darken(color: Int): Int {
        val factor = 0.55f
        return Color.rgb(
            (Color.red(color) * factor).toInt(),
            (Color.green(color) * factor).toInt(),
            (Color.blue(color) * factor).toInt()
        )
    }

    private fun scale(source: Bitmap): Bitmap {
        val longest = max(source.width, source.height)
        if (longest <= SAMPLE_SIZE) return source
        val factor = SAMPLE_SIZE.toFloat() / longest
        val width = min(source.width, max(1, (source.width * factor).toInt()))
        val height = min(source.height, max(1, (source.height * factor).toInt()))
        return Bitmap.createScaledBitmap(source, width, height, true)
    }

    private val DEFAULT_TOP = 0xFF1C1C1E.toInt()
    private val DEFAULT_BOTTOM = 0xFF000000.toInt()
}
