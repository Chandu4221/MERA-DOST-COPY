package com.meradost.data.models.token


import com.google.gson.annotations.SerializedName

data class TokenReqDto(
    @SerializedName("username")
    val username: String
)