package com.meradost.data.remote.dto.getReels.response


import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class ReelItemResDto(
    @SerializedName("description")
    val description: String,

    @SerializedName("image")
    val image: String?,

    @SerializedName("isLiked")
    val isLiked: Boolean = false,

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
) : Parcelable