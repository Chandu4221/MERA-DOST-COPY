package com.meradost.ui.root.adapters.postAdapter

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Rect
import android.util.Log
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
import com.meradost.libs.exoPlayerManager.ExoPlayerManager
import com.meradost.libs.imageLoader.ImageLoader
import com.meradost.ui.root.adapters.postContentAdapter.PostContentAdapter
import com.meradost.ui.utils.createInitialsDrawable
import com.meradost.ui.utils.diffUtil.AdapterDiffUtilCallback
import com.meradost.ui.utils.formatTimeAgo
import com.meradost.ui.utils.getMaterialColor

class PostAdapter(
    private var items: List<PostItem>,
    private val createZoomyBuilder: () -> Zoomy.Builder,
    private var loggedInUserId: String?,
    private val imageLoader: ImageLoader,
    private val exoPlayerManager: ExoPlayerManager<String>,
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
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {
    // TAG
    private val TAG = this::class.java.simpleName

    // WHAT PERCENTAGE OF VIEW SHOULD BE VISIBLE
    private val visibilityThreshold: Float = 0.70f

    // SCROLL LISTENER
    private val postAdapterScrollListener = object : RecyclerView.OnScrollListener() {
        private val visibilityThreshold: Float = 0.70f // 70% visibility
//        private fun checkVisibleItems(recyclerView: RecyclerView) {
//            for (i in 0 until recyclerView.childCount) {
//                val child = recyclerView.getChildAt(i)
//                val position = recyclerView.getChildAdapterPosition(child)
//                if (position != RecyclerView.NO_POSITION) {
//                    val viewHolder =
//                        recyclerView.findViewHolderForAdapterPosition(position)
//                    when (viewHolder) {
//                        is PostViewHolder -> {
//                            // IF POST VIEW HOLDER IS VISIBLE 70%
//                            val isVisible = isViewAtLeastPercentVisible(child, visibilityThreshold)
//                            val childViewHolder = viewHolder.getChildViewHolder()
//                            // Log.d(TAG, "IS VISIBLE $isVisible $position $childViewHolder ")
//                            // Log.d(TAG, "POOL LOGS\n${playerPool.logStats()}")
//                            if (isVisible) {
//                                when (childViewHolder) {
//                                    is PostContentAdapter.PostContentImageViewHolder -> {}
//
//                                    is PostContentAdapter.PostContentVideoViewHolder -> {
//                                        childViewHolder.startPlayback()
//                                    }
//                                }
//                            } else {
//                                when (childViewHolder) {
//                                    is PostContentAdapter.PostContentImageViewHolder -> {}
//                                    is PostContentAdapter.PostContentVideoViewHolder -> {
//                                        childViewHolder.pausePlayback()
//                                    }
//                                }
//                            }
//
//                        }
//                    }
//                }
//            }
//        }
//
//        private fun isViewAtLeastPercentVisible(view: View, percent: Float): Boolean {
//            val visibleRect = Rect()
//            view.getLocalVisibleRect(visibleRect)
//
//            val viewHeight = view.height
//            val visibleHeight = visibleRect.height().toFloat()
//
//            return visibleHeight / viewHeight >= percent
//        }

        override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
            super.onScrollStateChanged(recyclerView, newState)
            when (newState) {
                RecyclerView.SCROLL_STATE_IDLE -> {
                    checkVisibleItems(recyclerView)
                }
            }

        }
    }

    companion object {
        // THIS IS USED FOR PARTIAL UPDATE OF THE POST ITEM IN THE RECYCLER VIEW
        private const val LIKE_UPDATE_PAYLOAD = "LIKE_UPDATE_PAYLOAD"
    }

    inner class PostViewHolder(val binding: PostLayoutBinding) :
        RecyclerView.ViewHolder(binding.root) {

        // INITIALIZE THE CONTENT ADAPTER
        private var contentAdapter: PostContentAdapter = PostContentAdapter(
            createZoomyBuilder = createZoomyBuilder,
            items = emptyList(),
            imageLoader = imageLoader,
            exoPlayerManager = exoPlayerManager,
            onDoubleTap = {
                // This will be called when double tapped on content
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val item = items[position]
                    onLikeClick(item)
                    // Optimistic UI update
                    val updatedItem = item.copy(
                        isLiked = !item.isLiked,
                        likeCount = if (item.isLiked) item.likeCount - 1 else item.likeCount + 1
                    )
                    updatePostItem(updatedItem, LIKE_UPDATE_PAYLOAD)
                }
            }
        )

        init {
            val snapHelper = PagerSnapHelper()
            snapHelper.attachToRecyclerView(binding.postContentRecyclerView)

            // SETUP RECYCLER VIEW ADAPTER AND LAYOUT MANAGER
            binding.postContentRecyclerView.adapter = contentAdapter
            binding.postContentRecyclerView.layoutManager =
                LinearLayoutManager(
                    binding.postContentRecyclerView.context,
                    LinearLayoutManager.HORIZONTAL,
                    false
                )

            // ADD SCROLL LISTENER
            binding.postContentRecyclerView.addOnScrollListener(object :
                RecyclerView.OnScrollListener() {
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    super.onScrollStateChanged(recyclerView, newState)
                    // RecyclerView.SCROLL_STATE_IDLE - RECYCLER VIEW NOT SCROLLING
                    // RecyclerView.SCROLL_STATE_DRAGGING - RECYCLER VIEW IS SCROLLING
                    // RecyclerView.SCROLL_STATE_SETTLING - RECYCLER VIEW IS SETTLING AFTER SCROLLING
                    if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                        val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                        val visiblePosition = layoutManager.findFirstCompletelyVisibleItemPosition()
                        if (visiblePosition != RecyclerView.NO_POSITION) {
                            updateActiveItem(position = visiblePosition)
                        }
                    }
                }
            })
        }

        // FUNCTION TO UPDATE THE ACTIVE ITEM
        fun updateActiveItem(position: Int) {
            val item = items[bindingAdapterPosition]
            val contentItemsSize = item.content.size
            // contentAdapter.itemCount > 1
            // contentAdapter.itemCount
            if (contentItemsSize > 1) {
                binding.postCounter.visibility = View.VISIBLE
                binding.postCounter.text = "${position + 1}/${contentItemsSize}"
            } else {
                binding.postCounter.visibility = View.GONE
            }
        }

        fun bindContentAdapter(postItem: PostItem) {
            //  Log.d(TAG, "POST ITEM ${postItem.content}")
            contentAdapter.updateContent(newItems = postItem.content)
            updateActiveItem(position = 0)
        }

        // COMPLETE VISIBLE ITEM
        fun completeVisibleItem(position: Int) {
            // Log.d(TAG, "COMPLETE_VISIBLE_POST_VIEW_HOLDER $position ")
            // Log.d(TAG, "BINDING_ADAPTER_POSITION $bindingAdapterPosition  ")
            // RELEASE THE ACTIVE PLAYER WHEN IMAGE HOLDER IS ATTACHED
        }

        // GET CHILD VIEW HOLDER
        fun getChildViewHolder(): RecyclerView.ViewHolder? {
            val layoutManager =
                binding.postContentRecyclerView.layoutManager as? LinearLayoutManager
            val visiblePosition =
                layoutManager?.findFirstVisibleItemPosition() ?: RecyclerView.NO_POSITION
            return if (visiblePosition != RecyclerView.NO_POSITION) {
                val childViewHolder =
                    binding.postContentRecyclerView.findViewHolderForAdapterPosition(visiblePosition)
                childViewHolder
            } else {
                null
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = PostLayoutBinding.inflate(LayoutInflater.from(parent.context), parent, false)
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

        // SETUP NESTED CONTENT RECYCLER VIEW
        holder.bindContentAdapter(item)
        Log.d(TAG, "${holder.bindingAdapterPosition}")

        // SETUP POST LIKE ICON
        updateLikeIcon(holder, item)

        // SETUP AUTHOR NAME
        holder.binding.postAuthorName.text = "${item.username}"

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

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        recyclerView.addOnScrollListener(postAdapterScrollListener)
    }

    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        super.onDetachedFromRecyclerView(recyclerView)
        recyclerView.removeOnScrollListener(postAdapterScrollListener)
    }

    override fun onViewAttachedToWindow(holder: PostViewHolder) {
        super.onViewAttachedToWindow(holder)
        val parentPosition = holder.bindingAdapterPosition
        val postItem = items.getOrNull(parentPosition) ?: return
        val childViewHolder = holder.getChildViewHolder()
        val childPosition = childViewHolder?.bindingAdapterPosition
        //  Log.d(TAG, "onViewAttachedToWindow: PARENT_POS $parentPosition CHILD_POS $childPosition")
        when (childViewHolder) {
            is PostContentAdapter.PostContentImageViewHolder -> {}
            is PostContentAdapter.PostContentVideoViewHolder -> {
                childViewHolder.bindPlayer(childPosition!!)
            }
        }
    }

    override fun onViewDetachedFromWindow(holder: PostViewHolder) {
        super.onViewDetachedFromWindow(holder)
        val parentPosition = holder.bindingAdapterPosition
        val postItem = items.getOrNull(parentPosition) ?: return
        val childViewHolder = holder.getChildViewHolder()
        val childPosition = childViewHolder?.bindingAdapterPosition
        //  Log.d(TAG, "onViewAttachedToWindow: PARENT_POS $parentPosition CHILD_POS $childPosition")
        when (childViewHolder) {
            is PostContentAdapter.PostContentImageViewHolder -> {}
            is PostContentAdapter.PostContentVideoViewHolder -> {
                childViewHolder.unbindPlayer(childPosition!!)
            }
        }
    }

    // UPDATE THE POST ITEMS ADAPTER
    fun updatePostItems(newItems: List<PostItem>) {
        val diffCallback = AdapterDiffUtilCallback(items, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        items = newItems
        diffResult.dispatchUpdatesTo(this)
    }

    // FUNCTION TO CHECK THE VIEW VISIBILITY BASED ON PERCENTAGE
    // THAT IS IS VIEW 70% VISIBLE
    private fun isViewAtLeastPercentVisible(view: View, percent: Float): Boolean {
        val visibleRect = Rect()
        view.getLocalVisibleRect(visibleRect)
        val viewHeight = view.height
        val visibleHeight = visibleRect.height().toFloat()
        return visibleHeight / viewHeight >= percent
    }

    // FUNCTION TO CHECK THE VISIBLE ITEMS
    // AND CONTROL THE VIDE PLAYBACK
    private fun checkVisibleItems(recyclerView: RecyclerView) {
        for (i in 0 until recyclerView.childCount) {
            // FIND THE VIEW IN THE RECYCLER VIEW AT INDEX i
            val cardView = recyclerView.getChildAt(i)
            // FIND THE ADAPTER POSITION OF THE VIEW
            val cardViewAdapterPosition = recyclerView.getChildAdapterPosition(cardView)
            // IF ADAPTER POSITION IS NOT -1
            if (cardViewAdapterPosition != RecyclerView.NO_POSITION) {
                // FIND THE VIEW HOLDER AT THAT POSITION
                val viewHolderAtPosition =
                    recyclerView.findViewHolderForAdapterPosition(cardViewAdapterPosition)
                // IF VIEW HOLDER IS POST VIEW HOLDER
                when (viewHolderAtPosition) {
                    is PostViewHolder -> {
                        val childViewHolder = viewHolderAtPosition.getChildViewHolder()
                        // IF PARENT VIEW HOLDER IS VISIBLE AT LEAST 70%
                        val isVisible = isViewAtLeastPercentVisible(
                            viewHolderAtPosition.itemView,
                            visibilityThreshold
                        )
                        if (isVisible) {
                            when (childViewHolder) {
                                is PostContentAdapter.PostContentImageViewHolder -> {}
                                is PostContentAdapter.PostContentVideoViewHolder -> {
                                    childViewHolder.startPlayback()
                                }
                            }
                        } else {
                            when (childViewHolder) {
                                is PostContentAdapter.PostContentImageViewHolder -> {}
                                is PostContentAdapter.PostContentVideoViewHolder -> {
                                    childViewHolder.pausePlayback()
                                }
                            }
                        }
                    }
                }
            }
        }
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
    private fun updateLikeIcon(holder: PostViewHolder, postItem: PostItem) {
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

}