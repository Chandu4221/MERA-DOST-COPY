package com.meradost.ui.root.adapters.commentsAdapter

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.github.marlonlom.utilities.timeago.TimeAgo
import com.meradost.BuildConfig
import com.meradost.databinding.CommentListItemBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.utils.createInitialsDrawable
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback
import com.meradost.ui.utils.formatTimeAgo

class CommentsAdapter(
    private var items: List<CommentItem>,
    private val timeAgoFormatter: (Long) -> String,
    private val imageLoader: ImageLoader,
    private val onLikeClick: (String) -> Unit = {},
    private val onReplyClick: (String) -> Unit = {},
    private val onCommentClick: (CommentItem) -> Unit = {},
) : RecyclerView.Adapter<CommentsAdapter.CommentViewHolder>() {
    // TAG
    private val TAG = this::class.java.simpleName

    inner class CommentViewHolder(val binding: CommentListItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val binding =
            CommentListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CommentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        val comment = items[position]
        // COMMENT USERNAME AND CONTENT
        holder.binding.userComment.text = "${comment.user.username}: ${comment.content}"
       // COMMENT DATE
        comment.date?.let {
            holder.binding.commentTime.text = formatTimeAgo(it, timeAgoFormatter)
        }
        // COMMENT ON CLICK LISTENER
        holder.binding.root.setOnClickListener { onCommentClick(comment) }
        // COMMENT USER IMAGE
        // SET USER IMAGE
        val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${comment.user.photo}"
        if(comment.user.photo.isNullOrEmpty()){
            val initials = comment.user.username.first().uppercaseChar().toString()
            val initialsDrawable = createInitialsDrawable(holder.binding.userImage.context, initials)
            holder.binding.userImage.setImageDrawable(initialsDrawable)
        }
        else{
            imageLoader.loadImage(imageUrl, holder.binding.userImage)
        }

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