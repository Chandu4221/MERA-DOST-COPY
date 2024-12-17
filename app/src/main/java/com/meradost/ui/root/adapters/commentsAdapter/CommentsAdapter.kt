package com.meradost.ui.root.adapters.commentsAdapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.meradost.databinding.CommentListItemBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback
import com.meradost.ui.utils.formatTimeAgo

class CommentsAdapter(
    private var items: List<CommentItem>,
    private val imageLoader: ImageLoader,
    private val onLikeClick: (String) -> Unit = {},
    private val onReplyClick: (String) -> Unit = {},
    private val onCommentClick: (CommentItem) -> Unit = {}
) : RecyclerView.Adapter<CommentsAdapter.CommentViewHolder>() {
    inner class CommentViewHolder(val binding: CommentListItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val binding =
            CommentListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CommentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        val comment = items[position]
        holder.binding.userComment.text = "${comment.user.username}: ${comment.content}"
        comment.date?.let {
            holder.binding.commentTime.text = formatTimeAgo(it)
        }
        holder.binding.root.setOnClickListener { onCommentClick(comment) }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun update(newItems: List<CommentItem>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }
}