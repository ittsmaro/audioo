package com.github.anrimian.musicplayer.ui.common.theme

/**
 * The surfaces the accent colour is allowed to reach, one switch each in the theme screen.
 */
enum class AccentSurface(val isEnabledByDefault: Boolean) {
    TOOLBAR(false),
    STATUS_BAR(false),
    NAVIGATION_BAR(false),
    PLAY_CONTROLS(true),
    SELECTED_ITEM(true),
    SETTINGS_ICONS(true)
}

data class AccentState(
    val color: Int,
    val surfaces: Map<AccentSurface, Boolean>
) {
    fun isEnabled(surface: AccentSurface): Boolean = surfaces[surface] ?: surface.isEnabledByDefault
}
