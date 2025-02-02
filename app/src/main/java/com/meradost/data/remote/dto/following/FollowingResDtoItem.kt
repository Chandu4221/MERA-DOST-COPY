package com.meradost.data.remote.dto.following


import com.google.gson.annotations.SerializedName

data class FollowingResDtoItem(
    @SerializedName("fullName")
    val fullName: String,

    @SerializedName("userId")
    val userId: Int,

    @SerializedName("userPhoto")
    val userPhoto: String?,

    @SerializedName("username")
    val username: String
)