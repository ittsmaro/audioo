package com.github.anrimian.musicplayer.ui.common.theme

import android.app.Activity
import android.content.res.ColorStateList
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.annotation.ColorInt
import com.github.anrimian.musicplayer.R
import com.github.anrimian.musicplayer.di.Components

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
 *  2. [applyToViewTree] runs after a view tree inflates and tints the surface that is drawn in
 *     code and has to follow any accent, including a custom colour: the seek bar.
 *
 * Deliberately not here: the transport buttons (play/pause, previous, next) keep their own colour,
 * and the toolbar and system bars stay the mode surface.
 */
object AccentMap {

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
            if (view is SeekBar) {
                val tint = ColorStateList.valueOf(accent)
                view.progressTintList = tint
                view.thumbTintList = tint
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
}
