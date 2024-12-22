package com.meradost.ui.root.adapters.postGridAdapter

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.meradost.BuildConfig
import com.meradost.data.remote.dto.getReels.response.ReelItemResDto
import com.meradost.databinding.GridListItemBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback

// https://picsum.photos/200/300

class PostGridAdapter(
    private var items: List<ReelItemResDto>,
    private val imageLoader: ImageLoader,
    private val onPostClick: (ReelItemResDto) -> Unit = {}
) : RecyclerView.Adapter<PostGridAdapter.PostViewHolder>() {
    private val TAG = this::class.java.simpleName
    inner class PostViewHolder(val binding: GridListItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding =
            GridListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val item = items[position]
        // val image = item.image ?: "https://picsum.photos/200/300"
        val firstImage = item.image?.split(",")?.get(0)
        val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${firstImage}"
        Log.d(TAG, "$imageUrl")
        imageLoader.loadImage(imageUrl, holder.binding.gridImage)
        holder.binding.gridImage.setOnClickListener {
            onPostClick(item)
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun update(newItems: List<ReelItemResDto>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }
}