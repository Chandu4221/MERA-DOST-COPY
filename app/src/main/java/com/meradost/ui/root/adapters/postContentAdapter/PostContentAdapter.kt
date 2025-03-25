package com.meradost.ui.root.adapters.postContentAdapter

import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.media3.common.MediaItem
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.ablanco.zoomy.Zoomy
import com.meradost.BuildConfig
import com.meradost.databinding.PostContentImageLayoutBinding
import com.meradost.databinding.PostContentVideoLayoutBinding
import com.meradost.libs.exoPlayerManager.ExoPlayerManager
import com.meradost.libs.exoPlayerManager.ExoPlayerWrapper
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback

class PostContentAdapter(
    private val createZoomyBuilder: () -> Zoomy.Builder,
    private var items: List<PostContent>,
    private val imageLoader: ImageLoader,
    private val playerPool: ExoPlayerManager<String>,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    // TAG
    private val TAG = this::class.java.simpleName

    // SCROLL LISTENER
    private val postContentScrollListener = object : RecyclerView.OnScrollListener() {
        private val visibilityThreshold: Float = 0.70f // 70% visibility

        private fun checkVisibleItems(recyclerView: RecyclerView) {
            for (i in 0 until recyclerView.childCount) {
                val child = recyclerView.getChildAt(i)
                val position = recyclerView.getChildAdapterPosition(child)

                if (position != RecyclerView.NO_POSITION) {
                    val viewHolder = recyclerView.findViewHolderForAdapterPosition(position)
                    when (viewHolder) {
                        is PostContentImageViewHolder -> {}

                        is PostContentVideoViewHolder -> {
                            if (isViewAtLeastPercentVisible(child, visibilityThreshold)) {
                                viewHolder.startPlayback()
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

    }

    // CREATE VIEW HOLDER FOR IMAGES
    inner class PostContentImageViewHolder(val binding: PostContentImageLayoutBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private val gestureDetector = GestureDetector(binding.root.context,
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onDoubleTap(e: MotionEvent): Boolean {
                    return super.onDoubleTap(e)
                }
            })

        fun bind(position: Int) {
            val item = items[position] as PostContent.Image
            // CREATE IMAGE URL
            val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${item.imageUrl}"
            Log.d(TAG, "IMAGE_URL $imageUrl")
            // LOAD THE IMAGE URL
            imageLoader.loadImage(imageUrl, binding.postImage)
            // REGISTER THE ZOOMY BUILDER
            createZoomyBuilder().target(binding.postImage).register()
            // SETUP DOUBLE CLICK LISTENER
            binding.postImage.setOnTouchListener { _, event ->
                gestureDetector.onTouchEvent(event)
                true
            }
        }
    }

    // CREATE VIEW  HOLDER FOR VIDEOS
    inner class PostContentVideoViewHolder(val binding: PostContentVideoLayoutBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private var playerWrapper: ExoPlayerWrapper? = null
        private val gestureDetector = GestureDetector(binding.root.context,
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onDoubleTap(e: MotionEvent): Boolean {
                    return super.onDoubleTap(e)
                }
            })

        init {
            // INITIALIZE PLAYER VIEW WITH NO CONTROLS
            binding.playerView.useController = false
            // MUTE CLICK LISTENER
            binding.mutePlayerBtn.setOnClickListener {
                playerPool.muteAllPlayers()
                updateMuteButtonVisibility()
            }
            // UN MUTE CLICK LISTENER
            binding.unMutePlayerBtn.setOnClickListener {
                playerPool.unMuteAllPlayers()
                updateMuteButtonVisibility()
            }
            updateMuteButtonVisibility()

            // SETUP DOUBLE TAP LISTENER
            binding.playerView.setOnTouchListener { _, event ->
                gestureDetector.onTouchEvent(event)
                true
            }
        }

        private val handler = Handler(Looper.getMainLooper())
        private val updateTimeRunnable = object : Runnable {
            override fun run() {
                updateRemainingTime()
                handler.postDelayed(this, 1000)
            }
        }

        private fun updateRemainingTime() {
            val player = binding.playerView.player ?: return
            if (player.duration > 0) { // Ensure duration is available
                val remainingTime = player.duration - player.currentPosition
                val remainingSeconds = (remainingTime / 1000).toInt()
                binding.durationTextView.text =
                    String.format("%02d:%02d", remainingSeconds / 60, remainingSeconds % 60)
            }
        }

        fun bindPlayer(position: Int) {
            val item = items[position] as PostContent.Video
            val videoUrl = "${BuildConfig.IMAGE_BASE_URL}videos/${item.videoUrl}"
            Log.d(TAG, "VIDEO_URL $videoUrl")
            val mediaItem = MediaItem.fromUri(videoUrl)
            val exoPlayer = playerPool.pool(id = item.id, mediaItem = mediaItem)
            playerWrapper = playerPool.assignedPlayers[item.id]
            binding.playerView.player = exoPlayer
            // Set the mute state listener directly
            playerWrapper?.muteStateListener = { isMuted ->
                updateMuteButtonVisibility()
            }
            // Initial mute state update
            playerWrapper?.muteStateListener?.invoke(playerPool.areAllPlayersMuted())
        }

        fun startPlayback() {
            playerWrapper?.player?.play()
            handler.post(updateTimeRunnable)
        }

        fun pausePlayback() {
            playerWrapper?.player?.pause()
            handler.removeCallbacks(updateTimeRunnable)
        }

        fun unbindPlayer(position: Int) {
            val item = items[position] as PostContent.Video
            playerWrapper?.stop()
            binding.playerView.player = null
            playerPool.releaseResource(id = item.id)
            playerWrapper = null
        }

        private fun updateMuteButtonVisibility() {
            val isMuted = playerPool.areAllPlayersMuted()
            Log.d(TAG, "MUTED $isMuted")
            binding.mutePlayerBtn.visibility = if (isMuted) View.GONE else View.VISIBLE
            binding.unMutePlayerBtn.visibility = if (isMuted) View.VISIBLE else View.GONE
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            // IF POST TYPE IS IMAGE CREATE VIEW HOLDER FOR IMAGE
            PostType.IMAGE.ordinal -> {
                val binding = PostContentImageLayoutBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                PostContentImageViewHolder(binding)
            }
            // IF POST TYPE IS VIDEO CREATE VIEW HOLDER FOR VIDEO
            PostType.VIDEO.ordinal -> {
                val binding = PostContentVideoLayoutBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                PostContentVideoViewHolder(binding)
            }

            else -> {
                throw IllegalArgumentException("Invalid view type")
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        return when (val item = items[position]) {
            is PostContent.Image -> {
                // IF IT IS IMAGE THEN BIND THE VIEW HOLDER WITH THE DATA
                val viewHolder = holder as PostContentImageViewHolder
                viewHolder.bind(position = position)
            }

            is PostContent.Video -> {
                // IF IT IS VIDEO THEN PARENT RECYCLER VIEW TAKES CARE OF BINDING AND UNBINDING
                // BASED ON VISIBILITY
                val viewHolder = holder as PostContentVideoViewHolder
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is PostContent.Image -> PostType.IMAGE.ordinal
            is PostContent.Video -> PostType.VIDEO.ordinal
        }
    }

    // === FREQUENTLY CALLED ===
    override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
        super.onViewAttachedToWindow(holder)
        when (holder) {
            is PostContentImageViewHolder -> {}

            is PostContentVideoViewHolder -> {
                val position = holder.bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    holder.bindPlayer(position)
                }
            }
        }
    }

    override fun onViewDetachedFromWindow(holder: RecyclerView.ViewHolder) {
        super.onViewDetachedFromWindow(holder)
        when (holder) {
            is PostContentImageViewHolder -> {
                holder.binding.postImage.setOnClickListener(null)
            }

            is PostContentVideoViewHolder -> {
                val position = holder.bindingAdapterPosition
                // ADD POSITION CHECK
                if (position != RecyclerView.NO_POSITION) {
                    holder.unbindPlayer(position)
                }
            }
        }
    }
    // === FREQUENTLY CALLED ===

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        recyclerView.addOnScrollListener(postContentScrollListener)
    }

    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        super.onDetachedFromRecyclerView(recyclerView)
        recyclerView.removeOnScrollListener(postContentScrollListener)
    }

    fun updateContent(newItems: List<PostContent>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }

}