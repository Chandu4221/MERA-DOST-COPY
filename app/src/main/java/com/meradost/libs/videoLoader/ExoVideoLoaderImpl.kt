package com.meradost.libs.videoLoader

import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import javax.inject.Inject

class ExoVideoLoaderImpl @Inject constructor() : VideoLoader {
    override fun loadVideo(videoUrl: String, playerView: PlayerView) {
        val player = ExoPlayer.Builder(playerView.context).build()
        val mediaItem = MediaItem.fromUri(videoUrl)
        player.setMediaItem(mediaItem)
        playerView.player = player
        player.prepare()
        player.play()
    }

    override fun releasePlayer(playerView: PlayerView) {
        playerView.player?.release()
    }
}