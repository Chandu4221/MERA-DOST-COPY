package com.meradost.ui.root.adapters.followingAdapter

import com.meradost.data.remote.dto.following.FollowingResDtoItem
import com.meradost.ui.utils.diffUtil.Identifiable

data class FollowingItem(
    override val id: String,
    val username: String,
    val userPhoto: String?,
    val fullName: String
) : Identifiable {
    companion object {
        fun fromFollowingResDto(followingResDto: FollowingResDtoItem): FollowingItem {
            return FollowingItem(
                id = followingResDto.userId.toString(),
                username = followingResDto.username,
                userPhoto = followingResDto.userPhoto,
                fullName = followingResDto.fullName
            )
        }
    }
}