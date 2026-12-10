package com.github.anrimian.musicplayer.ui.ios.components

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.rememberHazeState

/**
 * The liquid glass surfaces. On Android 13 and up the content behind a surface is
 * blurred for real, and below 13 the surface keeps the translucent fill and hairline
 * it is drawn with, so older devices see glass with the content visible and no fake blur.
 */
val supportsRealBlur: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

@Composable
fun rememberGlassState(): HazeState = rememberHazeState()

@Composable
fun rememberGlassStyle(): HazeStyle = remember {
    HazeStyle(
        backgroundColor = Color.Transparent,
        tints = emptyList(),
        blurRadius = 28.dp,
        noiseFactor = 0f
    )
}

fun Modifier.glassBlur(state: HazeState?, style: HazeStyle): Modifier {
    if (state == null || !supportsRealBlur) return this
    return hazeEffect(state = state, style = style)
}
