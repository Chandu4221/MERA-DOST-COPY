package com.meradost.data.remote.dto.followers


import com.google.gson.annotations.SerializedName

data class FollowersResDtoItem(
    @SerializedName("fullName")
    val fullName: String,

    @SerializedName("userId")
    val userId: Int,

    @SerializedName("userPhoto")
    val userPhoto: String?,

    @SerializedName("username")
    val username: String
)