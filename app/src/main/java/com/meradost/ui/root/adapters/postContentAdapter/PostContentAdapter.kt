package com.meradost.ui.root.adapters.postContentAdapter

import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.media3.ui.PlayerView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.ablanco.zoomy.Zoomy
import com.meradost.BuildConfig
import com.meradost.databinding.PostContentImageLayoutBinding
import com.meradost.databinding.PostContentVideoLayoutBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.libs.videoLoader.VideoLoader
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback

class PostContentAdapter(
    private val createZoomyBuilder: () -> Zoomy.Builder,
    var items: List<PostContent>,
    private val imageLoader: ImageLoader,
    private val videoLoader: VideoLoader,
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
            videoLoader.loadVideo(videoUrl, playerView)
            handler.post(updateTimeRunnable)
        }

        fun releasePlayer() {
            handler.removeCallbacks(updateTimeRunnable)
            videoLoader.releasePlayer(binding.playerView)
        }

        private fun updateRemainingTime() {
            val player = binding.playerView.player ?: return
            val remainingTime = player.duration - player.currentPosition
            val remainingSeconds = (remainingTime / 1000).toInt()
            binding.durationTextView.text =
                String.format("Remaining: %02d seconds", remainingSeconds)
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

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        if (holder is PostContentVideoViewHolder) {
            holder.releasePlayer()
        }
        super.onViewRecycled(holder)
    }

    fun updateContent(newItems: List<PostContent>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }
}