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

    private var isOpened = false
    private var isUserSeeking = false
    private var duration: Long = 0

    init {
        binding.btnNowPlayPause.setOnClickListener { callbacks.onPlayPauseClicked() }
        binding.btnNowNext.setOnClickListener { callbacks.onNextClicked() }
        binding.btnNowPrevious.setOnClickListener { callbacks.onPreviousClicked() }
        binding.btnNowLyrics.setOnClickListener { callbacks.onLyricsClicked() }
        binding.btnNowQueue.setOnClickListener { callbacks.onQueueClicked() }

        binding.sbNowProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (!fromUser || duration <= 0) return
                binding.tvNowElapsed.text = formatTime(duration * progress / seekBar.max)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {
                isUserSeeking = true
            }

            override fun onStopTrackingTouch(seekBar: SeekBar) {
                isUserSeeking = false
                callbacks.onSeekTo(seekBar.progress)
            }
        })

        binding.sbNowVolume.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser) callbacks.onVolumeChanged(progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) = Unit

            override fun onStopTrackingTouch(seekBar: SeekBar) = Unit
        })
    }

    fun isOpened(): Boolean = isOpened

    fun showPage(index: Int) {
        if (binding.vpNowPages.adapter != null) {
            binding.vpNowPages.setCurrentItem(index, true)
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
        binding.ivNowCover.setImageBitmap(bitmap)
        binding.vNowBackdrop.setArtwork(bitmap, topColor, bottomColor)
    }

    fun setCompositionInfo(title: CharSequence?, artist: CharSequence?) {
        binding.tvNowTitle.text = title
        binding.tvNowArtist.text = artist
    }

    fun setPlayState(isPlaying: Boolean) {
        binding.btnNowPlayPause.setImageResource(
            if (isPlaying) R.drawable.ic_now_pause else R.drawable.ic_now_play
        )
    }

    fun setPlaybackPosition(position: Long, compositionDuration: Long) {
        duration = compositionDuration
        if (isUserSeeking) return
        if (compositionDuration <= 0) {
            binding.sbNowProgress.progress = 0
            binding.tvNowElapsed.text = formatTime(0)
            binding.tvNowDuration.text = formatTime(0)
            return
        }
        val percent = (position * PERCENT / compositionDuration).toInt().coerceIn(0, PERCENT)
        binding.sbNowProgress.progress = percent
        binding.tvNowElapsed.text = formatTime(position)
        binding.tvNowDuration.text = formatTime(compositionDuration)
    }

    fun setVolume(percent: Int) {
        if (!binding.sbNowVolume.isPressed) {
            binding.sbNowVolume.progress = percent.coerceIn(0, PERCENT)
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
