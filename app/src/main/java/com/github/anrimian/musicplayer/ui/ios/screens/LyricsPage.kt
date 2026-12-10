package com.github.anrimian.musicplayer.ui.ios.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.github.anrimian.musicplayer.ui.ios.theme.AudiooSpacing
import com.github.anrimian.musicplayer.ui.ios.theme.AudiooType

/**
 * Lyrics as the track carries them: large centred text on the dark player background.
 * The app stores plain lyrics (no timings), so there is no line following the playhead;
 * when a track has none, the page says so instead of showing an empty screen.
 */
@Composable
fun LyricsPage(
    lyrics: String?,
    modifier: Modifier = Modifier,
) {
    val text = lyrics?.trim().orEmpty()
    val lyricsStyle = AudiooType.body.copy(
        fontSize = 26.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.SemiBold
    )
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Spacer(Modifier.height(AudiooSpacing.xl))
        androidx.compose.material3.Text(
            text = "Lyrics",
            style = AudiooType.headline,
            color = Color.White,
            modifier = Modifier.padding(horizontal = AudiooSpacing.l)
        )
        Spacer(Modifier.height(AudiooSpacing.l))
        if (text.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = AudiooSpacing.l),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(AudiooSpacing.xxl))
                androidx.compose.material3.Text(
                    text = "No lyrics for this song",
                    style = AudiooType.body,
                    color = Color(0x99FFFFFF)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AudiooSpacing.l)
                    .padding(bottom = AudiooSpacing.xxl)
            ) {
                androidx.compose.material3.Text(
                    text = text,
                    style = lyricsStyle,
                    color = Color.White
                )
            }
        }
    }
}
