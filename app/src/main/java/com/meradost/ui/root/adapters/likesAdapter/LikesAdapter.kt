package com.meradost.ui.root.adapters.likesAdapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.meradost.databinding.LikeListItemBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback

class LikesAdapter(
    private var items: List<LikeItem>,
    private val imageLoader: ImageLoader,
    private val onItemClickListener: () -> Unit = {}
) : RecyclerView.Adapter<LikesAdapter.LikeViewHolder>() {
    inner class LikeViewHolder(val binding: LikeListItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LikeViewHolder {
        val binding =
            LikeListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LikeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LikeViewHolder, position: Int) {
        val like = items[position]
        // imageLoader.loadImage(like,holder.binding.userImage)
        holder.binding.userName.text = like.authorName
        holder.binding.userMsg.text = "User Liked your post"
        holder.binding.postImage.setOnClickListener {
            onItemClickListener()
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    // UPDATE LIKES
    fun update(newItems: List<LikeItem>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }
}