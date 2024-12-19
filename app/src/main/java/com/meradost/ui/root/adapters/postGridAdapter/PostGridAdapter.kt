package com.meradost.ui.root.adapters.postGridAdapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.meradost.data.remote.dto.userReels.response.UserReelsItemResDto
import com.meradost.databinding.GridListItemBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback

// https://picsum.photos/200/300

class PostGridAdapter(
    private var items: List<UserReelsItemResDto>,
    private val imageLoader: ImageLoader,
    private val onPostClick: (UserReelsItemResDto) -> Unit = {}
) : RecyclerView.Adapter<PostGridAdapter.PostViewHolder>() {
    inner class PostViewHolder(val binding: GridListItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding =
            GridListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val item = items[position]
        val image = item.image ?: "https://picsum.photos/200/300"
        imageLoader.loadImage(image, holder.binding.gridImage)
        holder.binding.gridImage.setOnClickListener {
            onPostClick(item)
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun update(newItems: List<UserReelsItemResDto>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }
}