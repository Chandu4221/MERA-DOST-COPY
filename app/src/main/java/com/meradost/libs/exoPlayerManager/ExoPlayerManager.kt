package com.meradost.libs.exoPlayerManager

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

class ExoPlayerManager<T>(
    private val context: Context,
    private val poolSize: Int = 3,
    private val maxPoolSize: Int = 5
) {
    private val availablePlayers = ArrayDeque<ExoPlayerWrapper>(poolSize)
    val assignedPlayers = HashMap<T, ExoPlayerWrapper>()
    private var isReleased = false

    private var areAllPlayersMuted = false

    private val availablePlayerCount: Int
        get() = availablePlayers.size

    private val totalActivePlayers: Int
        get() = assignedPlayers.size + availablePlayers.size

    private val totalPlayers: Int
        get() = assignedPlayers.size + availablePlayers.size + if (isReleased) 0 else 1

    init {
        require(poolSize > 0) { "Pool size must be greater than 0" }
        require(maxPoolSize >= poolSize) { "Max pool size must be >= initial pool size" }
        repeat(poolSize) {
            availablePlayers.add(createNewPlayer())
        }
    }

    // Note: This is a global listener for the manager, not per-player
    fun setPlayerMuteStateListener(id: T, listener: (Boolean) -> Unit) {
        assignedPlayers[id]?.muteStateListener = listener
        assignedPlayers[id]?.muteStateListener?.invoke(assignedPlayers[id]?.isMuted ?: false)
    }

    fun isPlayerMuted(id: T): Boolean = assignedPlayers[id]?.isMuted ?: false

    fun areAllPlayersMuted(): Boolean = areAllPlayersMuted

    @Synchronized
    fun pool(id: T, mediaItem: MediaItem): ExoPlayer {
        if (isReleased) throw IllegalStateException("Pool is released")
        assignedPlayers[id]?.let { return it.player }

        val playerWrapper = getReusablePlayer() ?: acquireNewPlayer()
        assignedPlayers[id] = playerWrapper

        playerWrapper.apply {
            setMediaItem(mediaItem)
            prepare()
            playWhenReady = false
        }
        return playerWrapper.player
    }

    @Synchronized
    fun releaseResource(id: T) {
        if (isReleased) return
        assignedPlayers.remove(id)?.let { playerWrapper ->
            playerWrapper.apply {
                stop()
                clearMediaItems()
                seekTo(0)
                playWhenReady = false
            }
            if (availablePlayers.size < maxPoolSize) {
                availablePlayers.add(playerWrapper)
            } else {
                playerWrapper.release()
            }
            updateAreAllPlayersMuted() // Update global state after release
        }
    }

    @Synchronized
    fun releaseAllPlayers() {
        if (isReleased) return
        isReleased = true
        assignedPlayers.values.forEach { it.release() }
        availablePlayers.forEach { it.release() }
        assignedPlayers.clear()
        availablePlayers.clear()
        areAllPlayersMuted = false // Reset since no players remain
    }

    @Synchronized
    fun pauseAllPlayers() {
        if (isReleased) return
        assignedPlayers.values.forEach { playerWrapper ->
            if (playerWrapper.isPlaying) {
                playerWrapper.player.pause()
            }
        }
        availablePlayers.forEach { playerWrapper ->
            if (playerWrapper.isPlaying) {
                playerWrapper.player.pause()
            }
        }
    }

    @Synchronized
    fun muteAllPlayers() {
        if (isReleased) return
        areAllPlayersMuted = true // Update global state
        assignedPlayers.values.forEach { playerWrapper ->
            playerWrapper.volume = 0f
            playerWrapper.muteStateListener?.invoke(true)
        }
        availablePlayers.forEach { playerWrapper ->
            playerWrapper.volume = 0f
        }
    }

    @Synchronized
    fun unMuteAllPlayers() {
        if (isReleased) return
        areAllPlayersMuted = false // Update global state
        assignedPlayers.values.forEach { playerWrapper ->
            playerWrapper.volume = 1f
            playerWrapper.muteStateListener?.invoke(false)
        }
        availablePlayers.forEach { playerWrapper ->
            playerWrapper.volume = 1f
        }
    }

    private fun getReusablePlayer(): ExoPlayerWrapper? {
        return availablePlayers.firstOrNull { !it.isPlaying }?.also {
            availablePlayers.remove(it)
        }
    }

    private fun acquireNewPlayer(): ExoPlayerWrapper {
        return availablePlayers.removeFirstOrNull() ?: run {
            if (assignedPlayers.size + availablePlayers.size < maxPoolSize) {
                createNewPlayer()
            } else {
                throw IllegalStateException("Player pool exhausted")
            }
        }
    }

    private fun createNewPlayer(muteStateListener: (Boolean) -> Unit = {}): ExoPlayerWrapper {
        val exoPlayer = ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ONE
            volume = if (areAllPlayersMuted) 0f else 1f // Use global state for new players
        }
        return object : ExoPlayerWrapper {
            override var player: ExoPlayer = exoPlayer
            override var muteStateListener: ((Boolean) -> Unit)? = muteStateListener
            override var volume: Float
                get() = player.volume
                set(value) {
                    player.volume = value
                    updateAreAllPlayersMuted() // Update global state when volume changes
                }
            override val isMuted: Boolean
                get() = volume == 0f

            override fun setMediaItem(mediaItem: MediaItem) = player.setMediaItem(mediaItem)
            override fun prepare() = player.prepare()
            override fun stop() = player.stop()
            override fun clearMediaItems() = player.clearMediaItems()
            override fun seekTo(positionMs: Long) = player.seekTo(positionMs)
            override fun release() = player.release()
            override val isPlaying: Boolean
                get() = player.isPlaying
            override var playWhenReady: Boolean
                get() = player.playWhenReady
                set(value) {
                    player.playWhenReady = value
                }
            override var repeatMode: Int
                get() = player.repeatMode
                set(value) {
                    player.repeatMode = value
                }
        }
    }

    // Helper to update areAllPlayersMuted based on current player states
    private fun updateAreAllPlayersMuted() {
        val allPlayers = assignedPlayers.values + availablePlayers
        areAllPlayersMuted = allPlayers.isNotEmpty() && allPlayers.all { it.isMuted }
    }

    // LOG STATS
    fun logStats(): String {
        return """
            Available Players: ${availablePlayerCount},
            Total Active Players: $totalActivePlayers
            Total Players: $totalPlayers
            Available Players: ${availablePlayers.map { it.hashCode() }}
            Assigned Players: ${assignedPlayers.map { it.key }}
            """.trimIndent()
    }
}