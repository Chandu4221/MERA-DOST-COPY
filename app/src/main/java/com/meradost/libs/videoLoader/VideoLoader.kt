package com.meradost.libs.videoLoader

import androidx.media3.ui.PlayerView

interface VideoLoader {
    /**
     * Loads a video from the given URL into the specified PlayerView.
     *
     * @param videoUrl - URL of the video to load
     * @param playerView - PlayerView to load the video into
     */
    fun loadVideo(videoUrl: String, playerView: PlayerView)
    fun releasePlayer(playerView: PlayerView)
}