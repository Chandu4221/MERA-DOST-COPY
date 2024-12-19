package com.meradost.ui.root.adapters.postContentAdapter

import com.meradost.ui.utils.diffUtil.Identifiable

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

    data class Image(val imageUrl: String) : PostContent(postType = PostType.IMAGE), Identifiable {
        override val id: String get() = imageUrl
    }

    data class Video(val videoUrl: String) : PostContent(postType = PostType.VIDEO), Identifiable {
        override val id: String get() = videoUrl
    }
    companion object {

    }
}
