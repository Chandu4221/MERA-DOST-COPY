package com.meradost.ui.root.adapters.postContentAdapter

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
sealed class PostContent(val postType: PostType) {
    data class Image(val imageUrl: String) : PostContent(postType = PostType.IMAGE)
    data class Video(val videoUrl: String) : PostContent(postType = PostType.VIDEO)
}

data class PostItem(
    val authorName: String,
    val content: List<PostContent>
)