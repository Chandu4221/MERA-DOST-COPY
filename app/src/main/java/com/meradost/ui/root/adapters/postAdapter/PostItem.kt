package com.meradost.ui.root.adapters.postAdapter

import com.meradost.data.remote.dto.getReels.response.ReelItemResDto
import com.meradost.data.remote.dto.userReels.response.UserReelsItemResDto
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
    val isLiked: Boolean,
    val content: List<PostContent>,
) : Identifiable {
    // TODO: RECHECK THIS - WE NEED TO PASS POST_ID HERE
    override val id: String get() = reelId.toString()

    companion object {
        fun fromReelsResponseDtoToPostItem(reelsResponseDtoItem: ReelItemResDto): PostItem {
            // CONVERT REEL_ITEM_RES TO POST_CONTENT
            val postContents = mutableListOf<PostContent>()

            // TODO REMOVE THIS PART
            if (reelsResponseDtoItem.image != null) {
                postContents.add(PostContent.Image(reelsResponseDtoItem.image))
            } else {
                postContents.add(PostContent.Image(imageUrl = "https://picsum.photos/seed/picsum/600"))
            }

            return PostItem(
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
                image = reelsResponseDtoItem.image
            )
        }

        fun fromUserReelsResponseDtoToPostItem(reelsResponseDtoItem: UserReelsItemResDto): PostItem {
            // CONVERT REEL_ITEM_RES TO POST_CONTENT
            val postContents = mutableListOf<PostContent>()

            // TODO REMOVE THIS PART
            if (reelsResponseDtoItem.image != null) {
                postContents.add(PostContent.Image(reelsResponseDtoItem.image))
            } else {
                postContents.add(PostContent.Image(imageUrl = "https://picsum.photos/seed/picsum/600"))
            }

            return PostItem(
                username = reelsResponseDtoItem.user.username,
                content = postContents,
                description = reelsResponseDtoItem.description,
                isLiked = false, // TODO: ADD IS_LIKED
                likeCount = reelsResponseDtoItem.likesCount ?: 0,
                reelId = reelsResponseDtoItem.reelId,
                reelName = reelsResponseDtoItem.reelName,
                userId = reelsResponseDtoItem.user.id.toString(),
                photo = null,
                date = reelsResponseDtoItem.date,
                image = reelsResponseDtoItem.image

            )
        }

    }
}