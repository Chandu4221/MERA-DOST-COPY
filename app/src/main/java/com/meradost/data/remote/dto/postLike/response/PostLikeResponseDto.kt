package com.meradost.data.remote.dto.postLike.response


import com.google.gson.annotations.SerializedName

data class PostLikeResponseDto(
    @SerializedName("content")
    val content: Any,
    @SerializedName("createdDate")
    val createdDate: Any,
    @SerializedName("favList")
    val favList: Any,
    @SerializedName("likedAt")
    val likedAt: Any,
    @SerializedName("likesCount")
    val likesCount: Any,
    @SerializedName("postId")
    val postId: Int,
    @SerializedName("reel_id")
    val reelId: Int,
    @SerializedName("reels")
    val reels: Any,
    @SerializedName("user")
    val user: User
)