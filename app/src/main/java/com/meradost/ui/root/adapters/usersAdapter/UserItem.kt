package com.meradost.ui.root.adapters.usersAdapter

import android.os.Parcelable
import com.meradost.data.remote.dto.common.UserResDto
import com.meradost.ui.utils.diffUtil.Identifiable
import kotlinx.parcelize.Parcelize

@Parcelize
data class UserItem(
    override val id: String,
    val role: String?,
    val username: String,
    val password: String?,
    val email: String,
    val photo: String?,
    val mobile: String?,
    val fullName: String?,
    val follower: List<Int>? = null,
    val followersUserIds: List<Int>? = null,
) : Identifiable, Parcelable {

    companion object {
        fun fromUserResToUserItem(user: UserResDto) = UserItem(
            id = user.id.toString(),
            role = user.role,
            username = user.username,
            password = user.password,
            email = user.email,
            photo = user.photo,
            mobile = user.mobile,
            fullName = user.fullName,
            follower = user.follower,
            followersUserIds = user.followersUserIds
        )
    }
}
