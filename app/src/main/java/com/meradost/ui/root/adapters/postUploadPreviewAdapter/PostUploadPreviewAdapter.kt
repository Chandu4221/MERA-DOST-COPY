package com.meradost.ui.root.adapters.postUploadPreviewAdapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.meradost.databinding.PostUploadListItemBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.libs.videoLoader.VideoLoader
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback

class PostUploadPreviewAdapter(
    private var items: List<PostUploadItem>,
    private val imageLoader: ImageLoader,
    private val videoLoader: VideoLoader
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    // TAG
    private val TAG = this::class.java.simpleName


    companion object {
        private const val VIEW_TYPE_IMAGE = 0
        private const val VIEW_TYPE_VIDEO = 1
    }

    inner class ImageViewHolder(val binding: PostUploadListItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        val imageView: ImageView = binding.postImagePreview
    }

    inner class VideoViewHolder(val binding: PostUploadListItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        private val videoPlayer = ExoPlayer.Builder(binding.root.context).build()
        val videoView: PlayerView = binding.postVideoPreview
        private var videoUrl: String? = null

        init {
            videoView.apply {
                useController = false
                player = videoPlayer
            }
        }

        fun bind(videoUrl: String) {
            this.videoUrl = videoUrl
            val mediaItem = MediaItem.fromUri(videoUrl)
            videoPlayer.apply {
                setMediaItem(mediaItem)
                prepare()
                playWhenReady = true
                repeatMode = Player.REPEAT_MODE_ONE
            }
            Log.d(TAG, "VIDEO_BIND: $videoUrl")
        }

        fun play() {
            videoPlayer.playWhenReady = true
            Log.d(TAG, "PLAY $videoUrl")
        }

        fun pause() {
            videoPlayer.playWhenReady = false
            Log.d(TAG, "PAUSE $videoUrl")
        }

        fun releasePlayer() {
            videoPlayer.release()
            Log.d(TAG, "RELEASE $videoUrl")
        }

        fun isPlaying(): Boolean {
            Log.d(TAG, "isPlaying: ${videoPlayer.isPlaying}")
            return videoPlayer.isPlaying

        }

        fun seekToStart() {
            videoPlayer.seekTo(0)
            Log.d(TAG, "SEEK_TO_START $videoUrl")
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
                imageLoader.loadImage(item.uri.toString(), holder.imageView)
                holder.imageView.visibility = View.VISIBLE
            }

            is VideoViewHolder -> {
                val mediaItem = MediaItem.fromUri(item.uri)
                videoLoader.loadVideo(mediaItem, holder.videoView)
                holder.videoView.visibility = View.VISIBLE
                holder.bind(item.uri.toString())
                holder.seekToStart()
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun updateItems(newItems: List<PostUploadItem>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        if (holder is VideoViewHolder) {
            holder.releasePlayer()
        }
        super.onViewRecycled(holder)
    }

    override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
        if (holder is VideoViewHolder) {
            holder.play()
        }
        super.onViewAttachedToWindow(holder)
        Log.d(TAG, "onViewAttachedToWindow")
    }

    override fun onViewDetachedFromWindow(holder: RecyclerView.ViewHolder) {
        if (holder is VideoViewHolder) {
            holder.pause()
        }
        super.onViewDetachedFromWindow(holder)
    }
}