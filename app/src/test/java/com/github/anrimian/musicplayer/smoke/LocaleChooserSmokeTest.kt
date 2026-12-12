package com.github.anrimian.musicplayer.smoke

import android.app.Activity
import androidx.recyclerview.widget.RecyclerView
import com.github.anrimian.musicplayer.R
import com.github.anrimian.musicplayer.ui.common.locale.showLocaleChooserDialog
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The language chooser is the only screen this branch rewrote, and CI cannot run an emulator
 * right now, so this boots it on the JVM and checks what it actually shows.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LocaleChooserSmokeTest {

    @Test
    fun showsFollowSystemAndTheOneShippedLanguage() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        val dialog = showLocaleChooserDialog(activity, "en") {}
        val list = dialog.findViewById<RecyclerView>(R.id.rvMenuItems)

        assertEquals(2, list.adapter?.itemCount)

        val titles = (0 until (list.adapter?.itemCount ?: 0)).map { index ->
            val holder = list.adapter!!.createViewHolder(list, 0)
            list.adapter!!.bindViewHolder(holder, index)
            (holder.itemView.findViewById<android.widget.TextView>(R.id.tvTitle)).text.toString()
        }
        assertEquals("Follow system language", titles[0])
        assertEquals("English ✓", titles[1])
        dialog.dismiss()
    }
}
