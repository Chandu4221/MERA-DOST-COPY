package com.meradost.ui.root.adapters.followingAdapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.meradost.BuildConfig
import com.meradost.databinding.FollowingListItemBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.utils.createInitialsDrawable
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback

class FollowingAdapter(
    private var items: List<FollowingItem>,
    private val imageLoader: ImageLoader,
    private val onItemClickListener: (following: FollowingItem) -> Unit = {}
) : RecyclerView.Adapter<FollowingAdapter.FollowingViewHolder>() {
    inner class FollowingViewHolder(val binding: FollowingListItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FollowingViewHolder {
        val binding =
            FollowingListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FollowingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FollowingViewHolder, position: Int) {
        val following = items[position]

        // SET USER IMAGE
        if (following.userPhoto.isNullOrEmpty()) {
            val initials = following.username.first().uppercaseChar().toString()
            val initialsDrawable =
                createInitialsDrawable(holder.binding.userImage.context, initials)
            holder.binding.userImage.setImageDrawable(initialsDrawable)
        } else {
            // SET USER IMAGE
            val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${following.userPhoto}"
            imageLoader.loadImage(imageUrl, holder.binding.userImage)
        }

        // SET USERNAME
        holder.binding.userName.text = following.username

        // SET FULL NAME
        holder.binding.userFullName.text = following.fullName


        holder.binding.root.setOnClickListener {
            onItemClickListener(following)
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    // UPDATE LIKES
    fun update(newItems: List<FollowingItem>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }
}