package com.meradost.ui.root.adapters.searchUserAdapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.meradost.databinding.UserSearchListItemBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback

class SearchUserAdapter(
    private var items: List<SearchUserItem>,
    private val imageLoader: ImageLoader,
    private val onUserSearchClick: (user: SearchUserItem) -> Unit
) :
    RecyclerView.Adapter<SearchUserAdapter.UserSearchViewHolder>() {
    inner class UserSearchViewHolder(val binding: UserSearchListItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserSearchViewHolder {
        val binding =
            UserSearchListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UserSearchViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserSearchViewHolder, position: Int) {
        val userSearchItem = items[position]
        holder.binding.userName.text = userSearchItem.user.username
        holder.binding.userEmail.text = userSearchItem.user.email
        // SET THE CLICK LISTENER FOR THE ITEM
        holder.binding.root.setOnClickListener { onUserSearchClick(userSearchItem) }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    // UPDATE LIKES
    fun update(newItems: List<SearchUserItem>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }
}