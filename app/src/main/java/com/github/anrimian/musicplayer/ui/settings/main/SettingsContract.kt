package com.github.anrimian.musicplayer.ui.settings.main

import androidx.compose.runtime.Immutable
import com.github.anrimian.musicplayer.domain.interactors.player.screen.CurrentAction
import com.github.anrimian.musicplayer.domain.interactors.player.screen.NoAction
import com.github.anrimian.musicplayer.ui.common.effects.BaseEffect

@Immutable
data class SettingsState(
    val missingCompositionsCount: Int = 0,
    /**
     * The same value the player screen used to show in the drawer header: scanning progress or the
     * number of missing files.
     */
    val currentAction: CurrentAction = NoAction
)

sealed interface SettingsEffect : BaseEffect {
    data object OpenMissingFilesDialog : SettingsEffect
}