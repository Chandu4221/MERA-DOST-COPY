package com.meradost.data.models.login

import com.google.gson.annotations.SerializedName

data class LoginReqDto(
    @SerializedName("username")
    val username: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("token")
    val fcmToken: String?
)
