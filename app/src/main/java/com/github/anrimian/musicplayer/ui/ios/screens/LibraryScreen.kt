package com.github.anrimian.musicplayer.ui.ios.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
 * The library: a large title, a search field when asked for, and song rows with artwork.
 */
@Composable
fun LibraryScreen(
    compositions: List<Composition>,
    currentCompositionId: Long?,
    onPlay: (Int) -> Unit,
    modifier: Modifier = Modifier,
    searchEnabled: Boolean = false,
) {
    val colors = LocalAudiooColors.current

    LazyColumn(modifier = modifier.fillMaxSize()) {
        item {
            Column(modifier = Modifier.padding(horizontal = AudiooSpacing.m)) {
                Spacer(Modifier.height(AudiooSpacing.xs))
                androidx.compose.material3.Text(
                    text = if (searchEnabled) "Search" else "Library",
                    style = AudiooType.largeTitle,
                    color = colors.label
                )
                Spacer(Modifier.height(AudiooSpacing.s))
                if (searchEnabled) {
                    SearchField()
                    Spacer(Modifier.height(AudiooSpacing.s))
                }
                androidx.compose.material3.Text(
                    text = "Songs",
                    style = AudiooType.title2,
                    color = colors.label
                )
                Spacer(Modifier.height(AudiooSpacing.xs))
            }
        }

        itemsIndexed(compositions) { index, composition ->
            SongRow(
                composition = composition,
                isCurrent = composition.id == currentCompositionId,
                onClick = { onPlay(index) }
            )
        }

        item { Spacer(Modifier.height(AudiooSpacing.xxl)) }
    }
}

@Composable
private fun SongRow(
    composition: Composition,
    isCurrent: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalAudiooColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(AudiooSpacing.songRow)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = AudiooSpacing.m),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CoverImage(
            composition = composition,
            modifier = Modifier.size(46.dp),
            cornerRadius = AudiooRadius.coverSmall
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = AudiooSpacing.s)
        ) {
            androidx.compose.material3.Text(
                text = composition.title,
                style = AudiooType.body,
                color = if (isCurrent) colors.accent else colors.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            androidx.compose.material3.Text(
                text = composition.artist ?: "",
                style = AudiooType.subhead,
                color = colors.secondaryLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        androidx.compose.material3.Text(
            text = formatDuration(composition.duration),
            style = AudiooType.subhead,
            color = colors.tertiaryLabel
        )
    }
}

@Composable
private fun SearchField() {
    val colors = LocalAudiooColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .background(colors.fill, continuousShape(10.dp)),
        contentAlignment = Alignment.CenterStart
    ) {
        androidx.compose.material3.Text(
            text = "Search",
            style = AudiooType.body,
            color = colors.tertiaryLabel,
            modifier = Modifier.padding(horizontal = AudiooSpacing.s)
        )
    }
}

private fun formatDuration(millis: Long): String {
    val totalSeconds = (millis / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:" + seconds.toString().padStart(2, '0')
}
