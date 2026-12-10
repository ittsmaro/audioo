package com.github.anrimian.musicplayer.ui.player_screen.nowplaying

import android.graphics.Bitmap
import kotlin.math.max

/**
 * Small, dependency free blur for the artwork backdrop.
 * The source is scaled down first, so the box blur runs on a few hundred pixels.
 */
object ArtworkBlur {

    private const val TARGET_SIZE = 48
    private const val PASSES = 3

    fun blur(source: Bitmap): Bitmap {
        val small = scaleDown(source)
        var current = small
        repeat(PASSES) {
            val next = boxBlur(current)
            if (next !== current) current.recycle()
            current = next
        }
        return current
    }

    private fun scaleDown(source: Bitmap): Bitmap {
        val longest = max(source.width, source.height)
        if (longest <= TARGET_SIZE) {
            return source.copy(Bitmap.Config.ARGB_8888, false)
                ?: source
        }
        val scale = TARGET_SIZE.toFloat() / longest
        val width = max(1, (source.width * scale).toInt())
        val height = max(1, (source.height * scale).toInt())
        return Bitmap.createScaledBitmap(source, width, height, true)
    }

    private fun boxBlur(source: Bitmap): Bitmap {
        val width = source.width
        val height = source.height
        val pixels = IntArray(width * height)
        source.getPixels(pixels, 0, width, 0, 0, width, height)
        val horizontal = IntArray(width * height)
        // horizontal pass
        for (y in 0 until height) {
            val row = y * width
            for (x in 0 until width) {
                var r = 0
                var g = 0
                var b = 0
                var count = 0
                for (dx in -1..1) {
                    val px = x + dx
                    if (px < 0 || px >= width) continue
                    val color = pixels[row + px]
                    r += (color shr 16) and 0xFF
                    g += (color shr 8) and 0xFF
                    b += color and 0xFF
                    count++
                }
                horizontal[row + x] = (0xFF shl 24) or ((r / count) shl 16) or ((g / count) shl 8) or (b / count)
            }
        }
        // vertical pass
        for (x in 0 until width) {
            for (y in 0 until height) {
                var r = 0
                var g = 0
                var b = 0
                var count = 0
                for (dy in -1..1) {
                    val py = y + dy
                    if (py < 0 || py >= height) continue
                    val color = horizontal[py * width + x]
                    r += (color shr 16) and 0xFF
                    g += (color shr 8) and 0xFF
                    b += color and 0xFF
                    count++
                }
                pixels[y * width + x] = (0xFF shl 24) or ((r / count) shl 16) or ((g / count) shl 8) or (b / count)
            }
        }
        return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
    }
}
