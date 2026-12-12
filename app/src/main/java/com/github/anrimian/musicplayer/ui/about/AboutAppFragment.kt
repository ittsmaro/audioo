package com.github.anrimian.musicplayer.ui.about

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.github.anrimian.musicplayer.R
import com.github.anrimian.musicplayer.databinding.FragmentAboutBinding
import com.github.anrimian.musicplayer.di.Components
import com.github.anrimian.musicplayer.ui.common.toolbar.AdvancedToolbar
import com.github.anrimian.musicplayer.ui.utils.ViewUtils
import com.github.anrimian.musicplayer.ui.utils.applyBottomInsets
import com.github.anrimian.musicplayer.ui.utils.fragments.navigation.FragmentNavigationListener
import com.github.anrimian.musicplayer.ui.utils.getAppInfo
import com.github.anrimian.musicplayer.ui.utils.slidr.SlidrPanel
import com.github.anrimian.musicplayer.utils.logger.FileLog

/**
 * About: what the app is, what it does not do, and where it comes from. The licence is bundled as
 * `res/raw/gpl_3_0.txt` so it opens offline and always shows the exact text that ships.
 */
class AboutAppFragment : Fragment(), FragmentNavigationListener {

    private lateinit var binding: FragmentAboutBinding

    private lateinit var fileLog: FileLog

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentAboutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val toolbar: AdvancedToolbar = requireActivity().findViewById(R.id.toolbar)

        binding.nsvContainer.applyBottomInsets()

        val appComponent = Components.getAppComponent()
        fileLog = appComponent.fileLog()
        val appLogger = appComponent.appLogger()
        val loggerRepository = appComponent.loggerRepository()

        val appInfo = requireContext().getAppInfo()
        binding.tvAboutVersion.text = getString(
            R.string.about_version_template,
            appInfo.versionName,
            appInfo.versionCode
        )

        binding.btnAboutSource.setOnClickListener { openLink(getString(R.string.about_source_code_url)) }
        binding.btnAboutLicence.setOnClickListener { showLicence() }

        val isLogExists = fileLog.isFileExists
        setLogActionsVisibility(isLogExists)
        if (isLogExists) {
            binding.tvLogInfo.text = getString(
                R.string.log_info_text,
                fileLog.fileSize / 1024
            )
        }

        binding.btnDelete.setOnClickListener { deleteLogFile() }
        binding.btnView.setOnClickListener { appLogger.startViewLogScreen(requireActivity()) }
        binding.btnSend.setOnClickListener { appLogger.startSendLogScreen(requireActivity()) }

        binding.cbShowReportDialogOnStart.isChecked = loggerRepository.isReportDialogOnStartEnabled()
        ViewUtils.onCheckChanged(binding.cbShowReportDialogOnStart, loggerRepository::showReportDialogOnStart)

        SlidrPanel.simpleSwipeBack(binding.nsvContainer, this, toolbar::setNavigationButtonProgress)
    }

    override fun onFragmentResumed() {
        requireActivity().findViewById<AdvancedToolbar>(R.id.toolbar).setup {
            setTitle(R.string.app_name)
            val appInfo = requireContext().getAppInfo()
            setSubtitle(getString(
                R.string.version_template,
                appInfo.versionName,
                appInfo.versionCode
            ))
        }
    }

    private fun openLink(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), R.string.no_app_to_open_link, Toast.LENGTH_SHORT).show()
        }
    }

    private fun showLicence() {
        val licence = runCatching {
            requireContext().resources.openRawResource(R.raw.gpl_3_0)
                .bufferedReader()
                .use { it.readText() }
        }.getOrNull() ?: return
        val padding = resources.getDimensionPixelSize(R.dimen.content_horizontal_margin)
        val content = TextView(requireContext()).apply {
            text = licence
            textSize = 12f
            setPadding(padding, padding, padding, padding)
            setTextIsSelectable(true)
        }
        val container = ScrollView(requireContext()).apply { addView(content) }
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.about_licence)
            .setView(container)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun deleteLogFile() {
        fileLog.deleteLogFile()
        setLogActionsVisibility(false)
        Toast.makeText(requireContext(), R.string.log_file_deleted, Toast.LENGTH_SHORT).show()
    }

    private fun setLogActionsVisibility(isLogExists: Boolean) {
        val logActionsVisibility = if (isLogExists) View.VISIBLE else View.GONE
        binding.btnView.visibility = logActionsVisibility
        binding.btnSend.visibility = logActionsVisibility
        binding.btnDelete.visibility = logActionsVisibility
        binding.tvLogInfo.visibility = logActionsVisibility
        binding.dividerLog.visibility = logActionsVisibility
    }

}
