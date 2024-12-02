package com.meradost.data.remote.dto.postLike.response


import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("email")
    val email: String,

    @SerializedName("id")
    val id: Int,

    @SerializedName("mobile")
    val mobile: String?,

    @SerializedName("password")
    val password: String,

    @SerializedName("role")
    val role: String?,

    @SerializedName("username")
    val username: String,

    @SerializedName("photo")
    val photo:String?
)