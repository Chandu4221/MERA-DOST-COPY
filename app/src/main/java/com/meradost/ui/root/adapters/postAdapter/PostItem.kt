package com.meradost.ui.root.adapters.postAdapter

import com.meradost.data.remote.dto.getReels.response.ReelItemResDto
import com.meradost.ui.root.adapters.postContentAdapter.PostContent
import com.meradost.ui.utils.diffUtil.Identifiable

/**
 * EVERY ADAPTER ITEM SHOULD IMPLEMENT THE IDENTIFIABLE INTERFACE
 * @see Identifiable :- Interface which has a unique identifier for each item
 * */

data class PostItem(
    val userId: String,
    val photo: String?,
    val date: String,
    val description: String,
    val username: String,
    val reelName: String,
    val reelId: Int,
    val image: String?,
    val likeCount: Int,
    var isLiked: Boolean,
    val userPhoto: String?,
    val content: List<PostContent>,
    var isFollowing: Boolean
) : Identifiable {
    // TODO: RECHECK THIS - WE NEED TO PASS POST_ID HERE
    override val id: String get() = reelId.toString()

    companion object {
        private val TAG = this::class.java.simpleName
        private val imageExtensions = listOf(".jpg", ".jpeg", ".png", ".gif")

        fun fromReelsResponseDtoToPostItem(reelsResponseDtoItem: ReelItemResDto): PostItem {
            // CONVERT REEL_ITEM_RES TO POST_CONTENT
            val postContents = mutableListOf<PostContent>()

            // POST ITEM
            val postItem = PostItem(
                username = reelsResponseDtoItem.username,
                content = postContents,
                description = reelsResponseDtoItem.description,
                isLiked = reelsResponseDtoItem.isLiked,
                likeCount = reelsResponseDtoItem.likeCount,
                reelId = reelsResponseDtoItem.reelId,
                reelName = reelsResponseDtoItem.reelName,
                userId = reelsResponseDtoItem.userId,
                photo = reelsResponseDtoItem.photo,
                date = reelsResponseDtoItem.date,
                image = reelsResponseDtoItem.image,
                userPhoto = reelsResponseDtoItem.userPhoto,
                isFollowing = reelsResponseDtoItem.isFollowing
            )


            // TODO REMOVE THIS PART
            if (!reelsResponseDtoItem.image.isNullOrEmpty()) {
                val mediaUrls = reelsResponseDtoItem.image.split(",")
                mediaUrls.forEach { mediaUrl ->
                    if (imageExtensions.any { mediaUrl.trim().endsWith(it, ignoreCase = true) }) {
                        postContents.add(
                            PostContent.Image(
                                imageUrl = mediaUrl.trim(),
                            )
                        )
                    } else {
                        postContents.add(
                            PostContent.Video(
                                videoUrl = mediaUrl.trim(),
                            )
                        )
                    }
                }
            } else {
                postContents.add(
                    PostContent.Image(
                        imageUrl = "https://picsum.photos/seed/picsum/600",
                    )
                )
            }

            return postItem.copy(content = postContents)
        }
    }
}