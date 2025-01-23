package com.meradost.data.remote.dto.findByEmail


import com.google.gson.annotations.SerializedName

data class FindByEmailResDto(
    @SerializedName("email")
    val email: String,
    @SerializedName("token")
    val token: String,
    @SerializedName("userId")
    val userId: Int,
    @SerializedName("username")
    val username: String
)