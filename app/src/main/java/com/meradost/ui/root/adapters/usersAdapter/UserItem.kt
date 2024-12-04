package com.meradost.ui.root.adapters.usersAdapter

import android.os.Parcelable
import com.meradost.data.models.core.User
import com.meradost.ui.utils.diffUtil.Identifiable
import kotlinx.parcelize.Parcelize

@Parcelize
data class UserItem(
    val user: User,
) : Identifiable,Parcelable {
    override val id: String get() = user.id.toString()

    companion object {
        fun from(user: User) = UserItem(user)
    }
}
