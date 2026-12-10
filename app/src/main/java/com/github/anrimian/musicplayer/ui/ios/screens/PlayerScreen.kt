package com.github.anrimian.musicplayer.ui.ios.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.github.anrimian.musicplayer.domain.models.composition.Composition
import com.github.anrimian.musicplayer.ui.ios.CoverImage
import com.github.anrimian.musicplayer.ui.ios.theme.AudiooRadius
import com.github.anrimian.musicplayer.ui.ios.theme.AudiooSpacing
import com.github.anrimian.musicplayer.ui.ios.theme.AudiooType
import com.github.anrimian.musicplayer.ui.ios.theme.continuousShape

/**
 * The full screen player: the artwork itself as a blurred backdrop under a gradient to black,
 * the cover, the track, a thin seek bar, transport, volume and the lyrics and queue buttons.
 */
@Composable
fun PlayerScreen(
    composition: Composition,
    isPlaying: Boolean,
    position: Long,
    onSeek: (Float) -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onLyrics: () -> Unit,
    onQueue: () -> Unit,
    modifier: Modifier = Modifier,
    lyrics: String? = null,
    queueItems: List<com.github.anrimian.musicplayer.domain.models.play_queue.PlayQueueItem> = emptyList(),
    currentItemId: Long? = null,
    onQueueItemClick: (Int) -> Unit = {},
) {
    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {

        // backdrop: the artwork blurred, then faded to black at the bottom
        CoverImage(
            composition = composition,
            modifier = Modifier
                .fillMaxSize()
                .blur(60.dp),
            cornerRadius = 0.dp
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0x66FFFFFF),
                        0.35f to Color(0x99000000),
                        1f to Color(0xFF000000)
                    )
                )
        )

        val scope = androidx.compose.runtime.rememberCoroutineScope()
        val pagerState = androidx.compose.foundation.pager.rememberPagerState(pageCount = { 3 })

        androidx.compose.foundation.pager.HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            if (page == 0) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = AudiooSpacing.l),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(AudiooSpacing.xl))

            CoverImage(
                composition = composition,
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .aspectRatio(1f),
                cornerRadius = AudiooRadius.coverLarge
            )

            Spacer(Modifier.height(AudiooSpacing.xl))

            androidx.compose.material3.Text(
                text = composition.title,
                style = AudiooType.title3,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            androidx.compose.material3.Text(
                text = composition.artist ?: "",
                style = AudiooType.body,
                color = Color(0xB3FFFFFF),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(AudiooSpacing.l))

            SeekBar(
                position = position,
                duration = composition.duration,
                onSeek = onSeek
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                androidx.compose.material3.Text(
                    text = formatTime(position),
                    style = AudiooType.caption1,
                    color = Color(0x8CFFFFFF)
                )
                androidx.compose.material3.Text(
                    text = "-" + formatTime((composition.duration - position).coerceAtLeast(0)),
                    style = AudiooType.caption1,
                    color = Color(0x8CFFFFFF)
                )
            }

            Spacer(Modifier.height(AudiooSpacing.xl))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TransportButton(icon = TransportIcon.Previous, size = 34.dp, onClick = onPrevious)
                Spacer(Modifier.width(AudiooSpacing.xxl))
                TransportButton(
                    icon = if (isPlaying) TransportIcon.Pause else TransportIcon.Play,
                    size = 52.dp,
                    onClick = onPlayPause
                )
                Spacer(Modifier.width(AudiooSpacing.xxl))
                TransportButton(icon = TransportIcon.Next, size = 34.dp, onClick = onNext)
            }

            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BottomButton(
                    icon = BottomIcon.Lyrics,
                    onClick = { scope.launch { pagerState.animateScrollToPage(2) } }
                )
                BottomButton(
                    icon = BottomIcon.Queue,
                    onClick = { scope.launch { pagerState.animateScrollToPage(1) } }
                )
            }

            Spacer(Modifier.height(AudiooSpacing.l))
        }
            } else {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    if (page == 1) {
                        QueuePage(
                            items = queueItems,
                            currentItemId = currentItemId,
                            onSelect = onQueueItemClick
                        )
                    } else {
                        LyricsPage(lyrics = lyrics)
                    }
                }
            }
        }
    }
}

@Composable
private fun SeekBar(position: Long, duration: Long, onSeek: (Float) -> Unit) {
    var draggingFraction by remember { mutableStateOf<Float?>(null) }
    var widthPx by remember { mutableStateOf(1f) }
    val playedFraction = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f
    val fraction = draggingFraction ?: playedFraction

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(20.dp)
            .pointerInput(duration) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        draggingFraction = (offset.x / size.width).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        draggingFraction?.let { onSeek(it) }
                        draggingFraction = null
                    },
                    onDragCancel = { draggingFraction = null },
                    onHorizontalDrag = { change, _ ->
                        draggingFraction = (change.position.x / size.width).coerceIn(0f, 1f)
                    }
                )
            }
    ) {
        widthPx = size.width
        val trackHeight = size.height * 0.2f
        val top = (size.height - trackHeight) / 2f
        drawRoundRect(
            color = Color(0x4DFFFFFF),
            topLeft = Offset(0f, top),
            size = Size(size.width, trackHeight),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackHeight / 2f)
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(0f, top),
            size = Size(size.width * fraction, trackHeight),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackHeight / 2f)
        )
    }
}

private enum class TransportIcon { Play, Pause, Previous, Next }
private enum class BottomIcon { Lyrics, Queue }

@Composable
private fun TransportButton(icon: TransportIcon, size: androidx.compose.ui.unit.Dp, onClick: () -> Unit) {
    Canvas(
        modifier = Modifier
            .size(size)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        val w = this.size.width
        val h = this.size.height
        when (icon) {
            TransportIcon.Play -> {
                val path = Path().apply {
                    moveTo(w * 0.28f, h * 0.14f)
                    lineTo(w * 0.86f, h * 0.5f)
                    lineTo(w * 0.28f, h * 0.86f)
                    close()
                }
                drawPath(path, Color.White)
            }
            TransportIcon.Pause -> {
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.26f, h * 0.14f),
                    size = Size(w * 0.16f, h * 0.72f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.04f)
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.58f, h * 0.14f),
                    size = Size(w * 0.16f, h * 0.72f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.04f)
                )
            }
            TransportIcon.Previous -> {
                val path = Path().apply {
                    moveTo(w * 0.82f, h * 0.14f)
                    lineTo(w * 0.82f, h * 0.86f)
                    lineTo(w * 0.3f, h * 0.5f)
                    close()
                }
                drawPath(path, Color.White)
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.14f, h * 0.14f),
                    size = Size(w * 0.09f, h * 0.72f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.03f)
                )
            }
            TransportIcon.Next -> {
                val path = Path().apply {
                    moveTo(w * 0.18f, h * 0.14f)
                    lineTo(w * 0.18f, h * 0.86f)
                    lineTo(w * 0.7f, h * 0.5f)
                    close()
                }
                drawPath(path, Color.White)
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.77f, h * 0.14f),
                    size = Size(w * 0.09f, h * 0.72f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.03f)
                )
            }
        }
    }
}

@Composable
private fun BottomButton(icon: BottomIcon, onClick: () -> Unit) {
    Canvas(
        modifier = Modifier
            .size(30.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        val w = size.width
        val h = size.height
        when (icon) {
            BottomIcon.Lyrics -> {
                drawRoundRect(
                    color = Color(0xCCFFFFFF),
                    topLeft = Offset(w * 0.08f, h * 0.14f),
                    size = Size(w * 0.84f, h * 0.58f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.14f),
                    style = Stroke(width = w * 0.07f)
                )
                val tail = Path().apply {
                    moveTo(w * 0.3f, h * 0.7f)
                    lineTo(w * 0.26f, h * 0.9f)
                    lineTo(w * 0.5f, h * 0.72f)
                }
                drawPath(tail, Color(0xCCFFFFFF), style = Stroke(width = w * 0.07f))
            }
            BottomIcon.Queue -> {
                for (i in 0..2) {
                    drawRoundRect(
                        color = Color(0xCCFFFFFF),
                        topLeft = Offset(w * 0.12f, h * (0.22f + i * 0.24f)),
                        size = Size(w * (if (i == 2) 0.5f else 0.76f), h * 0.08f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.04f)
                    )
                }
            }
        }
    }
}

private fun formatTime(millis: Long): String {
    val totalSeconds = (millis / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:" + seconds.toString().padStart(2, '0')
}
