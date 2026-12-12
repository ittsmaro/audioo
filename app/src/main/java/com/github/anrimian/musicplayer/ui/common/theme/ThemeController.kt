package com.github.anrimian.musicplayer.ui.common.theme

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import androidx.core.content.ContextCompat
import com.github.anrimian.musicplayer.R
import com.github.anrimian.musicplayer.data.utils.preferences.SharedPreferencesHelper
import com.github.anrimian.musicplayer.domain.utils.rx.RxUtils
import com.github.anrimian.musicplayer.ui.utils.AndroidUtils
import com.github.anrimian.musicplayer.ui.utils.attrColor
import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.subjects.BehaviorSubject

class ThemeController(private val context: Context) {

    private val themeSubject = BehaviorSubject.create<AppTheme>()
    private val accentSubject = BehaviorSubject.create<Int>()
    private val roundCoversSubject = BehaviorSubject.create<Boolean>()
    private val preferences = SharedPreferencesHelper(
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    )

    init {
        migrateLegacyTheme()
        migrateAccentColor()
    }

    fun applyCurrentTheme(activity: Activity) {
        val appTheme = getCurrentUsedTheme()
        if (appTheme != themeSubject.value) {
            themeSubject.onNext(appTheme)
        }
        activity.theme.applyStyle(appTheme.themeResId, true)
        AccentMap.applyThemeOverlay(activity)
        activity.theme.applyStyle(currentShapeStyle(), true)
        updateTaskManager(activity)
    }

    fun applyCurrentSlidrTheme(activity: Activity) {
        applyCurrentTheme(activity)
        activity.theme.applyStyle(R.style.SlidrActivityTheme, true)
    }

    fun getThemeMode(): ThemeMode = when (preferences.getString(THEME_MODE, MODE_SYSTEM)) {
        MODE_LIGHT -> ThemeMode.LIGHT
        MODE_DARK -> ThemeMode.DARK
        else -> ThemeMode.SYSTEM
    }

    fun setThemeMode(activity: Activity, mode: ThemeMode) {
        val currentTheme = getCurrentUsedTheme()
        preferences.putString(THEME_MODE, mode.name.lowercase())
        val newTheme = getCurrentUsedTheme()
        if (newTheme != currentTheme) {
            processThemeChange(activity, newTheme)
        }
    }

    fun isFollowSystemEnabled(): Boolean = getThemeMode() == ThemeMode.SYSTEM

    fun setFollowSystemEnabled(activity: Activity, enabled: Boolean) {
        val mode = if (enabled) {
            ThemeMode.SYSTEM
        } else if (isSystemNightModeEnabled()) {
            ThemeMode.DARK
        } else {
            ThemeMode.LIGHT
        }
        setThemeMode(activity, mode)
    }

    fun setCircleShapeEnabled(activity: Activity, enabled: Boolean) {
        if (enabled == isCircleShapeEnabled()) {
            return
        }
        preferences.putBoolean(CIRCLE_SHAPE, enabled)
        roundCoversSubject.onNext(enabled)
        activity.recreate()
    }

    fun getDarkShade(): DarkShade = DarkShade.fromName(preferences.getString(DARK_SHADE, null))

    fun setDarkShade(activity: Activity, shade: DarkShade) {
        if (shade == getDarkShade()) {
            return
        }
        preferences.putString(DARK_SHADE, shade.name)
        processThemeChange(activity, getCurrentUsedTheme())
    }

    fun isCircleShapeEnabled() = preferences.getBoolean(CIRCLE_SHAPE, false)

    fun getCurrentTheme() = getCurrentUsedTheme()

    fun getPrimaryThemeColor() = ContextCompat.getColor(context, R.color.accent_blue)

    //region accent colour

    fun getAccentColor(): Int = preferences.getInt(
        ACCENT_COLOR,
        ContextCompat.getColor(context, R.color.token_accent_default)
    )

    /**
     * The picker used to allow any colour. A stored custom value becomes the nearest preset, so the
     * app never keeps a colour that has no theme overlay behind it.
     */
    private fun migrateAccentColor() {
        val stored = preferences.getInt(ACCENT_COLOR, 0)
        if (stored == 0) {
            return
        }
        val preset = AccentMap.nearestPreset(stored)
        if (preset != stored) {
            preferences.putInt(ACCENT_COLOR, preset)
        }
    }

    fun setAccentColor(activity: Activity, color: Int) {
        if (color == getAccentColor()) {
            return
        }
        preferences.putInt(ACCENT_COLOR, color)
        accentSubject.onNext(color)
        activity.recreate()
    }

    fun getAccentColorObservable(): Observable<Int> {
        return RxUtils.withDefaultValue(accentSubject) { getAccentColor() }
    }

    //endregion

    fun getAppThemeObservable(): Observable<AppTheme> = RxUtils.withDefaultValue(themeSubject) { getCurrentUsedTheme() }

    fun getRoundCoversObservable(): Observable<Boolean> = RxUtils.withDefaultValue(roundCoversSubject) { isCircleShapeEnabled() }

    private fun currentShapeStyle() = if (isCircleShapeEnabled()) R.style.RoundedCorners else R.style.RoundedRectangleCorners

    private fun processThemeChange(activity: Activity, appTheme: AppTheme) {
        activity.theme.applyStyle(appTheme.themeResId, true)
        activity.theme.applyStyle(currentShapeStyle(), true)
        updateTaskManager(activity)
        activity.recreate()
        themeSubject.onNext(appTheme)
    }

    private fun getCurrentUsedTheme(): AppTheme {
        return AppTheme.resolve(getThemeMode(), isSystemNightModeEnabled(), getDarkShade())
    }

    private fun isSystemNightModeEnabled(): Boolean {
        return (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                == Configuration.UI_MODE_NIGHT_YES)
    }

    private fun updateTaskManager(activity: Activity) {
        AndroidUtils.updateTaskManager(
            activity,
            R.string.app_name,
            activity.applicationInfo.icon,
            activity.attrColor(R.attr.colorPrimary)
        )
    }

    /**
     * The old build stored one of eighteen theme ids (0..17). Any of them becomes a mode, so an
     * existing install keeps a sensible look instead of crashing on an id that no longer exists.
     */
    private fun migrateLegacyTheme() {
        if (preferences.getString(THEME_MODE, null) != null) {
            return
        }
        val legacyId = preferences.getInt(LEGACY_THEME_ID, NO_LEGACY_THEME)
        val mode = when {
            legacyId == NO_LEGACY_THEME -> MODE_SYSTEM
            legacyId in LEGACY_DARK_THEME_IDS -> MODE_DARK
            else -> MODE_LIGHT
        }
        preferences.putString(THEME_MODE, mode)
    }

    private companion object {
        const val PREFERENCES_NAME = "theme_preferences"
        const val THEME_MODE = "theme_mode"
        const val LEGACY_THEME_ID = "theme_id"
        const val NO_LEGACY_THEME = Int.MIN_VALUE
        const val CIRCLE_SHAPE = "circle_shape"
        const val DARK_SHADE = "dark_shade"
        const val ACCENT_COLOR = "accent_color"
        const val DEFAULT_ACCENT_COLOR = 0xFF03A9F5.toInt()

        const val MODE_LIGHT = "light"
        const val MODE_DARK = "dark"
        const val MODE_SYSTEM = "system"

        val LEGACY_DARK_THEME_IDS = setOf(1, 4, 5, 7, 12, 13, 14, 15, 17)
    }
}
