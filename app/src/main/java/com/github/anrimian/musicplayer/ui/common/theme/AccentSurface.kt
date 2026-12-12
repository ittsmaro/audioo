package com.github.anrimian.musicplayer.ui.common.theme

/**
 * The surfaces the accent colour is allowed to reach, one switch each in the theme screen.
 */
enum class AccentSurface(val isEnabledByDefault: Boolean) {
    TOOLBAR(true),
    STATUS_BAR(true),
    NAVIGATION_BAR(false),
    PLAY_CONTROLS(true),
    SELECTED_ITEM(true),
    SETTINGS_ICONS(false)
}

data class AccentState(
    val color: Int,
    val surfaces: Map<AccentSurface, Boolean>
) {
    fun isEnabled(surface: AccentSurface): Boolean = surfaces[surface] ?: surface.isEnabledByDefault
}
