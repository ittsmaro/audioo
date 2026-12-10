package com.github.anrimian.musicplayer.ui.ios.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.anrimian.musicplayer.domain.models.play_queue.PlayQueueItem
import com.github.anrimian.musicplayer.ui.ios.CoverImage
import com.github.anrimian.musicplayer.ui.ios.theme.AudiooRadius
import com.github.anrimian.musicplayer.ui.ios.theme.AudiooSpacing
import com.github.anrimian.musicplayer.ui.ios.theme.AudiooType

/**
 * Up next: the queue as it really is, with the playing row marked.
 */
@Composable
fun QueuePage(
    items: List<PlayQueueItem>,
    currentItemId: Long?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AudiooSpacing.m, vertical = AudiooSpacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.material3.Text(
                text = "Up Next",
                style = AudiooType.title2,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            androidx.compose.material3.Text(
                text = items.size.toString(),
                style = AudiooType.subhead,
                color = Color(0x8CFFFFFF)
            )
        }
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            itemsIndexed(items) { index, item ->
                val isCurrent = item.itemId == currentItemId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(index) }
                        .padding(horizontal = AudiooSpacing.m),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CoverImage(
                        composition = item,
                        modifier = Modifier.size(40.dp),
                        cornerRadius = AudiooRadius.coverSmall
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = AudiooSpacing.s)
                    ) {
                        androidx.compose.material3.Text(
                            text = item.title,
                            style = AudiooType.body,
                            color = if (isCurrent) Color(0xFFFF375F) else Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        androidx.compose.material3.Text(
                            text = item.artist ?: "",
                            style = AudiooType.subhead,
                            color = Color(0x99FFFFFF),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(AudiooSpacing.xxl)) }
        }
    }
}
