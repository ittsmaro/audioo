package com.github.anrimian.musicplayer.ui.settings.themes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import com.github.anrimian.musicplayer.R
import com.github.anrimian.musicplayer.di.Components
import com.github.anrimian.musicplayer.ui.common.compose.AppTheme
import com.github.anrimian.musicplayer.ui.common.compose.components.AppScaffold
import com.github.anrimian.musicplayer.ui.common.theme.DarkShade
import com.github.anrimian.musicplayer.ui.common.theme.ThemeController
import com.github.anrimian.musicplayer.ui.common.theme.ThemeMode
import com.github.anrimian.musicplayer.ui.common.toolbar.AdvancedToolbar
import com.github.anrimian.musicplayer.ui.utils.fragments.navigation.FragmentNavigationListener

class ThemeSettingsFragment : Fragment(), FragmentNavigationListener {

    private lateinit var themeController: ThemeController

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        themeController = Components.getAppComponent().themeController()

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                AppTheme {
                    var mode by remember { mutableStateOf(themeController.getThemeMode()) }
                    var isCircleShape by remember { mutableStateOf(themeController.isCircleShapeEnabled()) }
                    var accentState by remember { mutableStateOf(themeController.getAccentState()) }
                    var darkShade by remember { mutableStateOf(themeController.getDarkShade()) }

                    AppScaffold { innerPadding ->
                    ThemeScreen(
                        modifier = Modifier.padding(innerPadding),
                        mode = mode,
                        followSystem = mode == ThemeMode.SYSTEM,
                        isCircleShape = isCircleShape,
                        darkShade = darkShade,
                        accentState = accentState,
                        onModeSelected = { newMode ->
                            mode = newMode
                            themeController.setThemeMode(requireActivity(), newMode)
                        },
                        onFollowSystemChanged = { enabled ->
                            themeController.setFollowSystemEnabled(requireActivity(), enabled)
                            mode = themeController.getThemeMode()
                        },
                        onCircleShapeChanged = { enabled ->
                            isCircleShape = enabled
                            themeController.setCircleShapeEnabled(requireActivity(), enabled)
                        },
                        onDarkShadeSelected = { shade ->
                            themeController.setDarkShade(requireActivity(), shade)
                            darkShade = themeController.getDarkShade()
                        },
                        onAccentSelected = { color ->
                            themeController.setAccentColor(requireActivity(), color)
                            accentState = themeController.getAccentState()
                        },
                        onAccentSurfaceChanged = { surface, enabled ->
                            themeController.setAccentEnabled(requireActivity(), surface, enabled)
                            accentState = themeController.getAccentState()
                        }
                    )
                    }
                }
            }
        }
    }

    override fun onFragmentResumed() {
        val toolbar = requireActivity().findViewById<AdvancedToolbar>(R.id.toolbar)
        toolbar.setTitle(R.string.settings)
        toolbar.setSubtitle(R.string.theme)
        toolbar.setTitleClickListener(null)
    }
}
