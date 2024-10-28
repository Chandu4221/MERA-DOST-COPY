package com.meradost.ui.root.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.meradost.databinding.LikeListItemBinding
import com.meradost.libs.imageLoader.ImageLoader

class LikesAdapter(
    private val likesList: List<String>,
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
        val like = likesList[position]
        // imageLoader.loadImage(like,holder.binding.userImage)
        holder.binding.userName.text = like
        holder.binding.userMsg.text = "User Liked your post"
        holder.binding.postImage.setOnClickListener {
            onItemClickListener()
        }
    }

    override fun getItemCount(): Int {
        return likesList.size
    }
}