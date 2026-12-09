package com.github.anrimian.musicplayer.ui.common.theme

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.os.Build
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
    private val roundCoversSubject = BehaviorSubject.create<Boolean>()
    private val preferences = SharedPreferencesHelper(
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    )

    fun applyCurrentTheme(activity: Activity) {
        val appTheme = getCurrentUsedTheme()
        if (appTheme != themeSubject.value) {
            themeSubject.onNext(appTheme)
        }
        activity.theme.applyStyle(appTheme.themeResId, true)
        activity.theme.applyStyle(currentShapeStyle(), true)
        updateTaskManager(activity)
    }

    fun applyCurrentSlidrTheme(activity: Activity) {
        applyCurrentTheme(activity)
        activity.theme.applyStyle(R.style.SlidrActivityTheme, true)
    }

    fun getThemeMode(): ThemeMode {
        val ordinal = preferences.getInt(THEME_MODE, ThemeMode.AUTO.ordinal)
        return ThemeMode.values().getOrElse(ordinal) { ThemeMode.AUTO }
    }

    fun setThemeMode(activity: Activity, mode: ThemeMode) {
        if (mode == getThemeMode()) {
            return
        }
        preferences.putInt(THEME_MODE, mode.ordinal)
        processThemeChange(activity, getCurrentUsedTheme())
    }

    fun setCircleShapeEnabled(activity: Activity, enabled: Boolean) {
        if (enabled == isCircleShapeEnabled()) {
            return
        }
        preferences.putBoolean(CIRCLE_SHAPE, enabled)
        roundCoversSubject.onNext(enabled)
        activity.recreate()
    }

    fun isCircleShapeEnabled() = preferences.getBoolean(CIRCLE_SHAPE, false)

    fun getCurrentTheme(): AppTheme = getCurrentUsedTheme()

    fun getPrimaryThemeColor() = ContextCompat.getColor(context, getCurrentUsedTheme().backgroundColorId)

    fun getAppThemeObservable(): Observable<AppTheme> = RxUtils.withDefaultValue(themeSubject) { getCurrentUsedTheme() }

    fun getRoundCoversObservable(): Observable<Boolean> = RxUtils.withDefaultValue(roundCoversSubject) { isCircleShapeEnabled() }

    private fun currentShapeStyle() = if (isCircleShapeEnabled()) R.style.RoundedCorners else R.style.RoundedRectangleCorners

    private fun processThemeChange(activity: Activity, appTheme: AppTheme) {
        activity.theme.applyStyle(appTheme.themeResId, true)
        updateTaskManager(activity)
        activity.recreate()
        themeSubject.onNext(appTheme)
    }

    private fun getCurrentUsedTheme(): AppTheme = when (getThemeMode()) {
        ThemeMode.LIGHT -> AppTheme.LIGHT
        ThemeMode.DARK -> AppTheme.DARK
        ThemeMode.AUTO -> if (isSystemNightModeEnabled()) AppTheme.DARK else AppTheme.LIGHT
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

    private companion object {
        const val PREFERENCES_NAME = "theme_preferences"
        const val THEME_MODE = "theme_mode"
        const val CIRCLE_SHAPE = "circle_shape"
    }
}
