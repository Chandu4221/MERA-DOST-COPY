package com.meradost.ui.root.adapters.postAdapter

import com.meradost.ui.root.adapters.postContentAdapter.PostContent
import com.meradost.ui.utils.diffUtil.Identifiable

/**
 * EVERY ADAPTER ITEM SHOULD IMPLEMENT THE IDENTIFIABLE INTERFACE
 * @see Identifiable :- Interface which has a unique identifier for each item
 * */
data class PostItem(
    val authorName: String,
    val content: List<PostContent>
) : Identifiable {
    override val id: String get() = authorName
}