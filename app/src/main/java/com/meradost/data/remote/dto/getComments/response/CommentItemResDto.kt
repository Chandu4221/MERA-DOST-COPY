package com.meradost.data.remote.dto.getComments.response


import com.google.gson.annotations.SerializedName
import com.meradost.data.remote.dto.common.UserResDto

data class CommentItemResDto(
    @SerializedName("content")
    val content: String?,

    @SerializedName("date")
    val date: String?,

    @SerializedName("id")
    val id: Int,

    @SerializedName("postId")
    val postId: Int,

    @SerializedName("user")
    val user: UserResDto
)