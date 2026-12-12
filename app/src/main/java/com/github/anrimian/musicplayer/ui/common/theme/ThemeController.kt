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
    private val accentSubject = BehaviorSubject.create<AccentState>()
    private val roundCoversSubject = BehaviorSubject.create<Boolean>()
    private val preferences = SharedPreferencesHelper(
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    )

    init {
        migrateLegacyTheme()
    }

    fun applyCurrentTheme(activity: Activity) {
        val appTheme = getCurrentUsedTheme()
        if (appTheme != themeSubject.value) {
            themeSubject.onNext(appTheme)
        }
        activity.theme.applyStyle(appTheme.themeResId, true)
        accentStyleRes(getAccentColor())?.let { activity.theme.applyStyle(it, true) }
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
        val currentTheme = getCurrentUsedTheme()
        processThemeChange(activity, currentTheme)
    }

    fun isCircleShapeEnabled() = preferences.getBoolean(CIRCLE_SHAPE, false)

    fun getCurrentTheme() = getCurrentUsedTheme()

    fun getPrimaryThemeColor() = ContextCompat.getColor(context, R.color.accent_blue)

    //region accent colour

    fun getAccentColor(): Int = preferences.getInt(ACCENT_COLOR, DEFAULT_ACCENT_COLOR)

    fun setAccentColor(activity: Activity, color: Int) {
        if (color == getAccentColor()) {
            return
        }
        preferences.putInt(ACCENT_COLOR, color)
        accentSubject.onNext(getAccentState())
        applyWindowColors(activity)
        activity.recreate()
    }

    fun isAccentEnabled(surface: AccentSurface): Boolean {
        return preferences.getBoolean(accentKey(surface), surface.isEnabledByDefault)
    }

    fun setAccentEnabled(activity: Activity, surface: AccentSurface, enabled: Boolean) {
        if (enabled == isAccentEnabled(surface)) {
            return
        }
        preferences.putBoolean(accentKey(surface), enabled)
        accentSubject.onNext(getAccentState())
        applyWindowColors(activity)
        activity.recreate()
    }

    fun getAccentState(): AccentState {
        return AccentState(
            color = getAccentColor(),
            surfaces = AccentSurface.values().associateWith { isAccentEnabled(it) }
        )
    }

    fun getAccentStateObservable(): Observable<AccentState> {
        return RxUtils.withDefaultValue(accentSubject) { getAccentState() }
    }

    /**
     * The status and navigation bars are plain window colours, so they follow the accent directly.
     */
    fun applyWindowColors(activity: Activity) {
        val accent = getAccentColor()
        if (isAccentEnabled(AccentSurface.STATUS_BAR)) {
            activity.window.statusBarColor = accent
        }
        if (isAccentEnabled(AccentSurface.NAVIGATION_BAR)) {
            activity.window.navigationBarColor = accent
        }
    }

    private fun accentKey(surface: AccentSurface) = "accent_${surface.name.lowercase()}"

    /**
     * The accent reaches the views that read `?attr/colorAccent` through a style, the same way the
     * old theme colour did. The four presets have a style; a custom colour cannot be a theme
     * attribute, so it stays on the surfaces drawn from code.
     */
    private fun accentStyleRes(color: Int): Int? = when (color) {
        0xFF03A9F5.toInt() -> R.style.AccentBlue
        0xFF009688.toInt() -> R.style.AccentTeal
        0xFFF57C00.toInt() -> R.style.AccentOrange
        0xFFE53935.toInt() -> R.style.AccentRed
        else -> null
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
