package com.meradost.ui.root.adapters.postAdapter

import com.meradost.data.remote.dto.getReels.response.ReelItem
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
        fun fromReelsResponseDtoToPostItem(reelsResponseDtoItem: ReelItem): PostItem {
            // Convert ReelItem to PostContent
            val postContents = mutableListOf<PostContent>()
            // Add image if it exists
//            reelsResponseDtoItem.image?.let {
//                postContents.add(PostContent.Image(it))
//            }
            // TODO REMOVE THIS PART
            if (reelsResponseDtoItem.image != null) {
                postContents.add(PostContent.Image(reelsResponseDtoItem.image))
            } else {
                postContents.add(PostContent.Image(imageUrl = "https://picsum.photos/seed/picsum/600"))
            }
            return PostItem(
                authorName = "Author Name",
                content = postContents,
                description = reelsResponseDtoItem.description,
                isLiked = reelsResponseDtoItem.isLiked,
                likeCount = reelsResponseDtoItem.likeCount,
                reelId = reelsResponseDtoItem.reelId
            )
        }
    }
}