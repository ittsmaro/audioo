package com.github.anrimian.musicplayer.ui.player_screen.nowplaying

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.math.max

/**
 * A translucent surface that frosts whatever sits behind it.
 *
 * The host hands it the view that scrolls underneath; the surface takes a small
 * snapshot of that view, blurs it and draws it back under a translucent tint and a
 * hairline top border. Refreshing on scroll stop keeps it cheap on older devices.
 */
class GlassSurfaceView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {

    private val bitmapPaint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
    private val tintPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val hairlinePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val dstRect = RectF()
    private val sourceRect = Rect()

    private var source: View? = null
    private var frosted: Bitmap? = null

    private var cornerRadius = 0f
    private var tintColor = DEFAULT_TINT

    init {
        tintPaint.color = tintColor
        hairlinePaint.color = HAIRLINE
        hairlinePaint.style = Paint.Style.STROKE
        hairlinePaint.strokeWidth = resources.displayMetrics.density
        setWillNotDraw(false)
    }

    fun setSource(view: View) {
        source = view
        refresh()
    }

    fun setTint(color: Int) {
        tintColor = color
        tintPaint.color = color
        invalidate()
    }

    fun setSurfaceCornerRadius(radiusPx: Float) {
        cornerRadius = radiusPx
        invalidate()
    }

    fun refresh() {
        val view = source ?: return
        if (width == 0 || height == 0) return
        val location = IntArray(2)
        view.getLocationInWindow(location)
        val ownLocation = IntArray(2)
        getLocationInWindow(ownLocation)
        val offsetX = (ownLocation[0] - location[0]).coerceAtLeast(0)
        val offsetY = (ownLocation[1] - location[1]).coerceAtLeast(0)
        if (offsetX >= view.width || offsetY >= view.height) return

        val sampleWidth = max(1, view.width / SAMPLE_DIVIDER)
        val sampleHeight = max(1, view.height / SAMPLE_DIVIDER)
        val snapshot = try {
            Bitmap.createBitmap(sampleWidth, sampleHeight, Bitmap.Config.ARGB_8888)
        } catch (ignored: OutOfMemoryError) {
            return
        }
        val canvas = Canvas(snapshot)
        canvas.scale(sampleWidth.toFloat() / view.width, sampleHeight.toFloat() / view.height)
        canvas.translate(-offsetX.toFloat(), -offsetY.toFloat())
        view.draw(canvas)

        val scale = snapshot.width.toFloat() / width.coerceAtLeast(1)
        val left = (offsetX * scale).toInt().coerceIn(0, snapshot.width - 1)
        val top = (offsetY * scale).toInt().coerceIn(0, snapshot.height - 1)
        val cropWidth = (width * scale).toInt().coerceIn(1, snapshot.width - left)
        val cropHeight = (height * scale).toInt().coerceIn(1, snapshot.height - top)
        sourceRect.set(left, top, left + cropWidth, top + cropHeight)

        val cropped = Bitmap.createBitmap(snapshot, sourceRect.left, sourceRect.top, cropWidth, cropHeight)
        if (cropped !== snapshot) snapshot.recycle()
        val blurred = ArtworkBlur.blur(cropped)
        if (blurred !== cropped) cropped.recycle()

        frosted?.recycle()
        frosted = blurred
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val bitmap = frosted
        dstRect.set(0f, 0f, width.toFloat(), height.toFloat())
        if (cornerRadius > 0f) {
            val path = android.graphics.Path().apply {
                addRoundRect(dstRect, cornerRadius, cornerRadius, android.graphics.Path.Direction.CW)
            }
            canvas.save()
            canvas.clipPath(path)
            if (bitmap != null) canvas.drawBitmap(bitmap, null, dstRect, bitmapPaint)
            canvas.drawRect(dstRect, tintPaint)
            canvas.restore()
            canvas.drawPath(path, hairlinePaint)
            return
        }
        if (bitmap != null) {
            canvas.drawBitmap(bitmap, null, dstRect, bitmapPaint)
        } else {
            canvas.drawRect(dstRect, tintPaint)
            return
        }
        canvas.drawRect(dstRect, tintPaint)
        canvas.drawLine(0f, 0f, width.toFloat(), 0f, hairlinePaint)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        frosted?.recycle()
        frosted = null
    }

    private companion object {
        private const val SAMPLE_DIVIDER = 8
        private const val DEFAULT_TINT = 0xB3121212.toInt()
        private const val HAIRLINE = 0x1FFFFFFF
    }
}
