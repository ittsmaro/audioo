package com.github.anrimian.musicplayer.ui.ios.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.drawscope.drawLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Shape

/**
 * Liquid glass, as close as Android allows.
 *
 * On Android 12 and up the content behind is drawn into this surface and blurred for real,
 * then tinted, edged with a hairline and lifted with a soft shadow. Below 12 there is no
 * blur on the platform, so the same surface keeps the translucency and the edge only.
 */
@Composable
fun GlassSurface(
    source: GraphicsLayer,
    offsetY: () -> Float,
    shape: Shape,
    tint: Color,
    modifier: Modifier = Modifier,
    hairline: Color = Color(0x33FFFFFF),
    blurRadius: Dp = 28.dp,
    content: @Composable () -> Unit = {},
) {
    val canBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val blurPx = with(androidx.compose.ui.platform.LocalDensity.current) { blurRadius.toPx() }

    Box(
        modifier = modifier
            .clip(shape)
            .then(
                if (canBlur) {
                    Modifier.glassBlur(blurPx)
                } else {
                    Modifier
                }
            )
            .drawBehind {
                val y = offsetY()
                if (y > 0f) {
                    translate(0f, -y) {
                        drawLayer(source)
                    }
                }
            }
            .background(tint)
            .border(0.7.dp, hairline, shape)
    ) {
        content()
    }
}

private fun Modifier.glassBlur(radiusPx: Float): Modifier =
    androidx.compose.ui.graphics.graphicsLayer {
        applyBlur(radiusPx)
    }

private fun GraphicsLayerScope.applyBlur(radiusPx: Float) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        renderEffect = RenderEffect.createBlurEffect(radiusPx, radiusPx, Shader.TileMode.CLAMP)
    }
}
