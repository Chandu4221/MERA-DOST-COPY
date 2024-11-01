package com.meradost.ui.root.adapters.usersAdapter

import com.meradost.data.models.core.User
import com.meradost.ui.utils.diffUtil.Identifiable

data class UserItem(
    val user: User,
) : Identifiable {
    override val id: String get() = user.id.toString()


    companion object {
        fun from(user: User) = UserItem(user)
    }
}
