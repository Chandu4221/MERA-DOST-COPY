package com.meradost.ui.root.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.meradost.databinding.CommentListItemBinding
import com.meradost.libs.imageLoader.ImageLoader

class CommentsAdapter(
    private val comments: List<String>,
    private val imageLoader: ImageLoader,
    private val onLikeClick: (String) -> Unit = {},
    private val onReplyClick: (String) -> Unit = {},
    private val onCommentClick: (String) -> Unit = {}
) : RecyclerView.Adapter<CommentsAdapter.CommentViewHolder>() {
    inner class CommentViewHolder(val binding: CommentListItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val binding =
            CommentListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CommentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        val comment = comments[position]
        holder.binding.userName.text = comment
        holder.binding.root.setOnClickListener { onCommentClick(comment) }
    }

    override fun getItemCount(): Int {
        return comments.size
    }
}