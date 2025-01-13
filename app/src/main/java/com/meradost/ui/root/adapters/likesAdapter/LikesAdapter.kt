package com.meradost.ui.root.adapters.likesAdapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.meradost.BuildConfig
import com.meradost.data.remote.dto.reelLikes.response.ReelLikeItemResDto
import com.meradost.databinding.LikeListItemBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.utils.createInitialsDrawable
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback

class LikesAdapter(
    private var items: List<ReelLikeItemResDto>,
    private val imageLoader: ImageLoader,
    private val onItemClickListener: (like: ReelLikeItemResDto) -> Unit = {}
) : RecyclerView.Adapter<LikesAdapter.LikeViewHolder>() {
    private val TAG = this::class.java.simpleName

    inner class LikeViewHolder(val binding: LikeListItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LikeViewHolder {
        val binding =
            LikeListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LikeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LikeViewHolder, position: Int) {
        val like = items[position]
        // SET USER IMAGE
        if (like.likeByUserPhoto.isNullOrEmpty()) {
            val initials = like.likedByUserName.first().uppercaseChar().toString()
            val initialsDrawable =
                createInitialsDrawable(holder.binding.userImage.context, initials)
            holder.binding.userImage.setImageDrawable(initialsDrawable)
        } else {
            // SET USER IMAGE
            val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${like.likeByUserPhoto}"
            imageLoader.loadImage(imageUrl, holder.binding.userImage)
        }

        // SET LIKED IMAGE
        val likedReelImage = like.likedReelImage
        if (likedReelImage.isNotEmpty()) {
            val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${likedReelImage[0]}"
            imageLoader.loadImage(imageUrl, holder.binding.postImage)
        }



        holder.binding.userName.text = like.likedByUserName
        holder.binding.userMsg.text = "${like.likedByUserName} Liked your post"
        // LIKE IMAGE CLICK LISTENER
        holder.binding.postImage.setOnClickListener {}
        // LIKE LIST ITEM CLICK LISTENER
        holder.binding.root.setOnClickListener {
            onItemClickListener(like)
        }

    }

    override fun getItemCount(): Int {
        return items.size
    }

    // UPDATE LIKES
    fun update(newItems: List<ReelLikeItemResDto>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }
}