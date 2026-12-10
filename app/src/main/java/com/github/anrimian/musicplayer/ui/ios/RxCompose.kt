package com.github.anrimian.musicplayer.ui.ios

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.disposables.Disposable

/** Collects a stream into Compose state for as long as the composable is alive. */
@Composable
fun <T : Any> Observable<T>.collectAsState(initial: T): State<T> {
    val state = remember(this) { mutableStateOf(initial) }
    DisposableEffect(this) {
        val disposable: Disposable = subscribe { state.value = it }
        onDispose { disposable.dispose() }
    }
    return state
}
