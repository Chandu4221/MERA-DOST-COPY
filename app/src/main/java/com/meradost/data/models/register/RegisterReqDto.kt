package com.meradost.data.models.register

import com.google.gson.annotations.SerializedName

data class RegisterReqDto(
    @SerializedName("username")
    val username: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("fullName")
    val fullName: String,

    @SerializedName("mobile")
    val mobile: String,

    @SerializedName("token")
    val fcmToken: String?

)