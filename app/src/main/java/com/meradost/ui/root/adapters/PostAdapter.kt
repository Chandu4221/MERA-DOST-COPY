package com.meradost.ui.root.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.meradost.databinding.PostLayoutBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.libs.videoLoader.VideoLoader
import com.meradost.ui.root.adapters.postContentAdapter.PostContentAdapter
import com.meradost.ui.root.adapters.postContentAdapter.PostItem

class PostAdapter(
    private val postItems: List<PostItem>,
    private val imageLoader: ImageLoader,
    private val videoLoader: VideoLoader,
    private val onLikeClick: (PostItem) -> Unit = {},
    private val onCommentClick: (PostItem) -> Unit = {},
    private val onShareClick: (PostItem) -> Unit = {},
    private val onBookmarkClick: (PostItem) -> Unit = {}
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {
    inner class PostViewHolder(val binding: PostLayoutBinding) :
        RecyclerView.ViewHolder(binding.root) {
        val contentAdapter = PostContentAdapter(emptyList(), imageLoader, videoLoader)

        init {
            // SET THE HORIZONTAL LAYOUT MANAGER
            binding.postContentRecyclerView.layoutManager =
                LinearLayoutManager(
                    binding.root.context,
                    LinearLayoutManager.HORIZONTAL,
                    false
                )
            binding.postContentRecyclerView.adapter = contentAdapter
            // Attach PagerSnapHelper for snapping
            val snapHelper = PagerSnapHelper()
            snapHelper.attachToRecyclerView(binding.postContentRecyclerView)
        }

        fun bind(postItem: PostItem) {
            binding.postAuthorName.text = postItem.authorName
            contentAdapter.updateContent(postItem.content)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding =
            PostLayoutBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(postItems[position])
        // Set click listeners for like, comment, and share buttons
        holder.binding.postLike.setOnClickListener { onLikeClick(postItems[position]) }
        holder.binding.postComments.setOnClickListener { onCommentClick(postItems[position]) }
        holder.binding.postSend.setOnClickListener { onShareClick(postItems[position]) }
        holder.binding.postBookmark.setOnClickListener { onBookmarkClick(postItems[position]) }
    }

    override fun getItemCount(): Int {
        return postItems.size
    }
}