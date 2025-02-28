package com.meradost.ui.root.adapters.postContentAdapter

import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.ablanco.zoomy.Zoomy
import com.meradost.BuildConfig
import com.meradost.databinding.PostContentImageLayoutBinding
import com.meradost.databinding.PostContentVideoLayoutBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback

class PostContentAdapter(
    private val createZoomyBuilder: () -> Zoomy.Builder,
    var items: List<PostContent>,
    private val imageLoader: ImageLoader,
    private val exoPlayer: ExoPlayer,
    private val onImageClick: (PostContent.Image) -> Unit = {},
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    // TAG
    private val TAG = this::class.java.simpleName

    // CREATE VIEW HOLDER FOR IMAGES
    inner class PostContentImageViewHolder(val binding: PostContentImageLayoutBinding) :
        RecyclerView.ViewHolder(binding.root)

    // CREATE VIEW  HOLDER FOR VIDEOS
    inner class PostContentVideoViewHolder(val binding: PostContentVideoLayoutBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private val handler = Handler(Looper.getMainLooper())
        private val updateTimeRunnable = object : Runnable {
            override fun run() {
                updateRemainingTime()
                handler.postDelayed(this, 1000)
            }
        }

        init {
            binding.playerView.apply {
                useController = false
            }
        }

        fun bind(videoUrl: String, playerView: PlayerView) {
            // Set the ExoPlayer to the PlayerView
            playerView.player = exoPlayer
            // Prepare and play the video
            val mediaItem = MediaItem.fromUri(videoUrl)
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true // Start playback when ready
            updateRemainingTime() // Initial update of remaining time
            handler.post(updateTimeRunnable) // Start periodic updates
        }

        fun pausePlayer() {
            // Pause the video but keep the ExoPlayer instance
            exoPlayer.playWhenReady = false
            handler.removeCallbacks(updateTimeRunnable) // Stop updates when paused
        }

        fun releasePlayer() {
            // Stop and clear the ExoPlayer for this ViewHolder
            exoPlayer.stop()
            handler.removeCallbacks(updateTimeRunnable) // Stop updates when released
            binding.playerView.player = null // Remove the player from the PlayerView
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
                val viewHolder = holder as PostContentImageViewHolder
                val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${item.imageUrl}"
                Log.d(TAG, "IMAGE_URL $imageUrl")
                imageLoader.loadImage(imageUrl, viewHolder.binding.postImage)
                createZoomyBuilder().target(viewHolder.binding.postImage).register()
                viewHolder.binding.postImage.setOnClickListener {
                    onImageClick(item)
                }
            }

            is PostContent.Video -> {
                val viewHolder = holder as PostContentVideoViewHolder
                val videoUrl = "${BuildConfig.IMAGE_BASE_URL}videos/${item.videoUrl}"
                Log.d(TAG, "VIDEO_URL $videoUrl")
                holder.bind(videoUrl, viewHolder.binding.playerView)
            }

            else -> {}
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

    override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
        super.onViewAttachedToWindow(holder)
        Log.d(TAG, "CONTENT ADAPTER ATTACHED == : ${holder.bindingAdapterPosition}")
        if (holder is PostContentVideoViewHolder) {
            val position = holder.bindingAdapterPosition
            if (position != RecyclerView.NO_POSITION && items[position] is PostContent.Video) {
                val videoUrl =
                    "${BuildConfig.IMAGE_BASE_URL}videos/${(items[position] as PostContent.Video).videoUrl}"
                holder.bind(videoUrl, holder.binding.playerView) // Play video when attached
            }
        }
    }

    override fun onViewDetachedFromWindow(holder: RecyclerView.ViewHolder) {
        super.onViewDetachedFromWindow(holder)
        Log.d(TAG, "CONTENT ADAPTER DETACHED == : ${holder.bindingAdapterPosition}")
        when (holder) {
            is PostContentImageViewHolder -> {
                holder.binding.postImage.setOnClickListener(null)
            }

            is PostContentVideoViewHolder -> {
                holder.releasePlayer() // Release resources when detached
            }

            else -> {}
        }
    }

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        super.onViewRecycled(holder)
        if (holder is PostContentVideoViewHolder) {
            holder.pausePlayer() // Pause the video when recycled
        }
    }

    fun updateContent(newItems: List<PostContent>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }
}