package com.github.anrimian.musicplayer.ui.player_screen.nowplaying

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import kotlin.math.max

/**
 * Full bleed artwork backdrop: the cover blurred and stretched behind the screen,
 * under a vertical gradient built from the artwork colours.
 */
class ArtworkBackdropView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {

    private val bitmapPaint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
    private val scrimPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val dstRect = RectF()

    private var backdrop: Bitmap? = null
    private var topColor: Int = Color.BLACK
    private var bottomColor: Int = Color.BLACK

    fun setArtwork(artwork: Bitmap?, topColor: Int, bottomColor: Int) {
        this.topColor = topColor
        this.bottomColor = bottomColor
        if (artwork == null) {
            backdrop?.recycle()
            backdrop = null
        } else {
            backdrop?.recycle()
            backdrop = ArtworkBlur.blur(artwork)
        }
        updateShader()
        invalidate()
    }

    fun setColors(topColor: Int, bottomColor: Int) {
        this.topColor = topColor
        this.bottomColor = bottomColor
        updateShader()
        invalidate()
    }

    private fun updateShader() {
        if (width == 0 || height == 0) return
        val top = Color.argb(150, Color.red(topColor), Color.green(topColor), Color.blue(topColor))
        val middle = Color.argb(200, 0, 0, 0)
        val bottom = Color.argb(235, 0, 0, 0)
        scrimPaint.shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            intArrayOf(top, middle, bottom),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        updateShader()
    }

    override fun onDraw(canvas: Canvas) {
        val bitmap = backdrop
        val viewWidth = width.toFloat()
        val viewHeight = height.toFloat()
        if (bitmap != null && viewWidth > 0f && viewHeight > 0f) {
            val scale = max(viewWidth / bitmap.width, viewHeight / bitmap.height)
            val drawWidth = bitmap.width * scale
            val drawHeight = bitmap.height * scale
            dstRect.set(
                (viewWidth - drawWidth) / 2f,
                (viewHeight - drawHeight) / 2f,
                (viewWidth + drawWidth) / 2f,
                (viewHeight + drawHeight) / 2f
            )
            canvas.drawBitmap(bitmap, null, dstRect, bitmapPaint)
        }
        if (scrimPaint.shader != null) {
            canvas.drawRect(0f, 0f, viewWidth, viewHeight, scrimPaint)
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        backdrop?.recycle()
        backdrop = null
    }
}
