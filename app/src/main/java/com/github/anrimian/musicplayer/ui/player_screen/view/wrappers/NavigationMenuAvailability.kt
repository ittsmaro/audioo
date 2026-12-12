package com.github.anrimian.musicplayer.ui.player_screen.view.wrappers

import com.github.anrimian.musicplayer.ui.utils.fragments.navigation.FragmentNavigation
import com.github.anrimian.musicplayer.ui.utils.fragments.navigation.FragmentStackListener

/**
 * The navigation drawer used to be locked in search, selection and expanded-player states. The menu
 * button replaces it, so the same states now decide whether the menu may open.
 */
class NavigationMenuAvailability {

    private var openedBottomSheet = false
    private var inRoot = true
    private var isInSearchMode = false
    private var isInSelectionMode = false

    private val stackChangeListener = FragmentStackListener(this::onFragmentStackChanged)

    private lateinit var navigation: FragmentNavigation

    fun setupWithNavigation(navigation: FragmentNavigation) {
        this.navigation = navigation
        onFragmentStackChanged(navigation.screensCount)
        navigation.addStackChangeListener(stackChangeListener)
    }

    fun release() {
        navigation.removeStackChangeListener(stackChangeListener)
    }

    fun isMenuAvailable(): Boolean {
        return !openedBottomSheet && inRoot && !isInSearchMode && !isInSelectionMode
    }

    fun onSearchModeChanged(isInSearchMode: Boolean) {
        this.isInSearchMode = isInSearchMode
    }

    fun onBottomSheetOpened(openedBottomSheet: Boolean) {
        this.openedBottomSheet = openedBottomSheet
    }

    fun onSelectionModeChanged(isInSelection: Boolean) {
        this.isInSelectionMode = isInSelection
    }

    private fun onFragmentStackChanged(stackSize: Int) {
        inRoot = stackSize <= 1
    }
}
