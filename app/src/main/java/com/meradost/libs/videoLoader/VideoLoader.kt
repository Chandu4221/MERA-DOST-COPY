package com.meradost.libs.videoLoader

import android.provider.MediaStore.Audio.Media
import androidx.media3.common.MediaItem
import androidx.media3.ui.PlayerView

interface VideoLoader {
    /**
     * Loads a video from the given URL into the specified PlayerView.
     *
     * @param mediaItem - mediaItem of the video to load
     * @param playerView - PlayerView to load the video into
     */
    fun loadVideo(mediaItem: MediaItem, playerView: PlayerView)
    fun releasePlayer(playerView: PlayerView)
}