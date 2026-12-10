package com.github.anrimian.musicplayer.ui.ios

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.github.anrimian.musicplayer.di.Components
import com.github.anrimian.musicplayer.ui.ios.theme.AudiooColors
import com.github.anrimian.musicplayer.ui.ios.theme.LocalAudiooColors
import com.github.anrimian.musicplayer.ui.ios.theme.LocalAudiooIsDark

/**
 * Provides the system colours for the current light or dark setting and paints the
 * system background behind everything. No Material theme, no ripple, no tonal surfaces.
 */
@Composable
fun AudiooTheme(
    dark: Boolean = isDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = remember(dark) { if (dark) AudiooColors.dark else AudiooColors.light }
    CompositionLocalProvider(
        LocalAudiooColors provides colors,
        LocalAudiooIsDark provides dark
    ) {
        Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
            content()
        }
    }
}

@Composable
private fun isDarkTheme(): Boolean {
    val context = androidx.compose.ui.platform.LocalContext.current
    return remember {
        val mode = context.resources.configuration.uiMode and
            android.content.res.Configuration.UI_MODE_NIGHT_MASK
        mode == android.content.res.Configuration.UI_MODE_NIGHT_YES
    }
}
