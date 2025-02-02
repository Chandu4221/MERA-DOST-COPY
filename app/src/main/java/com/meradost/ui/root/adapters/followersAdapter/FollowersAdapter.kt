package com.meradost.ui.root.adapters.followersAdapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.meradost.BuildConfig
import com.meradost.databinding.FollowerListItemBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.utils.createInitialsDrawable
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback

class FollowersAdapter(
    private var items: List<FollowerItem>,
    private val imageLoader: ImageLoader,
    private val onItemClickListener: (follower: FollowerItem) -> Unit = {}
) : RecyclerView.Adapter<FollowersAdapter.FollowerViewHolder>() {
    inner class FollowerViewHolder(val binding: FollowerListItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FollowerViewHolder {
        val binding =
            FollowerListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FollowerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FollowerViewHolder, position: Int) {
        val follower = items[position]

        // SET USER IMAGE
        if (follower.userPhoto.isNullOrEmpty()) {
            val initials = follower.username.first().uppercaseChar().toString()
            val initialsDrawable =
                createInitialsDrawable(holder.binding.userImage.context, initials)
            holder.binding.userImage.setImageDrawable(initialsDrawable)
        } else {
            // SET USER IMAGE
            val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${follower.userPhoto}"
            imageLoader.loadImage(imageUrl, holder.binding.userImage)
        }

        // SET USERNAME
        holder.binding.userName.text = follower.username

        // SET FULL NAME
        holder.binding.userFullName.text = follower.fullName

        holder.binding.root.setOnClickListener {
            onItemClickListener(follower)
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    // UPDATE LIKES
    fun update(newItems: List<FollowerItem>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }
}