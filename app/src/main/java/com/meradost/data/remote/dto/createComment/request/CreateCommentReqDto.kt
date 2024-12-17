package com.meradost.data.remote.dto.createComment.request


import com.google.gson.annotations.SerializedName

data class CreateCommentReqDto(
    @SerializedName("content")
    val content: String,
    @SerializedName("date")
    val date: String,
    @SerializedName("postId")
    val postId: String
)