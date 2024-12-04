package com.meradost.data.firebaseModels

import com.meradost.ui.utils.diffUtil.Identifiable


data class UserFB(
    val discription: String,
    val followers: String,
    val following: String,
    val fullName: String,
    val posts: String,
    val profilePhoto: String,
    val userId: String,
    val username: String,
    val website: String
) : Identifiable {
    override val id: String
        get() = userId
}