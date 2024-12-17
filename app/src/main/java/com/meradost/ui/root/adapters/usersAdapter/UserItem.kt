package com.meradost.ui.root.adapters.usersAdapter

import android.os.Parcelable
import com.meradost.data.remote.dto.common.UserResDto
import com.meradost.ui.utils.diffUtil.Identifiable
import kotlinx.parcelize.Parcelize

@Parcelize
data class UserItem(
    val user: UserResDto,
) : Identifiable,Parcelable {
    override val id: String get() = user.id.toString()

    companion object {
        fun from(user: UserResDto) = UserItem(user)
    }
}
