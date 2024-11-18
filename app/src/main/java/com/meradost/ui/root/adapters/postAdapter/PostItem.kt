package com.meradost.ui.root.adapters.postAdapter

import com.meradost.data.remote.dto.getReels.response.GetReelsResponseDtoItem
import com.meradost.ui.root.adapters.postContentAdapter.PostContent
import com.meradost.ui.utils.diffUtil.Identifiable

/**
 * EVERY ADAPTER ITEM SHOULD IMPLEMENT THE IDENTIFIABLE INTERFACE
 * @see Identifiable :- Interface which has a unique identifier for each item
 * */
data class PostItem(
    val authorName: String,
    val content: List<PostContent>,
    val description: String,
    val isLiked: Boolean,
    val likeCount: Int,
    val reelId: Int
) : Identifiable {
    override val id: String get() = authorName

    companion object {
        fun fromReelsResponseDtoToPostItem(reelsResponseDtoItem: GetReelsResponseDtoItem): PostItem {
            return PostItem(
                authorName = reelsResponseDtoItem.reelName,
                content = listOf(PostContent.Image(reelsResponseDtoItem.image)),
                description = reelsResponseDtoItem.description,
                isLiked = reelsResponseDtoItem.isLiked,
                likeCount = reelsResponseDtoItem.likeCount,
                reelId = reelsResponseDtoItem.reelId
            )
        }
    }
}