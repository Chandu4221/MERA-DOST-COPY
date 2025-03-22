package com.meradost.libs.exoPlayerManager

import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

interface ExoPlayerWrapper {
    var player: ExoPlayer // The underlying ExoPlayer instance
    var muteStateListener: ((Boolean) -> Unit)? // Listener for mute state changes

    // Mute-related methods
    var volume: Float // To control and query mute state (0f = muted, 1f = unmuted)
    val isMuted: Boolean // Convenience property for mute state

    // Playback control methods used by ExoPlayerManager
    fun setMediaItem(mediaItem: MediaItem)
    fun prepare()
    fun stop()
    fun clearMediaItems()
    fun seekTo(positionMs: Long)
    fun release()

    // Playback state properties
    val isPlaying: Boolean
    var playWhenReady: Boolean
    var repeatMode: Int
}