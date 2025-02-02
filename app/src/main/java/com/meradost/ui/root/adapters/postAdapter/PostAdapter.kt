package com.meradost.ui.root.adapters.postAdapter

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.ablanco.zoomy.Zoomy
import com.meradost.BuildConfig
import com.meradost.R
import com.meradost.databinding.PostLayoutBinding
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.libs.videoLoader.VideoLoader
import com.meradost.ui.root.adapters.postContentAdapter.PostContent
import com.meradost.ui.root.adapters.postContentAdapter.PostContentAdapter
import com.meradost.ui.utils.createInitialsDrawable
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback
import com.meradost.ui.utils.formatTimeAgo
import com.meradost.ui.utils.getMaterialColor

class PostAdapter(
    private val createZoomyBuilder: () -> Zoomy.Builder,
    private var loggedInUserId: String?,
    private var items: List<PostItem>,
    private val imageLoader: ImageLoader,
    private val videoLoader: VideoLoader,
    private val timeAgoFormatter: (Long) -> String,
    private var followerIdsList: List<Int> = emptyList(),
    private val onLikeClick: (PostItem) -> Unit = {},
    private val onCommentClick: (PostItem) -> Unit = {},
    private val onShareClick: (PostItem) -> Unit = {},
    private val onBookmarkClick: (PostItem) -> Unit = {},
    private val onFollowClick: (PostItem) -> Unit = {},
    private val onUnFollowClick: (PostItem) -> Unit = {},
    private val onAuthorNameClick: (PostItem) -> Unit = {},
    private val onAuthorImageClick: (PostItem) -> Unit = {},
    private val onViewAllCommentsClick: (PostItem) -> Unit = {},
    private val onImageClick: (PostContent.Image) -> Unit = {}
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {
    private val TAG = this::class.java.simpleName

    companion object {
        // THIS IS USED FOR PARTIAL UPDATE OF THE POST ITEM IN THE RECYCLER VIEW
        private const val LIKE_UPDATE_PAYLOAD = "LIKE_UPDATE_PAYLOAD"
    }

    inner class PostViewHolder(val binding: PostLayoutBinding) :
        RecyclerView.ViewHolder(binding.root) {
        private val contentAdapter = PostContentAdapter(
            createZoomyBuilder = createZoomyBuilder,
            items = emptyList(),
            imageLoader = imageLoader,
            videoLoader = videoLoader,
            onImageClick = onImageClick
        )

        init {
            // SET THE HORIZONTAL LAYOUT MANAGER
            binding.postContentRecyclerView.layoutManager =
                LinearLayoutManager(
                    binding.root.context,
                    LinearLayoutManager.HORIZONTAL,
                    false
                )
            binding.postContentRecyclerView.adapter = contentAdapter
            // ATTACH PAGE SNAP HELPER FOR SNAPPING
            val snapHelper = PagerSnapHelper()
            snapHelper.attachToRecyclerView(binding.postContentRecyclerView)
            // ADD SCROLL LISTENER
            binding.postContentRecyclerView.addOnScrollListener(object :
                RecyclerView.OnScrollListener() {
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    super.onScrollStateChanged(recyclerView, newState)
                    if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                        val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                        val visiblePosition = layoutManager.findFirstCompletelyVisibleItemPosition()
                        if (visiblePosition != RecyclerView.NO_POSITION) {
                            updateActiveItem(visiblePosition)
                        }
                    }
                }
            })
        }

        fun bind(postItem: PostItem) {
            binding.postAuthorName.text = postItem.username
            contentAdapter.updateContent(postItem.content)
            // UPDATE THE ACTIVE ITEM INITIALLY
            updateActiveItem(0)
        }

        fun clear() {
            contentAdapter.updateContent(emptyList())
        }

        private fun updateActiveItem(position: Int) {
            if (contentAdapter.itemCount > 1) {
                binding.postCounter.visibility = View.VISIBLE
                binding.postCounter.text = "${position + 1}/${contentAdapter.itemCount}"
            } else {
                binding.postCounter.visibility = View.GONE
            }
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding =
            PostLayoutBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: PostViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {
        if (payloads.isEmpty()) {
            super.onBindViewHolder(holder, position, payloads)
        } else {
            // HANDLE PARTIAL UPDATES
            val payload = payloads[0] as? String
            when (payload) {
                LIKE_UPDATE_PAYLOAD -> {
                    // UPDATE ONLY LIKE ICON AND LIKES COUNT
                    updateLikeIcon(holder, items[position])
                    holder.binding.postLikeCount.text = "${items[position].likeCount} Likes"
                }
            }
        }
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val item = items[position]

        // SETUP FOR MULTIPLE IMAGES / VIDEOS
        holder.bind(item)

        // SETUP POST LIKE ICON
        updateLikeIcon(holder, item)

        // SETUP LIKE COUNT
        holder.binding.postLikeCount.text = "${item.likeCount} Likes"

        // HIDE FOLLOW BTN FOR ALL THE POSTS CREATED BY LOGGED IN USER
        if (item.userId == loggedInUserId) {
            holder.binding.followUserBtn.visibility = View.GONE
            holder.binding.unfollowUserBtn.visibility = View.GONE
        } else {
            // UPDATE FOLLOW BUTTON
            updateFollowButton(holder, item)
        }

        // SETUP POST DESCRIPTION
        holder.binding.postDescription.text = item.description

        // SET USER IMAGE
        if (item.userPhoto.isNullOrEmpty()) {
            val initials = item.username.first().uppercaseChar().toString()
            val initialsDrawable =
                createInitialsDrawable(holder.binding.postAuthorImage.context, initials)
            holder.binding.postAuthorImage.setImageDrawable(initialsDrawable)
        } else {
            val imageUrl = "${BuildConfig.IMAGE_BASE_URL}images/${item.userPhoto}"
            imageLoader.loadImage(imageUrl, holder.binding.postAuthorImage)
        }

        // POSTED DATE
        holder.binding.postDate.text =
            formatTimeAgo(dateString = item.date, timeAgoFormatter = timeAgoFormatter)

        // SET CLICK LISTENERS
        // LIKE CLICK
        holder.binding.postLike.setOnClickListener {
            // PERFORM OPTIMISTIC UPDATE
            val postItem = items[position]
            val updatedItem = postItem.copy(
                isLiked = !postItem.isLiked,
                likeCount = if (postItem.isLiked) postItem.likeCount - 1 else postItem.likeCount + 1
            )
            updatePostItem(updatedItem, LIKE_UPDATE_PAYLOAD)
            onLikeClick(items[position])
        }

        // COMMENT CLICK
        holder.binding.postComments.setOnClickListener {
            onCommentClick(items[position])
        }

        // SEND CLICK
        holder.binding.postSend.setOnClickListener {
            onShareClick(items[position])
        }

        // BOOKMARK CLICK
        holder.binding.postBookmark.setOnClickListener {
            onBookmarkClick(items[position])
        }

        // AUTHOR NAME CLICK
        holder.binding.postAuthorName.setOnClickListener {
            onAuthorNameClick(items[position])
        }

        // AUTHOR IMAGE CLICK
        holder.binding.postAuthorImage.setOnClickListener {
            onAuthorImageClick(items[position])
        }

        // VIEW ALL COMMENTS CLICK
        holder.binding.postViewComments.setOnClickListener {
            onViewAllCommentsClick(items[position])
        }

        // FOLLOW CLICK LISTENER
        holder.binding.followUserBtn.setOnClickListener {
            onFollowClick(items[position])
        }

        // UNFOLLOW CLICK LISTENER
        holder.binding.unfollowUserBtn.setOnClickListener {
            onUnFollowClick(items[position])
        }

    }

    // GET ITEM COUNT
    override fun getItemCount(): Int {
        return items.size
    }

    // CLEAR THE VIEW HOLDER
    override fun onViewRecycled(holder: PostViewHolder) {
        holder.clear()
        super.onViewRecycled(holder)
    }

    // CLEAR THE ADAPTER
    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        for (i in 0 until itemCount) {
            (recyclerView.findViewHolderForAdapterPosition(i) as? PostViewHolder)?.clear()
        }
        super.onDetachedFromRecyclerView(recyclerView)
    }

    // UPDATE THE POST ITEMS ADAPTER
    fun updatePostItems(newItems: List<PostItem>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }

    // UPDATE POST ITEM WITH PAYLOAD
    private fun updatePostItem(updatedItem: PostItem, payload: String) {
        val index = items.indexOfFirst { it.reelId == updatedItem.reelId }
        if (index != -1) {
            items = items.toMutableList().apply { set(index, updatedItem) }
            notifyItemChanged(index, payload)
        }
    }

    // UPDATE FOLLOW BUTTON
    private fun updateFollowButton(holder: PostViewHolder, postItem: PostItem) {
        if (postItem.isFollowing) {
            holder.binding.followUserBtn.visibility = View.GONE
            holder.binding.unfollowUserBtn.visibility = View.VISIBLE
        } else {
            holder.binding.followUserBtn.visibility = View.VISIBLE
            holder.binding.unfollowUserBtn.visibility = View.GONE
        }
    }

    // UPDATE LIKE ICON
    private fun updateLikeIcon(holder: PostAdapter.PostViewHolder, postItem: PostItem) {
        val context = holder.itemView.context
        val likedIcon = R.drawable.outline_favorite_24
        val unlikeIcon = R.drawable.outline_favorite_border_24
        val likeIcon = if (postItem.isLiked) likedIcon else unlikeIcon
        holder.binding.postLike.setIconResource(likeIcon)
        val tintColor = if (postItem.isLiked) {
            Color.parseColor("#db222a")
        } else {
            getMaterialColor(context, com.google.android.material.R.attr.colorOnSurface)
        }
        holder.binding.postLike.iconTint = ColorStateList.valueOf(tintColor)
    }

    // UPDATE FOLLOWER IDS
    fun updateFollowerIds(newFollowerIds: List<Int>) {
        followerIdsList = newFollowerIds
        val updatedItems = items.map { postItem ->
            val isFollowing =
                newFollowerIds.contains(postItem.userId.toInt())
            postItem.copy(isFollowing = isFollowing)
        }
        val diffCallback = AdapterDiffUtilCallback(items, updatedItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = updatedItems
        diffResult.dispatchUpdatesTo(this)
    }

    // UPDATE FOLLOW STATE FOR USER
    fun updateSpecificPostsForUser(userId: Int, newFollowerIds: List<Int>) {
        // Update followerIdsList with the new list from the API
        followerIdsList = newFollowerIds

        // Determine the follow state for the user based on the newFollowerIds
        val isFollowing = newFollowerIds.contains(userId)

        // Loop through items and update only the posts of the specified userId
        val updatedItems = items.map { postItem ->
            if (postItem.userId.toInt() == userId) {
                postItem.copy(isFollowing = isFollowing)
            } else {
                postItem
            }
        }

        val diffCallback = AdapterDiffUtilCallback(items, updatedItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = updatedItems
        diffResult.dispatchUpdatesTo(this)
    }
}