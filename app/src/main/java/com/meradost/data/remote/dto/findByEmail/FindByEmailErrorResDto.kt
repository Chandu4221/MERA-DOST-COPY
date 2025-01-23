package com.meradost.data.remote.dto.findByEmail


import com.google.gson.annotations.SerializedName

data class FindByEmailErrorResDto(
    @SerializedName("message")
    val message: String
)