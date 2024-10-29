package com.meradost.ui.root.adapters.likesAdapter

import com.meradost.ui.utils.diffUtil.Identifiable

data class LikeItem(
    val authorName: String,
) : Identifiable {
    override val id: String get() = authorName
}
