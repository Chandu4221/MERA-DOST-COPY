package com.meradost.libs.videoLoader

import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import javax.inject.Inject

class ExoVideoLoaderImpl @Inject constructor(
    private val exoPlayer: ExoPlayer
) : VideoLoader {
    // TAG
    private val TAG = this::class.java.simpleName

    override fun loadVideo(videoUrl: String, playerView: PlayerView) {
        Log.d(TAG, "LOADING VIDEO:- $videoUrl")
        val mediaItem = MediaItem.fromUri(videoUrl)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
        playerView.player = exoPlayer
        Log.d(TAG, "Player attached")
    }

    override fun releasePlayer(playerView: PlayerView) {
        Log.d(TAG, "Player detached")
        playerView.player = null
        exoPlayer.release()
    }
}