package com.meradost.data.models.searchUser


import com.google.gson.annotations.SerializedName

data class SearchUserReqDto(
    @SerializedName("Keyword")
    val keyword: String
)