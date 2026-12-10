package com.github.anrimian.musicplayer.ui.ios

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.github.anrimian.musicplayer.di.Components
import com.github.anrimian.musicplayer.domain.models.composition.Composition
import com.github.anrimian.musicplayer.ui.ios.theme.continuousShape
import java.util.concurrent.ConcurrentHashMap

private val coverCache = ConcurrentHashMap<Long, android.graphics.Bitmap>()

/**
 * The artwork for a composition, with a soft placeholder until it loads.
 */
@Composable
fun CoverImage(
    composition: Composition?,
    modifier: Modifier = Modifier,
    cornerRadius: androidx.compose.ui.unit.Dp = 6.dp,
) {
    var bitmap by remember(composition?.id) { mutableStateOf(composition?.id?.let(coverCache::get)) }

    LaunchedEffect(composition?.id) {
        val item = composition ?: return@LaunchedEffect
        if (bitmap != null) return@LaunchedEffect
        Components.getAppComponent().imageLoader().loadImage(item) { loaded ->
            if (loaded != null) {
                coverCache[item.id] = loaded
                bitmap = loaded
            }
        }
    }

    DisposableEffect(composition?.id) {
        onDispose { }
    }

    Box(modifier = modifier.background(placeholderBrush, continuousShape(cornerRadius))) {
        val image = bitmap
        if (image != null) {
            Image(
                bitmap = image.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }
    }
}

private val placeholderBrush = Brush.verticalGradient(
    listOf(
        androidx.compose.ui.graphics.Color(0xFF3A3A3C),
        androidx.compose.ui.graphics.Color(0xFF1C1C1E)
    )
)
