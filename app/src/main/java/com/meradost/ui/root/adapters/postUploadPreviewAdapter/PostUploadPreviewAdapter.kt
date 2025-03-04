package com.meradost.ui.root.adapters.postUploadPreviewAdapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.meradost.databinding.PostUploadListItemBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback

class PostUploadPreviewAdapter(
    context: Context,
    private var items: List<PostUploadItem>,
    private val imageLoader: ImageLoader,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    // TAG
    private val TAG = this::class.java.simpleName

    private val sharedExoPlayer = ExoPlayer.Builder(context)
        .build()
        .apply {
            repeatMode = Player.REPEAT_MODE_ONE
            addListener(object : Player.Listener {
                override fun onRenderedFirstFrame() {
                    Log.d(TAG, "First frame rendered at position $currentPlayingPosition")
                }

                override fun onPlayerError(error: PlaybackException) {
                    Log.e(
                        TAG,
                        "Player error at position $currentPlayingPosition: ${error.message}",
                        error
                    )
                }

                override fun onPlaybackStateChanged(state: Int) {
                    Log.d(
                        TAG,
                        "Playback state changed to ${stateToString(state)} at position $currentPlayingPosition"
                    )
                }

                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    Log.d(TAG, "Is playing: $isPlaying at position $currentPlayingPosition")
                }
            })
        }

    private fun stateToString(state: Int): String = when (state) {
        Player.STATE_IDLE -> "IDLE"
        Player.STATE_BUFFERING -> "BUFFERING"
        Player.STATE_READY -> "READY"
        Player.STATE_ENDED -> "ENDED"
        else -> "UNKNOWN"
    }

    private var currentPlayingPosition = -1
    private var recyclerView: RecyclerView? = null
    private var isInitialPlayback = true // Flag to protect initial playback
    private var lastUpdateTime = 0L // Debounce updates

    companion object {
        private const val VIEW_TYPE_IMAGE = 0
        private const val VIEW_TYPE_VIDEO = 1
    }

    inner class ImageViewHolder(val binding: PostUploadListItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: PostUploadItem) {
            imageLoader.loadImage(item.uri.toString(), binding.postImagePreview)
            binding.postImagePreview.visibility = View.VISIBLE
            binding.postVideoPreview.visibility = View.GONE
        }
    }

    inner class VideoViewHolder(val binding: PostUploadListItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.postVideoPreview.useController = false
            binding.postVideoPreview.player = sharedExoPlayer
        }

        fun bind(item: PostUploadItem, isActive: Boolean) {
            binding.postImagePreview.visibility = View.GONE
            binding.postVideoPreview.visibility = View.VISIBLE

            if (isActive) {
                sharedExoPlayer.stop()
                sharedExoPlayer.clearMediaItems()
                binding.postVideoPreview.player = sharedExoPlayer
                val mediaItem = MediaItem.fromUri(item.uri)
                sharedExoPlayer.setMediaItem(mediaItem)
                sharedExoPlayer.prepare()
                Log.d(TAG, "Bound active video at position $bindingAdapterPosition")
            } else {
                // Explicitly detach from non-active PlayerView
                if (binding.postVideoPreview.player == sharedExoPlayer) {
                    binding.postVideoPreview.player = null
                }
            }
        }

        fun playVideo() {
            if (binding.postVideoPreview.player != sharedExoPlayer) {
                binding.postVideoPreview.player = sharedExoPlayer
                Log.d(TAG, "Reattached player to position $bindingAdapterPosition")
            }
            sharedExoPlayer.seekTo(0) // Reset to start
            sharedExoPlayer.prepare() // Ensure prepared
            sharedExoPlayer.playWhenReady = true // Use playWhenReady for better control
            Log.d(
                TAG,
                "Requested play at position $bindingAdapterPosition, state: ${
                    stateToString(sharedExoPlayer.playbackState)
                }"
            )
        }

        fun pauseVideo() {
            sharedExoPlayer.playWhenReady = false
            Log.d(TAG, "Paused video at position $bindingAdapterPosition")
        }

        fun detachPlayer() {
            if (binding.postVideoPreview.player == sharedExoPlayer) {
                binding.postVideoPreview.player = null
                Log.d(TAG, "Detached player from position $bindingAdapterPosition")
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position].mediaType) {
            MediaType.IMAGE -> VIEW_TYPE_IMAGE
            MediaType.VIDEO -> VIEW_TYPE_VIDEO
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding =
            PostUploadListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)

        return when (viewType) {
            VIEW_TYPE_IMAGE -> ImageViewHolder(binding)
            VIEW_TYPE_VIDEO -> VideoViewHolder(binding)
            else -> throw IllegalArgumentException("Invalid view type")
        }

    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        when (holder) {
            is ImageViewHolder -> {
                holder.bind(item)
            }

            is VideoViewHolder -> {
                holder.bind(item = item, isActive = position == currentPlayingPosition)
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    // =================== LIFE CYCLE METHODS =======================
    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        this.recyclerView = recyclerView
        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    updatePlayingVideo()
                }
            }
        })
        recyclerView.post { updatePlayingVideo() }
    }

    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        super.onDetachedFromRecyclerView(recyclerView)
        sharedExoPlayer.playWhenReady = false
        sharedExoPlayer.clearMediaItems()
        this.recyclerView = null
        currentPlayingPosition = -1
        isInitialPlayback = true
    }

    override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
        super.onViewAttachedToWindow(holder)
        if (holder is VideoViewHolder && holder.bindingAdapterPosition == currentPlayingPosition) {
            holder.playVideo()
        }
    }

    override fun onViewDetachedFromWindow(holder: RecyclerView.ViewHolder) {
        super.onViewDetachedFromWindow(holder)
        if (holder is VideoViewHolder && holder.bindingAdapterPosition == currentPlayingPosition) {
            // Only pause/detach if the position is no longer snapped
            val snapPosition = getSnappedPosition()
            if (snapPosition != holder.bindingAdapterPosition) {
                holder.pauseVideo()
                holder.detachPlayer()
            }
        }
    }

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        super.onViewRecycled(holder)
        if (holder is VideoViewHolder) {
            holder.detachPlayer()
        }
    }

    private fun updatePlayingVideo() {
        val recyclerView = recyclerView ?: return
        val layoutManager = recyclerView.layoutManager as? LinearLayoutManager ?: return
        val snapHelper = PagerSnapHelper()
        val snapView = snapHelper.findSnapView(layoutManager) ?: return
        val newPlayingPosition = recyclerView.getChildAdapterPosition(snapView)

        // Debounce to prevent rapid redundant updates
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastUpdateTime < 200) {
            Log.d(TAG, "Debounced updatePlayingVideo for position $newPlayingPosition")
            return
        }
        lastUpdateTime = currentTime

        if (newPlayingPosition == RecyclerView.NO_POSITION) {
            if (currentPlayingPosition != -1) {
                val currentHolder = recyclerView.findViewHolderForAdapterPosition(currentPlayingPosition)
                if (currentHolder is VideoViewHolder) {
                    currentHolder.pauseVideo()
                    currentHolder.detachPlayer()
                }
                currentPlayingPosition = -1
            }
            return
        }

        if (newPlayingPosition != currentPlayingPosition) {
            val currentHolder = recyclerView.findViewHolderForAdapterPosition(currentPlayingPosition)
            if (currentHolder is VideoViewHolder) {
                currentHolder.pauseVideo()
                currentHolder.detachPlayer()
            }

            currentPlayingPosition = newPlayingPosition
            val newHolder = recyclerView.findViewHolderForAdapterPosition(newPlayingPosition)
            if (newHolder is VideoViewHolder && items[newPlayingPosition].mediaType == MediaType.VIDEO) {
                newHolder.bind(items[newPlayingPosition], true)
                newHolder.playVideo()
                if (isInitialPlayback) {
                    recyclerView.postDelayed({
                        isInitialPlayback = false // Delay flag reset
                    }, 1000) // Give 1 second for initial playback to stabilize
                }
            } else {
                sharedExoPlayer.playWhenReady = false
            }
            notifyItemChanged(currentPlayingPosition)
            if (currentPlayingPosition != newPlayingPosition) {
                notifyItemChanged(newPlayingPosition)
            }
        }
    }

    private fun getSnappedPosition(): Int {
        val recyclerView = recyclerView ?: return RecyclerView.NO_POSITION
        val layoutManager = recyclerView.layoutManager as? LinearLayoutManager ?: return RecyclerView.NO_POSITION
        val snapHelper = PagerSnapHelper()
        val snapView = snapHelper.findSnapView(layoutManager) ?: return RecyclerView.NO_POSITION
        return recyclerView.getChildAdapterPosition(snapView)
    }


    fun updateItems(newItems: List<PostUploadItem>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
        currentPlayingPosition = -1
        isInitialPlayback = true
        recyclerView?.post {
            currentPlayingPosition = 0
            updatePlayingVideo()
        }
    }


    fun pausePlayback() {
        if (!isInitialPlayback) {
            sharedExoPlayer.playWhenReady = false
            currentPlayingPosition = -1
        }
    }

    fun releasePlayer() {
        sharedExoPlayer.release()
    }

}