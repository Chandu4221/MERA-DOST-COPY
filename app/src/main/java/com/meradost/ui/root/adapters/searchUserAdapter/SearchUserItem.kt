package com.meradost.ui.root.adapters.searchUserAdapter

import com.meradost.data.models.core.User
import com.meradost.ui.utils.diffUtil.Identifiable

data class SearchUserItem(
    val user: User,
) : Identifiable {
    override val id: String get() = user.id.toString()


    companion object {
        fun from(user: User) = SearchUserItem(user)
    }
}
