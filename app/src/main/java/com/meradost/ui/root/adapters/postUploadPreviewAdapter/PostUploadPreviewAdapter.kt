package com.meradost.ui.root.adapters.postUploadPreviewAdapter

import android.graphics.Rect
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
    private val exoPlayerManager: ExoPlayerManager<String>,
    private val onImageClick: (item: PostUploadItem) -> Unit = {},
    private val allowDefaultPlayback: Boolean = true
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val TAG = this::class.java.simpleName

    companion object {
        private const val VIEW_TYPE_IMAGE = 0
        private const val VIEW_TYPE_VIDEO = 1
    }

    // SCROLL LISTENER
    private val adapterScrollListener = object : RecyclerView.OnScrollListener() {
        private val visibilityThreshold: Float = 0.70f // 70% visibility
        private fun checkVisibleItems(recyclerView: RecyclerView) {
            for (i in 0 until recyclerView.childCount) {
                val child = recyclerView.getChildAt(i)
                val position = recyclerView.getChildAdapterPosition(child)
                if (position != RecyclerView.NO_POSITION) {
                    val viewHolder = recyclerView.findViewHolderForAdapterPosition(position)
                    when (viewHolder) {
                        is ImageViewHolder -> {
                            if (isViewAtLeastPercentVisible(child, visibilityThreshold)) {
                                viewHolder.pausePlayback()
                            }
                        }

                        is VideoViewHolder -> {
                            if (isViewAtLeastPercentVisible(child, visibilityThreshold)) {
                                if (allowDefaultPlayback) {
                                    viewHolder.startPlayback()
                                }
                            } else {
                                viewHolder.pausePlayback()
                            }
                        }
                    }
                }
            }
        }

        private fun isViewAtLeastPercentVisible(view: View, percent: Float): Boolean {
            val visibleRect = Rect()
            view.getLocalVisibleRect(visibleRect)

            val viewWidth = view.width
            val visibleWidth = visibleRect.width().toFloat()

            return visibleWidth / viewWidth >= percent
        }

        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
            super.onScrolled(recyclerView, dx, dy)
            checkVisibleItems(recyclerView)
        }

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
                            // viewHolder.pausePlayback()
                        }

                        is VideoViewHolder -> {
                            //  viewHolder.startPlayback()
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

            // ON IMAGE CLICK
            binding.postImagePreview.setOnClickListener {
                onImageClick(item)
            }

        }

        fun pausePlayback() {
            exoPlayerManager.pauseAllPlayers()
        }

        fun completeVisibleItem(position: Int) {
            Log.d(TAG, "COMPLETE_VISIBLE_ITEM IMAGE_VIEW_HOLDER $position ")
            Log.d(TAG, "BINDING_ADAPTER_POSITION $bindingAdapterPosition  ")
        }
    }

    // VIDEO VIEW HOLDER
    inner class VideoViewHolder(val binding: PostUploadListItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private var exoPlayer: ExoPlayer? = null

        init {
            // INITIALIZE PLAYER VIEW WITH NO CONTROLS
            binding.postVideoPreview.useController = false
        }

        fun bind(item: PostUploadItem) {
            binding.postImagePreview.visibility = View.GONE
            binding.postVideoPreview.visibility = View.VISIBLE
        }

        fun bindPlayer(position: Int) {
            val item = items[position]
            val videoUrl = item.uri.toString()
            val mediaItem = MediaItem.fromUri(videoUrl)
            exoPlayer =
                exoPlayerManager.acquirePlayer(playerId = item.id, mediaItem = mediaItem)?.player
            binding.postVideoPreview.player = exoPlayer
        }

        fun unbindPlayer(position: Int) {
            val item = items[position]
            exoPlayer?.stop()
            binding.postVideoPreview.player = null
            exoPlayerManager.releasePlayer(playerId = item.id)
            exoPlayer = null
        }

        fun startPlayback() {
            exoPlayer?.play()
        }

        fun pausePlayback() {
            exoPlayer?.pause()
        }

        fun completeVisibleItem(position: Int) {
            Log.d(TAG, "COMPLETE_VISIBLE_ITEM VIDEO_VIEW_HOLDER $position ")
            Log.d(TAG, "BINDING_ADAPTER_POSITION $bindingAdapterPosition  ")
        }


    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position].mediaType) {
            MediaType.IMAGE -> VIEW_TYPE_IMAGE
            MediaType.VIDEO -> VIEW_TYPE_VIDEO
        }
    }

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

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        recyclerView.addOnScrollListener(adapterScrollListener)
    }

    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        super.onDetachedFromRecyclerView(recyclerView)
        recyclerView.removeOnScrollListener(adapterScrollListener)
    }

    // === FREQUENTLY CALLED ===
    override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
        super.onViewAttachedToWindow(holder)
        when (holder) {
            is ImageViewHolder -> {}

            is VideoViewHolder -> {
                val position = holder.bindingAdapterPosition
                holder.bindPlayer(position)
            }
        }
    }

    override fun onViewDetachedFromWindow(holder: RecyclerView.ViewHolder) {
        super.onViewDetachedFromWindow(holder)
        when (holder) {
            is ImageViewHolder -> {}
            is VideoViewHolder -> {
                val position = holder.bindingAdapterPosition
                holder.unbindPlayer(position)
            }
        }
    }
    // === FREQUENTLY CALLED ===

    fun updateItems(newItems: List<PostUploadItem>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }

    fun pausePlayback() {
        exoPlayerManager.pauseAllPlayers()
    }

}