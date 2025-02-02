package com.meradost.ui.root.adapters.followersAdapter

import com.meradost.data.remote.dto.followers.FollowersResDtoItem
import com.meradost.ui.utils.diffUtil.Identifiable

data class FollowerItem(
    override val id: String,
    val username: String,
    val userPhoto: String?,
    val fullName: String
) : Identifiable {
    companion object {
        fun fromFollowerResDto(followerResDto: FollowersResDtoItem): FollowerItem {
            return FollowerItem(
                id = followerResDto.userId.toString(),
                username = followerResDto.username,
                userPhoto = followerResDto.userPhoto,
                fullName = followerResDto.fullName
            )
        }
    }
}