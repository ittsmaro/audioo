package com.github.anrimian.musicplayer.ui.settings.themes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import com.github.anrimian.musicplayer.R
import com.github.anrimian.musicplayer.di.Components
import com.github.anrimian.musicplayer.ui.common.compose.AppTheme
import com.github.anrimian.musicplayer.ui.common.theme.ThemeController
import com.github.anrimian.musicplayer.ui.common.theme.ThemeMode
import com.github.anrimian.musicplayer.ui.common.toolbar.AdvancedToolbar
import com.github.anrimian.musicplayer.ui.utils.compose.components.swipe.SwipeToCloseReporter
import com.github.anrimian.musicplayer.ui.utils.fragments.navigation.FragmentNavigation
import com.github.anrimian.musicplayer.ui.utils.fragments.navigation.FragmentNavigationListener

class ThemeSettingsFragment : Fragment(), FragmentNavigationListener {

    private lateinit var themeController: ThemeController

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        themeController = Components.getAppComponent().themeController()
        val fn = FragmentNavigation.from(parentFragmentManager)
        val toolbar: AdvancedToolbar = requireActivity().findViewById(R.id.toolbar)

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                AppTheme {
                    ThemeSettingsScreen(
                        mode = themeController.getThemeMode(),
                        isCircleShape = themeController.isCircleShapeEnabled(),
                        onModeSelected = { mode -> onModeSelected(mode) },
                        onShapeClicked = {
                            themeController.setCircleShapeEnabled(
                                requireActivity(),
                                !themeController.isCircleShapeEnabled()
                            )
                        },
                        swipeToCloseReporter = SwipeToCloseReporter(fn, toolbar)
                    )
                }
            }
        }
    }

    override fun onFragmentResumed() {
        val toolbar: AdvancedToolbar = requireActivity().findViewById(R.id.toolbar)
        toolbar.setTitle(R.string.settings)
        toolbar.setSubtitle(R.string.theme)
        toolbar.setTitleClickListener(null)
    }

    private fun onModeSelected(mode: ThemeMode) {
        themeController.setThemeMode(requireActivity(), mode)
    }

}
