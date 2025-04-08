package com.meradost.ui.root.adapters.postContentAdapter

import com.meradost.ui.utils.diffUtil.Identifiable
import java.util.UUID

/**
 * ENUM CLASS FOR DIFFERENT TYPES OF POSTS
 * */
enum class PostType {
    IMAGE,
    VIDEO
}

/**
 * SEALED CLASS FOR DIFFERENT TYPES OF POSTS
 * */
sealed class PostContent(val postType: PostType) : Identifiable {
    abstract override val id: String

    data class Image(
        val imageUrl: String,
        override val id: String = UUID.randomUUID().toString(),
    ) : PostContent(postType = PostType.IMAGE), Identifiable

    data class Video(
        val videoUrl: String,
        override val id: String = UUID.randomUUID().toString(),
    ) : PostContent(postType = PostType.VIDEO), Identifiable
}
