package com.github.anrimian.musicplayer.ui.ios.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.github.anrimian.musicplayer.ui.ios.AudiooTab
import com.github.anrimian.musicplayer.ui.ios.theme.AudiooMotion
import com.github.anrimian.musicplayer.ui.ios.theme.CapsuleShape
import com.github.anrimian.musicplayer.ui.ios.theme.LocalAudiooColors

/**
 * A floating capsule of tabs, glass over the content, no bar attached to the screen edge.
 */
@Composable
fun TabBar(
    selected: AudiooTab,
    onSelect: (AudiooTab) -> Unit,
    modifier: Modifier = Modifier,
    hazeState: dev.chrisbanes.haze.HazeState? = null,
) {
    val colors = LocalAudiooColors.current
    val glassStyle = rememberGlassBlurStyle()
    val glassFill = if (colors.isDark) Color(0x661C1C1E) else Color(0x66FFFFFF)
    val hairline = if (colors.isDark) Color(0x33FFFFFF) else Color(0x14000000)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(CapsuleShape)
            .glassBlur(hazeState, glassStyle)
            .background(glassFill, CapsuleShape)
            .border(0.7.dp, hairline, CapsuleShape)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        AudiooTab.entries.forEach { tab ->
            val isSelected = tab == selected
            val tint = if (isSelected) colors.label else colors.tertiaryLabel
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onSelect(tab) },
                contentAlignment = Alignment.Center
            ) {
                TabIcon(tab = tab, color = tint)
            }
        }
    }
}

@Composable
private fun TabIcon(tab: AudiooTab, color: Color) {
    Canvas(modifier = Modifier.size(26.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.075f)
        when (tab) {
            AudiooTab.Library -> {
                // three stacked bars with a note stem, drawn by hand at symbol weight
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.08f, h * 0.18f),
                    size = Size(w * 0.16f, h * 0.34f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.06f)
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.08f, h * 0.62f),
                    size = Size(w * 0.16f, h * 0.2f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.06f)
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.36f, h * 0.18f),
                    size = Size(w * 0.56f, h * 0.12f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.06f)
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.36f, h * 0.44f),
                    size = Size(w * 0.56f, h * 0.12f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.06f)
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.36f, h * 0.7f),
                    size = Size(w * 0.4f, h * 0.12f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.06f)
                )
            }
            AudiooTab.Search -> {
                drawCircle(
                    color = color,
                    radius = w * 0.29f,
                    center = Offset(w * 0.44f, h * 0.44f),
                    style = stroke
                )
                drawLine(
                    color = color,
                    start = Offset(w * 0.66f, h * 0.66f),
                    end = Offset(w * 0.88f, h * 0.88f),
                    strokeWidth = w * 0.085f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            }
            AudiooTab.Playlists -> {
                val path = Path().apply {
                    moveTo(w * 0.1f, h * 0.24f)
                    lineTo(w * 0.9f, h * 0.24f)
                    moveTo(w * 0.1f, h * 0.5f)
                    lineTo(w * 0.9f, h * 0.5f)
                    moveTo(w * 0.1f, h * 0.76f)
                    lineTo(w * 0.55f, h * 0.76f)
                }
                drawPath(path, color = color, style = stroke)
            }
            AudiooTab.Settings -> {
                drawCircle(
                    color = color,
                    radius = w * 0.18f,
                    center = Offset(w * 0.5f, h * 0.5f),
                    style = stroke
                )
                drawCircle(
                    color = color,
                    radius = w * 0.36f,
                    center = Offset(w * 0.5f, h * 0.5f),
                    style = Stroke(width = w * 0.06f, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(w * 0.12f, w * 0.12f)))
                )
            }
        }
    }
}
