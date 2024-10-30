package com.meradost.ui.root.adapters.postGridAdapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.meradost.databinding.GridListItemBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.postContentAdapter.PostContent
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback

class PostGridAdapter(
    private var items: List<PostContent>,
    private val imageLoader: ImageLoader
) : RecyclerView.Adapter<PostGridAdapter.PostViewHolder>() {
    inner class PostViewHolder(val binding: GridListItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding =
            GridListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        return when (val item = items[position]) {
            is PostContent.Image -> {
                val viewHolder = holder as PostViewHolder
                imageLoader.loadImage(item.imageUrl, viewHolder.binding.gridImage)
            }

            else -> {}
        }

    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun update(newItems: List<PostContent>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }
}