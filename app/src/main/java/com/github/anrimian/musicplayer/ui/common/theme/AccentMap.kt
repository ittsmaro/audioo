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

    /** The four accent presets, in the order the theme screen shows them. */
    val presets = listOf(
        0xFF03A9F5.toInt(),
        0xFF009688.toInt(),
        0xFFF57C00.toInt(),
        0xFFE53935.toInt()
    )

    private val presetStyles = mapOf(
        presets[0] to R.style.AccentBlue,
        presets[1] to R.style.AccentTeal,
        presets[2] to R.style.AccentOrange,
        presets[3] to R.style.AccentRed
    )

    /** The theme overlay for a preset. */
    fun accentStyleRes(@ColorInt color: Int): Int? = presetStyles[color]

    /** The closest preset to a colour, for values stored before the picker was removed. */
    fun nearestPreset(@ColorInt color: Int): Int {
        return presets.minByOrNull { distance(it, color) } ?: presets[0]
    }

    private fun distance(first: Int, second: Int): Int {
        val dr = ((first shr 16) and 0xFF) - ((second shr 16) and 0xFF)
        val dg = ((first shr 8) and 0xFF) - ((second shr 8) and 0xFF)
        val db = (first and 0xFF) - (second and 0xFF)
        return dr * dr + dg * dg + db * db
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
