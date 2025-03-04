package com.meradost.libs.exoPlayerManager

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

object ExoPlayerManager {
    private lateinit var exoPlayer: ExoPlayer
    private var isInitialized = false

    // Initialize the ExoPlayer with a Context (call this once, e.g., in Application or first use)
    fun initialize(context: Context) {
        if (!isInitialized) {
            exoPlayer = ExoPlayer.Builder(context).build().apply {
                repeatMode = Player.REPEAT_MODE_ONE
            }
            isInitialized = true
        }
    }

    // Ensure the player is initialized before use
    private fun ensureInitialized() {
        if (!isInitialized) {
            throw IllegalStateException("ExoPlayerManager must be initialized with a Context first!")
        }
    }

    // Get the ExoPlayer instance
    fun getPlayer(): ExoPlayer {
        ensureInitialized()
        return exoPlayer
    }

    fun setMediaItem(mediaItem: MediaItem) {
        ensureInitialized()
        with(exoPlayer) {
            if (currentMediaItem != mediaItem) {
                setMediaItem(mediaItem)
                prepare()
            }
        }
    }

    fun clearMediaItems() {
        ensureInitialized()
        exoPlayer.clearMediaItems()
    }

    // Play a video at a given URL
    fun play() {
        ensureInitialized()
        exoPlayer.playWhenReady = true
    }

    // Pause the current video
    fun pause() {
        ensureInitialized()
        exoPlayer.playWhenReady = false
    }

    // Stop and clear the current video
    fun stop() {
        ensureInitialized()
        exoPlayer.stop()
        exoPlayer.clearMediaItems()
    }

    // Release the ExoPlayer
    fun release() {
        ensureInitialized()
        exoPlayer.release()
        isInitialized = false // Reset so it can be reinitialized if needed
    }
}