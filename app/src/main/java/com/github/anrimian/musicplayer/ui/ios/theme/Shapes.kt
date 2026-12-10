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
import kotlin.math.PI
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
            val exponent = (2f / (2f + smoothing * 4f))
            val steps = 16

            fun corner(cx: Float, cy: Float, startAngle: Float, direction: Float) {
                for (i in 0..steps) {
                    val angle = (startAngle + direction * (PI.toFloat() / 2f) * i / steps)
                    val dx = radius * cos(angle).coerceAtLeast(0f).pow(exponent)
                    val dy = radius * sin(angle).coerceAtLeast(0f).pow(exponent)
                    val x = cx + (if (cos(angle) < 0f) -dx else dx)
                    val y = cy + (if (sin(angle) < 0f) -dy else dy)
                    if (i == 0 && path.isEmpty) path.moveTo(x, y) else path.lineTo(x, y)
                }
            }

            path.moveTo(radius, 0f)
            path.lineTo(width - radius, 0f)
            corner(width - radius, radius, 0f, 1f)
            path.lineTo(width, height - radius)
            corner(width - radius, height - radius, (PI / 2).toFloat(), 1f)
            path.lineTo(radius, height)
            corner(radius, height - radius, PI.toFloat(), 1f)
            path.lineTo(0f, radius)
            corner(radius, radius, (3 * PI / 2).toFloat(), 1f)
            path.close()
            return path
        }

        fun cornerSize(radius: Dp): CornerSize = CornerSize(radius)
    }
}

fun continuousShape(radius: Dp, smoothing: Float = 0.5f): Shape =
    ContinuousCornerShape(radius, smoothing)

val CapsuleShape: Shape = ContinuousCornerShape(1000.dp, 0f)
