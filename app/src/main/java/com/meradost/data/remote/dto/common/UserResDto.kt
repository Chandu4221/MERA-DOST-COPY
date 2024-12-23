package com.meradost.data.remote.dto.common


import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class UserResDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("role")
    val role: String?,

    @SerializedName("username")
    val username: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("photo")
    val photo: String?,

    @SerializedName("mobile")
    val mobile: String?,

    @SerializedName("fullName")
    val fullName: String,

    @SerializedName("follower")
    val follower: List<Int>,

    @SerializedName("followersUserIds")
    val followersUserIds: List<Int>,
) : Parcelable