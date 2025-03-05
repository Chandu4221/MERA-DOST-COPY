package com.meradost.ui.root.adapters.postUploadPreviewAdapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.meradost.databinding.PostUploadListItemBinding
import com.meradost.libs.exoPlayerManager.ExoPlayerManager
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback

class PostUploadPreviewAdapter(
    private var items: List<PostUploadItem>,
    private val imageLoader: ImageLoader,
    private val playerManager: ExoPlayerManager
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val TAG = this::class.java.simpleName

    // FLAG TO PLAY FIRST VIDEO WHEN ATTACHED
    private var initialPosition = RecyclerView.NO_POSITION


    companion object {
        private const val VIEW_TYPE_IMAGE = 0
        private const val VIEW_TYPE_VIDEO = 1
    }

    // SCROLL LISTENER
    private val adapterScrollListener = object : RecyclerView.OnScrollListener() {
        override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
            super.onScrollStateChanged(recyclerView, newState)
            // LAYOUT MANAGER
            val layoutManager = recyclerView.layoutManager as? LinearLayoutManager
            // FULLY VISIBLE ITEM
            // FIRST COMPLETE VISIBLE ITEM
            val firstVisibleItemPosition =
                layoutManager?.findFirstCompletelyVisibleItemPosition()
            val lastVisibleItemPosition =
                layoutManager?.findLastCompletelyVisibleItemPosition()
            val totalItemCount = recyclerView.layoutManager?.itemCount
            if (firstVisibleItemPosition == lastVisibleItemPosition && firstVisibleItemPosition != RecyclerView.NO_POSITION) {
                firstVisibleItemPosition?.let { firstVisibleItemPos ->
                    // GET VIEW HOLDER AT THE VISIBLE ITEM POSITION
                    val viewHolder =
                        recyclerView.findViewHolderForAdapterPosition(firstVisibleItemPos)
                    when (viewHolder) {
                        is ImageViewHolder -> {
                            // CALLING VIEW HOLDER METHODS
                            viewHolder.completeVisibleItem(position = firstVisibleItemPosition)
                        }

                        is VideoViewHolder -> {
                            // CALLING VIEW HOLDER METHODS
                            viewHolder.completeVisibleItem(position = firstVisibleItemPosition)
                        }
                    }
                }
            }
        }
    }

    // IMAGE VIEW HOLDER
    inner class ImageViewHolder(val binding: PostUploadListItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: PostUploadItem) {
            imageLoader.loadImage(item.uri.toString(), binding.postImagePreview)
            binding.postImagePreview.visibility = View.VISIBLE
            binding.postVideoPreview.visibility = View.GONE
        }

        fun completeVisibleItem(position: Int) {
            Log.d(TAG, "COMPLETE_VISIBLE_ITEM IMAGE_VIEW_HOLDER $position ")
            Log.d(TAG, "BINDING_ADAPTER_POSITION $bindingAdapterPosition  ")
            // RELEASE THE ACTIVE PLAYER WHEN IMAGE HOLDER IS ATTACHED
            releasePlayer()
        }

        // CALLED WHEN VIEW HOLDER IS ATTACHED
        private fun releasePlayer() {
            playerManager.activeRunningPlayer?.let {
                playerManager.releasePlayer(it)
                playerManager.setActivePlayer(null)
            }
        }
    }

    // VIDEO VIEW HOLDER
    inner class VideoViewHolder(val binding: PostUploadListItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private var exoPlayer: ExoPlayer? = null

        init {
            // INITIALIZE PLAYER VIEW WITH NO CONTROLS
            binding.postVideoPreview.apply {
                useController = false
                player = null
            }
        }

        fun bind(item: PostUploadItem) {
            binding.postImagePreview.visibility = View.GONE
            binding.postVideoPreview.visibility = View.VISIBLE
        }

        private fun preparePlayer(item: PostUploadItem) {
            // RELEASE PLAYER IF ANY ATTACHED
            releasePlayer()
            // ACQUIRE PLAYER FROM THE POOL
            exoPlayer = playerManager.acquirePlayer()
            // ATTACH PLAYER TO THE VIEW
            binding.postVideoPreview.player = exoPlayer
            exoPlayer?.apply {
                // SET THE MEDIA ITEM
                setMediaItem(MediaItem.fromUri(item.uri))
                // PREPARE THE PLAYER
                prepare()
                // PLAY WHEN READY
                playWhenReady = true
                // PLAY
                play()
                // SET ACTIVE PLAYER IN THE PLAYER MANAGER
                playerManager.setActivePlayer(this)
            }
        }

        fun completeVisibleItem(position: Int) {
            Log.d(TAG, "COMPLETE_VISIBLE_ITEM VIDEO_VIEW_HOLDER $position ")
            Log.d(TAG, "BINDING_ADAPTER_POSITION $bindingAdapterPosition  ")
            if (exoPlayer == null || !exoPlayer!!.isPlaying) {
                preparePlayer(items[position])
            }
        }

        fun releasePlayer() {
            exoPlayer?.let {
                if (it == playerManager.activeRunningPlayer) {
                    playerManager.setActivePlayer(null)
                    playerManager.releasePlayer(it)
                }
                exoPlayer = null
                binding.postVideoPreview.player = null
            }
        }

    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position].mediaType) {
            MediaType.IMAGE -> VIEW_TYPE_IMAGE
            MediaType.VIDEO -> VIEW_TYPE_VIDEO
        }
    }

    //  2ND LIFE CYCLE METHOD
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = PostUploadListItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return when (viewType) {
            VIEW_TYPE_IMAGE -> ImageViewHolder(binding)
            VIEW_TYPE_VIDEO -> VideoViewHolder(binding)
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    // 3RD LIFE CYCLE METHOD
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        try {
            val item = items[position]
            when (holder) {
                is ImageViewHolder -> holder.bind(item)
                is VideoViewHolder -> holder.bind(item)
            }
        } catch (e: IndexOutOfBoundsException) {
            Log.e(TAG, "Error binding view holder at position $position", e)
        }
    }

    override fun getItemCount(): Int = items.size

    // 1ST LIFE CYCLE METHOD
    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        recyclerView.addOnScrollListener(adapterScrollListener)
    }

    // LAST LIFE CYCLE METHOD
    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        super.onDetachedFromRecyclerView(recyclerView)
        recyclerView.removeOnScrollListener(adapterScrollListener)
    }

    override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
        super.onViewAttachedToWindow(holder)
        when (holder) {
            is ImageViewHolder -> {
                holder.completeVisibleItem(position = holder.bindingAdapterPosition)
            }

            is VideoViewHolder -> {
                if (initialPosition == RecyclerView.NO_POSITION) {
                    holder.completeVisibleItem(position = holder.bindingAdapterPosition)
                    initialPosition = holder.bindingAdapterPosition
                }
            }
        }
    }

    override fun onViewDetachedFromWindow(holder: RecyclerView.ViewHolder) {
        super.onViewDetachedFromWindow(holder)
        when (holder) {
            is ImageViewHolder -> {}
            is VideoViewHolder -> {
                holder.releasePlayer()
            }
        }
    }

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        super.onViewRecycled(holder)
        when (holder) {
            is ImageViewHolder -> {}
            is VideoViewHolder -> {
                holder.releasePlayer()
            }
        }
    }

    /******
    private fun updatePlayingVideo() {
    val recyclerView = recyclerView ?: return
    val layoutManager = recyclerView.layoutManager as? LinearLayoutManager ?: return
    val snapHelper = PagerSnapHelper()
    val snapView = snapHelper.findSnapView(layoutManager) ?: return
    val newPlayingPosition = recyclerView.getChildAdapterPosition(snapView)

    Log.d(
    TAG,
    "Updating playing video: newPosition=$newPlayingPosition, currentPosition=$currentPlayingPosition"
    )

    if (newPlayingPosition == RecyclerView.NO_POSITION) {
    if (currentPlayingPosition != -1) {
    val currentHolder =
    recyclerView.findViewHolderForAdapterPosition(currentPlayingPosition)
    if (currentHolder is VideoViewHolder) {
    currentHolder.pauseVideo()
    }
    currentPlayingPosition = -1
    }
    return
    }

    if (newPlayingPosition != currentPlayingPosition) {
    val currentHolder =
    recyclerView.findViewHolderForAdapterPosition(currentPlayingPosition)
    if (currentHolder is VideoViewHolder) {
    currentHolder.pauseVideo()
    }

    currentPlayingPosition = newPlayingPosition
    val newHolder = recyclerView.findViewHolderForAdapterPosition(newPlayingPosition)
    if (newHolder is VideoViewHolder && items[newPlayingPosition].mediaType == MediaType.VIDEO) {
    newHolder.bind(items[newPlayingPosition])
    newHolder.playVideo()
    if (isInitialPlayback) {
    recyclerView.postDelayed({
    isInitialPlayback = false
    Log.d(TAG, "Initial playback stabilized for position $newPlayingPosition")
    }, 1000)
    }
    }
    notifyItemChanged(currentPlayingPosition)
    if (currentPlayingPosition != newPlayingPosition) {
    notifyItemChanged(newPlayingPosition)
    }
    } else {
    // Ensure playback continues if position hasn’t changed
    val currentHolder =
    recyclerView.findViewHolderForAdapterPosition(currentPlayingPosition)
    if (currentHolder is VideoViewHolder && items[currentPlayingPosition].mediaType == MediaType.VIDEO && !currentHolder.exoPlayer.isPlaying) {
    currentHolder.playVideo()
    }
    }
    }
     *******/

    fun updateItems(newItems: List<PostUploadItem>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }

}