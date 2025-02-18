package com.meradost.ui.root.adapters.postUploadPreviewAdapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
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
        val videoView: PlayerView = binding.postVideoPreview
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
                videoLoader.loadVideo(item.uri.toString(), holder.videoView)
                holder.videoView.visibility = View.VISIBLE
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
}