package com.meradost.data.models.core


import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("email")
    val email: String,

    @SerializedName("id")
    val id: Int,

    @SerializedName("mobile")
    val mobile: String?,

    @SerializedName("username")
    val username: String
)