package com.github.anrimian.musicplayer.ui.common.theme

import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.SeekBar
import androidx.annotation.ColorInt
import com.github.anrimian.musicplayer.R
import com.github.anrimian.musicplayer.di.Components
import com.github.anrimian.musicplayer.ui.utils.attrColor

/**
 * The one place that owns the accent: what it applies to, and how.
 *
 * The accent plays the part the theme colour played in 1.0.3, and it does it with two mechanisms so
 * the scope lives here instead of at scattered call sites:
 *
 *  1. [accentStyleRes] gives the four presets a theme overlay. Every view that reads
 *     `?attr/colorAccent` then follows the accent exactly as it followed the theme colour before:
 *     list play buttons, folder circles, dialog and text buttons, sliders, switches, snackbar
 *     indicators, the time field underline and the placeholder artwork.
 *  2. [applyToViewTree] runs after a view tree inflates and tints the surfaces that are drawn in
 *     code, so they follow any accent, including a custom colour: the seek bar, and the selected
 *     state of the shuffle and repeat toggles.
 *
 * Deliberately not here: the transport buttons (play/pause, previous, next) keep their own colour,
 * and the toolbar and system bars stay the mode surface.
 */
object AccentMap {

    private val selectableToggleIds = setOf(R.id.btnRandomMode, R.id.btnRepeatMode)

    /** The theme overlay for the presets. A custom colour has no style, see [applyToViewTree]. */
    fun accentStyleRes(@ColorInt color: Int): Int? = when (color) {
        0xFF03A9F5.toInt() -> R.style.AccentBlue
        0xFF009688.toInt() -> R.style.AccentTeal
        0xFFF57C00.toInt() -> R.style.AccentOrange
        0xFFE53935.toInt() -> R.style.AccentRed
        else -> null
    }

    /** The accent to draw with, for the few views that are built in code. */
    fun accentColor(): Int = Components.getAppComponent().themeController().getAccentColor()

    /** Applies the overlay for the current accent, before the activity inflates anything. */
    fun applyThemeOverlay(activity: Activity) {
        val accent = Components.getAppComponent().themeController().getAccentColor()
        accentStyleRes(accent)?.let { activity.theme.applyStyle(it, true) }
    }

    /** Applies the code-drawn part of the accent to a tree that just inflated. */
    fun applyToViewTree(root: View) {
        applyToViewTree(root, accentColor())
    }

    fun applyToViewTree(root: View, @ColorInt accent: Int) {
        walk(root) { view ->
            when {
                view.id in selectableToggleIds && view is ImageView -> {
                    view.imageTintList = toggleColors(view.context, accent)
                }
                view is SeekBar -> {
                    val tint = ColorStateList.valueOf(accent)
                    view.progressTintList = tint
                    view.thumbTintList = tint
                }
            }
        }
    }

    private fun walk(view: View, action: (View) -> Unit) {
        action(view)
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                walk(view.getChildAt(index), action)
            }
        }
    }

    /** Selected toggles take the accent, unselected ones the quiet control colour. */
    private fun toggleColors(context: Context, @ColorInt accent: Int): ColorStateList {
        return ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_selected), intArrayOf()),
            intArrayOf(accent, context.attrColor(android.R.attr.textColorSecondary))
        )
    }
}
