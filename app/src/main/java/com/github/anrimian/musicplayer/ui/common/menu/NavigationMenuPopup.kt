package com.github.anrimian.musicplayer.ui.common.menu

import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import com.github.anrimian.musicplayer.R
import com.github.anrimian.musicplayer.di.Components
import com.github.anrimian.musicplayer.domain.models.Screens
import com.github.anrimian.musicplayer.ui.common.theme.AccentSurface
import com.github.anrimian.musicplayer.ui.utils.attrColor
import com.github.anrimian.musicplayer.ui.utils.getDimensionPixelSize

/**
 * The menu behind the toolbar's menu button. It replaces the navigation drawer: same four
 * destinations, opened under the button, sized like the overflow menu.
 */
object NavigationMenuPopup {

    private class Entry(
        val screenId: Int,
        @StringRes val titleRes: Int,
        @DrawableRes val iconRes: Int
    )

    private val entries = listOf(
        Entry(Screens.LIBRARY, R.string.library, R.drawable.ic_library_music),
        Entry(Screens.PLAY_LISTS, R.string.play_lists, R.drawable.ic_playlist_play),
        Entry(Screens.SETTINGS, R.string.settings, R.drawable.ic_settings),
        Entry(Screens.ABOUT, R.string.about_app, R.drawable.ic_info)
    )

    fun show(
        anchorView: View,
        selectedScreenId: Int,
        onSelected: (Int) -> Unit
    ): PopupWindow? {
        val context = anchorView.context
        val container = LayoutInflater.from(context)
            .inflate(R.layout.popup_navigation_menu, null) as LinearLayout

        val accentState = Components.getAppComponent().themeController().getAccentState()
        val accent = if (accentState.isEnabled(AccentSurface.SELECTED_ITEM)) accentState.color
            else context.attrColor(R.attr.colorAccent)
        val textColor = context.attrColor(android.R.attr.textColorPrimary)

        entries.forEach { entry ->
            val row = LayoutInflater.from(context)
                .inflate(R.layout.item_navigation_menu, container, false)
            val icon = row.findViewById<ImageView>(R.id.ivMenuIcon)
            val title = row.findViewById<TextView>(R.id.tvMenuTitle)

            icon.setImageResource(entry.iconRes)
            title.setText(entry.titleRes)

            val isSelected = entry.screenId == selectedScreenId
            val color = if (isSelected) accent else textColor
            icon.setColorFilter(color)
            title.setTextColor(color)

            row.setOnClickListener {
                onSelected(entry.screenId)
                dismissCurrent()
            }
            container.addView(row)
        }

        val popup = AppPopupWindow.showPopupWindow(
            anchorView = anchorView,
            popupView = container,
            screenMargin = context.getDimensionPixelSize(R.dimen.popup_screen_margin),
            anchorGravity = Gravity.BOTTOM or Gravity.START,
            gravity = Gravity.TOP or Gravity.START
        )
        currentPopup = popup
        return popup
    }

    private var currentPopup: PopupWindow? = null

    fun dismissCurrent() {
        currentPopup?.dismiss()
        currentPopup = null
    }
}
