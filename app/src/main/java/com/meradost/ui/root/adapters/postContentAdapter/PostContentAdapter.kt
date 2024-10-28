package com.meradost.ui.root.adapters.postContentAdapter

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.media3.exoplayer.ExoPlayer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.meradost.databinding.PostContentImageLayoutBinding
import com.meradost.databinding.PostContentVideoLayoutBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.libs.videoLoader.VideoLoader

class PostContentAdapter(
    private var postContentList: List<PostContent>,
    private val imageLoader: ImageLoader,
    private val videoLoader: VideoLoader
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    // TAG
    private val TAG = this::class.java.simpleName

    // CREATE VIEW HOLDER FOR IMAGES
    inner class PostContentImageViewHolder(val binding: PostContentImageLayoutBinding) :
        RecyclerView.ViewHolder(binding.root)

    // CREATE VIEW  HOLDER FOR VIDEOS
    inner class PostContentVideoViewHolder(val binding: PostContentVideoLayoutBinding) :
        RecyclerView.ViewHolder(binding.root) {
        private val player = ExoPlayer.Builder(binding.root.context).build()

        init {
            binding.playerView.player = player
        }

        fun bind(videoUrl: String) {
            videoLoader.loadVideo(videoUrl, binding.playerView)
        }

        fun releasePlayer() {
            player.release()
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
        return when (val item = postContentList[position]) {
            is PostContent.Image -> {
                val viewHolder = holder as PostContentImageViewHolder
                Log.d(TAG, "onBindViewHolder: ${item.imageUrl}")
                imageLoader.loadImage(item.imageUrl, viewHolder.binding.postImage)
            }

            is PostContent.Video -> {
                val viewHolder = holder as PostContentVideoViewHolder
                viewHolder.bind(item.videoUrl)
            }
        }
    }

    override fun getItemCount(): Int {
        return postContentList.size
    }

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        if (holder is PostContentVideoViewHolder) {
            holder.releasePlayer()
        }
        super.onViewRecycled(holder)
    }

    fun updateContent(newContent: List<PostContent>) {
        postContentList = newContent
        val diffCallback = object : DiffUtil.Callback() {
            override fun getOldListSize() = postContentList.size

            override fun getNewListSize() = newContent.size

            override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                // Compare item IDs or some unique identifier
                return postContentList[oldItemPosition] == newContent[newItemPosition]
            }

            override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                // Compare item content for differences
                return postContentList[oldItemPosition] == newContent[newItemPosition]
            }
        }

        val diffResult = DiffUtil.calculateDiff(diffCallback)
        postContentList = newContent
        diffResult.dispatchUpdatesTo(this)
    }
}