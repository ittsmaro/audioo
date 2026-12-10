package com.github.anrimian.musicplayer.ui.ios.components

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur

/**
 * The liquid glass surfaces: on Android 13 and up the content behind a surface is blurred
 * for real through Haze, and below 13 the surface keeps the translucent fill and hairline
 * it is drawn with, so the older devices see glass without a fake blur.
 */
val supportsRealBlur: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

@Composable
fun rememberGlassBlurStyle(): HazeBlurStyle = remember {
    HazeBlurStyle { blurRadius(28.dp) }
}

fun Modifier.glassBlur(state: HazeState?, style: HazeBlurStyle): Modifier {
    if (state == null || !supportsRealBlur) return this
    return this.hazeBlur(input = HazeInput.Sources(state), style = style)
}
