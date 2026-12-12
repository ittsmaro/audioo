package com.github.anrimian.musicplayer.ui.player_screen.view

/**
 * Where the drawer header used to keep the current song and the file-scanning status. The drawer is
 * gone, so the state lives here in one place and a future screen can render it without digging the
 * values out of the player fragment again.
 */
class PlayerHeaderState {

    var scannerStateText: String? = null
        private set

    var scannerStateClickable: Boolean = false
        private set

    fun setScannerState(text: String?, clickable: Boolean) {
        scannerStateText = text
        scannerStateClickable = clickable
    }
}
