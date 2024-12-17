package com.meradost.data.remote.dto.getReels.response


import com.google.gson.annotations.SerializedName

data class ReelItemResDto(
    @SerializedName("description")
    val description: String,

    @SerializedName("image")
    val image: String?,

    @SerializedName("isLiked")
    val isLiked: Boolean,

    @SerializedName("likeCount")
    val likeCount: Int,

    @SerializedName("reelId")
    val reelId: Int,

    @SerializedName("reelName")
    val reelName: String,

    @SerializedName("userId")
    val userId: String,

    @SerializedName("photo")
    val photo: String?,

    @SerializedName("date")
    val date: String,

    @SerializedName("username")
    val username: String,

    @SerializedName("sharedonsocial")
    val sharedOnSocial: Boolean,

    )