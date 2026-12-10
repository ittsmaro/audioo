package com.github.anrimian.musicplayer.ui.ios.theme

import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/**
 * A continuous corner (squircle) shape, not a circular arc.
 *
 * Each corner is sampled from a superellipse, which meets the straight edge
 * tangentially, so the corner reads as carved rather than cut.
 */
class ContinuousCornerShape(
    private val radius: Dp,
    private val smoothing: Float = 0.5f,
) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val radiusPx = with(density) { radius.toPx() }
        val maxRadius = min(size.width, size.height) / 2f
        val r = radiusPx.coerceIn(0f, maxRadius)
        if (r <= 0f) {
            return Outline.Rectangle(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
        }
        return Outline.Generic(buildPath(size.width, size.height, r, smoothing))
    }

    companion object {

        fun buildPath(width: Float, height: Float, radius: Float, smoothing: Float): Path {
            val path = Path()
            val exponent = 2f / (2f + smoothing * 4f)
            val steps = 16
            var started = false

            fun point(cx: Float, cy: Float, angleDeg: Float): Pair<Float, Float> {
                val angle = Math.toRadians(angleDeg.toDouble())
                val c = cos(angle).toFloat()
                val s = sin(angle).toFloat()
                val dx = radius * (if (c < 0f) -1f else 1f) * kotlin.math.abs(c).pow(exponent)
                val dy = radius * (if (s < 0f) -1f else 1f) * kotlin.math.abs(s).pow(exponent)
                return (cx + dx) to (cy + dy)
            }

            fun corner(cx: Float, cy: Float, from: Float, to: Float) {
                for (i in 0..steps) {
                    val angle = from + (to - from) * i / steps
                    val (x, y) = point(cx, cy, angle)
                    if (!started) {
                        path.moveTo(x, y)
                        started = true
                    } else {
                        path.lineTo(x, y)
                    }
                }
            }

            // clockwise, starting on the top edge
            corner(width - radius, radius, -90f, 0f)
            corner(width - radius, height - radius, 0f, 90f)
            corner(radius, height - radius, 90f, 180f)
            corner(radius, radius, 180f, 270f)
            path.close()
            return path
        }

        fun cornerSize(radius: Dp): CornerSize = CornerSize(radius)
    }
}

fun continuousShape(radius: Dp, smoothing: Float = 0.5f): Shape =
    ContinuousCornerShape(radius, smoothing)

val CapsuleShape: Shape = ContinuousCornerShape(1000.dp, 0f)
