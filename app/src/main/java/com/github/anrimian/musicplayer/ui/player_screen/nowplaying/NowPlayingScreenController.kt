package com.github.anrimian.musicplayer.ui.player_screen.nowplaying

import android.graphics.Bitmap
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.SeekBar
import com.github.anrimian.musicplayer.R
import com.github.anrimian.musicplayer.databinding.PartialNowPlayingBinding

/**
 * Drives the full screen now playing screen that lives over the player content.
 * All playback state arrives from the player presenter; this class only renders it
 * and reports taps back.
 */
class NowPlayingScreenController(
    private val binding: PartialNowPlayingBinding,
    private val callbacks: Callbacks,
) {

    interface Callbacks {
        fun onPlayPauseClicked()
        fun onNextClicked()
        fun onPreviousClicked()
        fun onSeekTo(percent: Int)
        fun onVolumeChanged(percent: Int)
        fun onLyricsClicked()
        fun onQueueClicked()
        fun onCloseClicked()
    }

    private val root: View = binding.root
    private val main = binding.nowPlayingMain

    private var isOpened = false
    private var isUserSeeking = false
    private var duration: Long = 0

    init {
        main.btnNowPlayPause.setOnClickListener { callbacks.onPlayPauseClicked() }
        main.btnNowNext.setOnClickListener { callbacks.onNextClicked() }
        main.btnNowPrevious.setOnClickListener { callbacks.onPreviousClicked() }
        binding.btnNowLyrics.setOnClickListener { callbacks.onLyricsClicked() }
        binding.btnNowQueue.setOnClickListener { callbacks.onQueueClicked() }

        main.sbNowProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (!fromUser || duration <= 0) return
                main.tvNowElapsed.text = formatTime(duration * progress / seekBar.max)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {
                isUserSeeking = true
            }

            override fun onStopTrackingTouch(seekBar: SeekBar) {
                isUserSeeking = false
                callbacks.onSeekTo(seekBar.progress)
            }
        })

        main.sbNowVolume.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser) callbacks.onVolumeChanged(progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) = Unit

            override fun onStopTrackingTouch(seekBar: SeekBar) = Unit
        })
    }

    fun isOpened(): Boolean = isOpened

    /** Switches between the artwork page and the lyrics or queue pages. */
    fun showPage(index: Int) {
        if (binding.vpNowPages.adapter == null) return
        val showPages = index > 0
        binding.vpNowPages.visibility = if (showPages) View.VISIBLE else View.GONE
        binding.nowPlayingMain.root.visibility = if (showPages) View.GONE else View.VISIBLE
        if (showPages) {
            binding.vpNowPages.setCurrentItem(index - 1, true)
        }
    }

    fun open() {
        if (isOpened) return
        isOpened = true
        root.visibility = View.VISIBLE
        root.alpha = 0f
        root.translationY = root.resources.displayMetrics.density * 28f
        root.scaleY = 0.96f
        root.animate()
            .alpha(1f)
            .translationY(0f)
            .scaleY(1f)
            .setDuration(OPEN_DURATION)
            .setInterpolator(DecelerateInterpolator(1.6f))
            .start()
    }

    fun close() {
        if (!isOpened) return
        isOpened = false
        root.animate()
            .alpha(0f)
            .translationY(root.resources.displayMetrics.density * 28f)
            .scaleY(0.96f)
            .setDuration(CLOSE_DURATION)
            .setInterpolator(DecelerateInterpolator(1.6f))
            .withEndAction {
                if (!isOpened) root.visibility = View.GONE
            }
            .start()
    }

    fun setArtwork(bitmap: Bitmap?, topColor: Int, bottomColor: Int) {
        main.ivNowCover.setImageBitmap(bitmap)
        binding.vNowBackdrop.setArtwork(bitmap, topColor, bottomColor)
    }

    fun setCompositionInfo(title: CharSequence?, artist: CharSequence?) {
        main.tvNowTitle.text = title
        main.tvNowArtist.text = artist
    }

    fun setPlayState(isPlaying: Boolean) {
        main.btnNowPlayPause.setImageResource(
            if (isPlaying) R.drawable.ic_now_pause else R.drawable.ic_now_play
        )
    }

    fun setPlaybackPosition(position: Long, compositionDuration: Long) {
        duration = compositionDuration
        if (isUserSeeking) return
        if (compositionDuration <= 0) {
            main.sbNowProgress.progress = 0
            main.tvNowElapsed.text = formatTime(0)
            main.tvNowDuration.text = formatTime(0)
            return
        }
        val percent = (position * PERCENT / compositionDuration).toInt().coerceIn(0, PERCENT)
        main.sbNowProgress.progress = percent
        main.tvNowElapsed.text = formatTime(position)
        main.tvNowDuration.text = formatTime(compositionDuration)
    }

    fun setVolume(percent: Int) {
        if (!main.sbNowVolume.isPressed) {
            main.sbNowVolume.progress = percent.coerceIn(0, PERCENT)
        }
    }

    private fun formatTime(millis: Long): String {
        val totalSeconds = (millis / 1000).coerceAtLeast(0)
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return if (minutes >= 60) {
            val hours = minutes / 60
            String.format("%d:%02d:%02d", hours, minutes % 60, seconds)
        } else {
            String.format("%d:%02d", minutes, seconds)
        }
    }

    private companion object {
        private const val PERCENT = 100
        private const val OPEN_DURATION = 320L
        private const val CLOSE_DURATION = 240L
    }
}
