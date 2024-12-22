package com.meradost.ui.root.adapters.usersAdapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.meradost.BuildConfig
import com.meradost.databinding.UserSearchListItemBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback

class UsersAdapter(
    private var items: List<UserItem>,
    private val imageLoader: ImageLoader,
    private val onUserItemClick: (user: UserItem) -> Unit = {}
) : RecyclerView.Adapter<UsersAdapter.UserSearchViewHolder>() {
    inner class UserSearchViewHolder(val binding: UserSearchListItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    private val TAG = this::class.java.simpleName

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserSearchViewHolder {
        val binding =
            UserSearchListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UserSearchViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserSearchViewHolder, position: Int) {
        val userItem = items[position]
        holder.binding.userName.text = userItem.user.username
        holder.binding.userFullName.text = userItem.user.fullName
        val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${userItem.user.photo}"
        imageLoader.loadImage(imageUrl, holder.binding.userImage)
        // SET THE CLICK LISTENER FOR THE ITEM
        holder.binding.root.setOnClickListener { onUserItemClick(userItem) }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    // UPDATE LIKES
    fun update(newItems: List<UserItem>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }
}