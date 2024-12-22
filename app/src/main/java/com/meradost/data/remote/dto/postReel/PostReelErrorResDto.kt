package com.meradost.data.remote.dto.postReel


import com.google.gson.annotations.SerializedName

data class PostReelErrorResDto(
    @SerializedName("message")
    val message: String,
    @SerializedName("status")
    val status: Int,
    @SerializedName("timestamp")
    val timestamp: Long
)