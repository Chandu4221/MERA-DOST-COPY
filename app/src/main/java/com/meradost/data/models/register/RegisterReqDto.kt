package com.meradost.data.models.register

import com.google.gson.annotations.SerializedName

data class RegisterReqDto(
    @SerializedName("username")
    val username: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("mobile")
    val mobile: String,

    @SerializedName("fullName")
    val fullName: String
)