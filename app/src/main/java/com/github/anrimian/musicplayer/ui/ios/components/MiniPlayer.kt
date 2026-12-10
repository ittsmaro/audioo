package com.github.anrimian.musicplayer.ui.ios.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.anrimian.musicplayer.domain.models.composition.Composition
import com.github.anrimian.musicplayer.ui.ios.CoverImage
import com.github.anrimian.musicplayer.ui.ios.theme.AudiooRadius
import com.github.anrimian.musicplayer.ui.ios.theme.AudiooSpacing
import com.github.anrimian.musicplayer.ui.ios.theme.AudiooType
import com.github.anrimian.musicplayer.ui.ios.theme.LocalAudiooColors
import com.github.anrimian.musicplayer.ui.ios.theme.continuousShape

/**
 * The floating mini player: artwork, two lines of text, transport, and a hairline of progress
 * along the bottom edge. It sits above the tab bar and opens the full player from its own rectangle.
 */
@Composable
fun MiniPlayer(
    composition: Composition,
    isPlaying: Boolean,
    position: Long,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: dev.chrisbanes.haze.HazeState? = null,
) {
    val colors = LocalAudiooColors.current
    val glassStyle = rememberGlassBlurStyle()
    val fill = if (colors.isDark) Color(0x991C1C1E) else Color(0x99FFFFFF)
    val hairline = if (colors.isDark) Color(0x26FFFFFF) else Color(0x12000000)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(62.dp)
            .clip(continuousShape(AudiooRadius.miniPlayer))
            .glassBlur(hazeState, glassStyle)
            .background(fill, continuousShape(AudiooRadius.miniPlayer))
            .border(0.7.dp, hairline, continuousShape(AudiooRadius.miniPlayer))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onOpen
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CoverImage(
                composition = composition,
                modifier = Modifier.size(44.dp),
                cornerRadius = 8.dp
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp)
            ) {
                androidx.compose.material3.Text(
                    text = composition.title,
                    style = AudiooType.subheadSemibold,
                    color = colors.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                androidx.compose.material3.Text(
                    text = composition.artist ?: "",
                    style = AudiooType.footnote,
                    color = colors.secondaryLabel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TransportButton(
                playing = isPlaying,
                size = 30.dp,
                onClick = onPlayPause
            )
            Box(modifier = Modifier.width(6.dp))
            NextButton(onClick = onNext, tint = colors.label)
        }

        val fraction = if (composition.duration > 0) {
            (position.toFloat() / composition.duration).coerceIn(0f, 1f)
        } else 0f
        Canvas(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(2.dp)
                .padding(horizontal = 10.dp)
        ) {
            drawRect(color = Color(0x33FFFFFF), size = Size(size.width, size.height))
            drawRect(
                color = Color(0xCCFFFFFF),
                size = Size(size.width * fraction, size.height)
            )
        }
    }
}

@Composable
private fun TransportButton(playing: Boolean, size: androidx.compose.ui.unit.Dp, onClick: () -> Unit) {
    val colors = LocalAudiooColors.current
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
        if (playing) {
            val barWidth = w * 0.16f
            drawRoundRect(
                color = colors.label,
                topLeft = Offset(w * 0.26f, h * 0.16f),
                size = Size(barWidth, h * 0.68f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.04f)
            )
            drawRoundRect(
                color = colors.label,
                topLeft = Offset(w * 0.58f, h * 0.16f),
                size = Size(barWidth, h * 0.68f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.04f)
            )
        } else {
            val path = Path().apply {
                moveTo(w * 0.3f, h * 0.16f)
                lineTo(w * 0.82f, h * 0.5f)
                lineTo(w * 0.3f, h * 0.84f)
                close()
            }
            drawPath(path, color = colors.label)
        }
    }
}

@Composable
private fun NextButton(onClick: () -> Unit, tint: Color) {
    Canvas(
        modifier = Modifier
            .size(26.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.18f, h * 0.2f)
            lineTo(w * 0.18f, h * 0.8f)
            lineTo(w * 0.62f, h * 0.5f)
            close()
        }
        drawPath(path, color = tint)
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.66f, h * 0.2f),
            size = Size(w * 0.1f, h * 0.6f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.03f)
        )
    }
}
