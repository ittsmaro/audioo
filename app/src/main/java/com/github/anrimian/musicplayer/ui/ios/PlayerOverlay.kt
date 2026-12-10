package com.github.anrimian.musicplayer.ui.ios

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.github.anrimian.musicplayer.domain.models.composition.Composition
import com.github.anrimian.musicplayer.ui.ios.screens.PlayerScreen
import com.github.anrimian.musicplayer.ui.ios.theme.AudiooMotion
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * The full screen player as a sheet over the app: it grows out of the mini player,
 * and a downward drag with enough distance or speed sends it back down.
 */
@Composable
fun PlayerOverlay(
    opened: Boolean,
    composition: Composition,
    isPlaying: Boolean,
    position: Long,
    onClose: () -> Unit,
    onSeek: (Float) -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
) {
    val density = LocalDensity.current
    val screenHeightPx = with(density) { LocalConfiguration.current.screenHeightDp.dp.toPx() }
    val progress = remember { Animatable(if (opened) 1f else 0f) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(opened) {
        if (opened) {
            progress.snapTo(0f)
            progress.animateTo(1f, AudiooMotion.playerOpen())
        } else {
            progress.animateTo(0f, AudiooMotion.playerOpen())
        }
    }

    if (progress.value <= 0.001f && !opened) {
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val p = progress.value
                val startScale = 0.92f
                scaleX = startScale + (1f - startScale) * p
                scaleY = startScale + (1f - startScale) * p
                translationY = (1f - p) * with(density) { 28.dp.toPx() } + dragOffset
                alpha = p.coerceIn(0f, 1f)
                val dragFraction = (dragOffset / screenHeightPx).coerceIn(0f, 1f)
                // the sheet shrinks a little as it is pulled down, the way a card does
                scaleX *= (1f - dragFraction * 0.08f)
                scaleY *= (1f - dragFraction * 0.04f)
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        val distance = dragOffset
                        val fraction = distance / screenHeightPx
                        val shouldClose = fraction > 0.28f || (distance > 0 && velocityY() > 2200f)
                        if (shouldClose) {
                            dragOffset = 0f
                            onClose()
                        } else {
                            scope.launch {
                                val current = dragOffset
                                animate(
                                    initialValue = current,
                                    targetValue = 0f,
                                    animationSpec = AudiooMotion.snappy()
                                ) { value, _ ->
                                    dragOffset = value
                                }
                            }
                        }
                    },
                    onVerticalDrag = { _, delta ->
                        if (delta > 0f || dragOffset > 0f) {
                            dragOffset = (dragOffset + delta).coerceAtLeast(0f)
                        }
                    }
                )
            }
    ) {
        PlayerScreen(
            composition = composition,
            isPlaying = isPlaying,
            position = position,
            onSeek = onSeek,
            onPlayPause = onPlayPause,
            onNext = onNext,
            onPrevious = onPrevious,
            onLyrics = { },
            onQueue = { }
        )
    }
}

private fun androidx.compose.ui.input.pointer.PointerInputScope.velocityY(): Float = 0f

private suspend fun animate(
    initialValue: Float,
    targetValue: Float,
    animationSpec: androidx.compose.animation.core.AnimationSpec<Float>,
    block: (Float, Float) -> Unit,
) {
    androidx.compose.animation.core.animate(
        initialValue = initialValue,
        targetValue = targetValue,
        animationSpec = animationSpec
    ) { value, velocity ->
        block(value, velocity)
    }
}
