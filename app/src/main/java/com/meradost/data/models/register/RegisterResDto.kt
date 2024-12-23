package com.meradost.data.models.register


import com.google.gson.annotations.SerializedName

data class RegisterResDto(
    @SerializedName("email")
    val email: String,

    @SerializedName("followersUserIds")
    val followersUserIds: List<Int>,

    @SerializedName("fullName")
    val fullName: String,

    @SerializedName("token")
    val token: String,

    @SerializedName("user_Id")
    val userId: String,

    @SerializedName("username")
    val username: String
)