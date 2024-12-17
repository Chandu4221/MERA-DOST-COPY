package com.meradost.ui.root.adapters.commentsAdapter

import com.meradost.data.remote.dto.common.UserResDto
import com.meradost.data.remote.dto.getComments.response.CommentItemResDto
import com.meradost.ui.utils.diffUtil.Identifiable

data class CommentItem(
    override val id: String,
    val content: String?,
    val date: String?,
    val postId: Int,
    val user: UserResDto
) : Identifiable {

    companion object {
        fun from(commentItemResDto: CommentItemResDto) = CommentItem(
            content = commentItemResDto.content,
            id = commentItemResDto.id.toString(),
            date = commentItemResDto.date,
            postId = commentItemResDto.postId,
            user = commentItemResDto.user
        )
    }
}