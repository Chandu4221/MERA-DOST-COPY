package com.meradost.data.remote.dto.getUserDetails


import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("followerscount")
    val followerscount: Int,
    @SerializedName("followingcount")
    val followingcount: Int
)