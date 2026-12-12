package com.github.anrimian.musicplayer.ui.common.locale

import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.view.LayoutInflater
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.anrimian.musicplayer.R
import com.github.anrimian.musicplayer.databinding.DialogMenuBinding
import com.github.anrimian.musicplayer.ui.utils.dialogs.menu.MenuAdapter
import com.github.anrimian.musicplayer.ui.utils.views.menu.SimpleMenuBuilder
import java.util.Locale

private const val FOLLOW_SYSTEM_LANGUAGE_ID = -1

/**
 * Languages the app ships strings for. The list is explicit on purpose: reading it out of
 * assets.locales and comparing a single string against the default one silently dropped every
 * language whose translation matched, and on API 33+ the chooser was replaced by the system
 * per-app screen where the app could not set a language at all.
 */
private val APP_LANGUAGES = listOf("en", "ar", "es", "fr")

fun showLocaleChooserDialog(
    context: Context,
    currentLocaleCode: String?,
    onCompleteListener: (Locale?) -> Unit
): Dialog {
    val binding = DialogMenuBinding.inflate(LayoutInflater.from(context))
    val view = binding.root

    binding.rvMenuItems.layoutManager = LinearLayoutManager(context)

    val menuBuilder = SimpleMenuBuilder(context)
    menuBuilder.add(FOLLOW_SYSTEM_LANGUAGE_ID, context.getString(R.string.follow_system_language))
    val locales = APP_LANGUAGES.map { Locale.forLanguageTag(it) }
    locales.forEachIndexed { index, locale ->
        val nativeName = locale.getDisplayLanguage(locale).replaceFirstChar { it.uppercase() }
        val title = if (locale.toLanguageTag() == currentLocaleCode) "$nativeName ✓" else nativeName
        menuBuilder.add(index, title)
    }

    val dialog = AlertDialog.Builder(context)
        .setTitle(R.string.language)
        .setView(view)
        .setNegativeButton(R.string.close) { _, _ -> }
        .show()

    val menuAdapter = MenuAdapter(menuBuilder.items, R.layout.item_dialog_menu) { menuItem ->
        val itemId = menuItem.itemId
        val locale = if (itemId == FOLLOW_SYSTEM_LANGUAGE_ID) {
            null
        } else {
            locales[menuItem.itemId]
        }
        onCompleteListener(locale)
        dialog.dismiss()
    }
    binding.rvMenuItems.adapter = menuAdapter
    return dialog
}
