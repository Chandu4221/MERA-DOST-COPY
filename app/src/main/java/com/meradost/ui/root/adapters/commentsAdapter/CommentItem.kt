package com.meradost.ui.root.adapters.commentsAdapter

import com.meradost.ui.utils.diffUtil.Identifiable

data class CommentItem(
    val comment: String
) : Identifiable {
    override val id: String
        get() = comment
}