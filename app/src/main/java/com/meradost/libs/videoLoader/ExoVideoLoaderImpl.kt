package com.meradost.libs.videoLoader

import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.ui.PlayerView
import javax.inject.Inject

class ExoVideoLoaderImpl @Inject constructor() : VideoLoader {
    // TAG
    private val TAG = this::class.java.simpleName

    override fun loadVideo(mediaItem: MediaItem, playerView: PlayerView) {
        Log.d(TAG, "PLAYER_ATTACHED")

    }

    override fun releasePlayer(playerView: PlayerView) {
        Log.d(TAG, "RELEASING PLAYER")
    }
}