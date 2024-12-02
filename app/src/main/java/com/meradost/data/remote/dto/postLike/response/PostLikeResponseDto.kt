package com.meradost.data.remote.dto.postLike.response


import com.google.gson.annotations.SerializedName

data class PostLikeResponseDto(
    @SerializedName("content")
    val content: String?,

    @SerializedName("createdDate")
    val createdDate: String?,

    @SerializedName("favList")
    val favList: String?,

    @SerializedName("likedAt")
    val likedAt: String?,

    @SerializedName("likesCount")
    val likesCount: String?,

    @SerializedName("postId")
    val postId: Int,

    @SerializedName("reel_id")
    val reelId: Int,

    @SerializedName("reels")
    val reels: String?,

    @SerializedName("user")
    val user: User
)