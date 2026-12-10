package com.github.anrimian.musicplayer.ui.ios

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.github.anrimian.musicplayer.di.Components
import com.github.anrimian.musicplayer.domain.models.composition.Composition
import com.github.anrimian.musicplayer.domain.models.composition.source.LibraryCompositionSource
import com.github.anrimian.musicplayer.ui.ios.components.MiniPlayer
import com.github.anrimian.musicplayer.ui.ios.components.TabBar
import com.github.anrimian.musicplayer.ui.ios.screens.LibraryScreen
import com.github.anrimian.musicplayer.ui.ios.screens.SettingsScreen
import dev.chrisbanes.haze.hazeSource
import com.github.anrimian.musicplayer.ui.ios.components.rememberGlassState
import com.github.anrimian.musicplayer.ui.ios.theme.AudiooSpacing
import com.github.anrimian.musicplayer.ui.ios.theme.LocalAudiooColors
import io.reactivex.rxjava3.core.Observable
import java.util.concurrent.TimeUnit

enum class AudiooTab { Library, Search, Playlists, Settings }

data class NowPlaying(val composition: Composition?)

/**
 * The whole interface: a tab of content, a floating glass tab bar over it,
 * and the mini player riding above the bar.
 */
@Composable
fun AudiooRoot() {
    val colors = LocalAudiooColors.current
    val app = remember { Components.getAppComponent() }
    val player = remember { app.playerInteractor() }
    val service = remember { app.musicServiceInteractor() }

    val hazeState = rememberGlassState()

    var tab by remember { mutableStateOf(AudiooTab.Library) }
    var playerOpened by remember { mutableStateOf(false) }

    val compositions by remember {
        service.getCompositionsObservable(null)
    }.collectAsState(emptyList<Composition>())

    val nowPlaying by remember {
        player.getCurrentSourceObservable()
            .map { source -> NowPlaying((source.value as? LibraryCompositionSource)?.composition) }
    }.collectAsState(NowPlaying(null))
    val current = nowPlaying.composition

    val queue by remember {
        app.libraryPlayerInteractor().getPlayQueueObservable().toObservable()
    }.collectAsState(emptyList<com.github.anrimian.musicplayer.domain.models.play_queue.PlayQueueItem>())

    val lyrics by remember(current?.id) {
        val id = current?.id
        if (id == null) {
            Observable.just("")
        } else {
            app.libraryRepository()
                .getFullCompositionObservable(id)
                .map { full -> full.lyrics.orEmpty() }
                .onErrorReturnItem("")
        }
    }.collectAsState("")

    val isPlaying by remember {
        player.getIsPlayingStateObservable()
    }.collectAsState(false)

    val position by remember {
        player.getTrackPositionObservable().sample(500, TimeUnit.MILLISECONDS)
    }.collectAsState(0L)

    val barCollapse by animateFloatAsState(
        targetValue = if (playerOpened) 1f else 0f,
        animationSpec = com.github.anrimian.musicplayer.ui.ios.theme.AudiooMotion.smooth(),
        label = "barCollapse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .hazeSource(hazeState)
            ) {
                when (tab) {
                    AudiooTab.Library -> LibraryScreen(
                        compositions = compositions,
                        currentCompositionId = current?.id,
                        onPlay = { index ->
                            service.startPlayingFromCompositions(index).subscribe()
                        }
                    )
                    AudiooTab.Search -> LibraryScreen(
                        compositions = compositions,
                        currentCompositionId = current?.id,
                        onPlay = { index ->
                            service.startPlayingFromCompositions(index).subscribe()
                        },
                        searchEnabled = true
                    )
                    AudiooTab.Playlists -> EmptyTab(title = "Playlists")
                    AudiooTab.Settings -> SettingsScreen()
                }
            }
            Spacer(Modifier.height(140.dp))
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = AudiooSpacing.s)
                .padding(bottom = AudiooSpacing.xs)
        ) {
            val composition = current
            if (composition != null) {
                MiniPlayer(
                    composition = composition,
                    isPlaying = isPlaying,
                    position = position,
                    onPlayPause = { player.playOrPause() },
                    onNext = { service.skipToNext() },
                    onOpen = { playerOpened = true },
                    hazeState = hazeState
                )
                Spacer(Modifier.height(AudiooSpacing.xs))
            }
            TabBar(
                selected = tab,
                onSelect = { tab = it },
                hazeState = hazeState
            )
        }

        val openComposition = current
        if (openComposition != null) {
            PlayerOverlay(
                opened = playerOpened,
                composition = openComposition,
                isPlaying = isPlaying,
                position = position,
                onClose = { playerOpened = false },
                onSeek = { fraction ->
                    player.onSeekFinished((openComposition.duration * fraction).toLong())
                },
                onPlayPause = { player.playOrPause() },
                onNext = { service.skipToNext() },
                onPrevious = { service.skipToPrevious() },
                lyrics = lyrics,
                queueItems = queue,
                currentItemId = queue.firstOrNull { it.id == openComposition.id }?.itemId,
                onQueueItemClick = { index ->
                    queue.getOrNull(index)?.let { app.libraryPlayerInteractor().skipToItem(it.itemId) }
                }
            )
        }
    }
}

@Composable
private fun EmptyTab(title: String) {
    val colors = LocalAudiooColors.current
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.material3.Text(text = title, color = colors.secondaryLabel)
    }
}
