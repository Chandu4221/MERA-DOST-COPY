package com.meradost.data.remote.dto.getUserDetails


import com.google.gson.annotations.SerializedName

data class GetUserDetailsResDto(
    @SerializedName("email")
    val email: String,

    @SerializedName("followersUserIds")
    val followersUserIds: List<Int>,

    @SerializedName("postCount")
    val postCount: Int,

    @SerializedName("token")
    val token: String,

    @SerializedName("user")
    val user: User,

    @SerializedName("user_Id")
    val userId: String,

    @SerializedName("username")
    val username: String,

    @SerializedName("photo")
    var photo: String?,

    @SerializedName("fullName")
    var fullName: String?,

    @SerializedName("mobile")
    var mobile: String?
)