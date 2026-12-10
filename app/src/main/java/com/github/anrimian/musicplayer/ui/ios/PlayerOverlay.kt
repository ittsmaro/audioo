package com.github.anrimian.musicplayer.ui.ios

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.github.anrimian.musicplayer.domain.models.composition.Composition
import com.github.anrimian.musicplayer.ui.ios.screens.PlayerScreen
import com.github.anrimian.musicplayer.ui.ios.theme.AudiooMotion
import kotlinx.coroutines.launch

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
    lyrics: String? = null,
    queueItems: List<com.github.anrimian.musicplayer.domain.models.play_queue.PlayQueueItem> = emptyList(),
    currentItemId: Long? = null,
    onQueueItemClick: (Int) -> Unit = {},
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

    if (!opened && progress.value <= 0.001f) {
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val p = progress.value
                val startScale = 0.92f
                val dragFraction = (dragOffset / screenHeightPx).coerceIn(0f, 1f)
                scaleX = (startScale + (1f - startScale) * p) * (1f - dragFraction * 0.06f)
                scaleY = (startScale + (1f - startScale) * p) * (1f - dragFraction * 0.03f)
                translationY = (1f - p) * with(density) { 28.dp.toPx() } + dragOffset
                alpha = p.coerceIn(0f, 1f)
            }
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { delta ->
                    dragOffset = (dragOffset + delta).coerceAtLeast(0f)
                },
                onDragStopped = { velocity ->
                    val fraction = dragOffset / screenHeightPx
                    val fastEnough = velocity > 1800f
                    if (fraction > 0.28f || fastEnough) {
                        dragOffset = 0f
                        onClose()
                    } else {
                        val from = dragOffset
                        scope.launch {
                            animate(
                                initialValue = from,
                                targetValue = 0f,
                                animationSpec = AudiooMotion.snappy()
                            ) { value, _ -> dragOffset = value }
                        }
                    }
                }
            )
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
            onQueue = { },
            lyrics = lyrics,
            queueItems = queueItems,
            currentItemId = currentItemId,
            onQueueItemClick = onQueueItemClick
        )
    }
}
