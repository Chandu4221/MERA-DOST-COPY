package com.meradost.data.remote.dto.common


import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class UserResDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("role")
    val role: String? = null,

    @SerializedName("username")
    val username: String,

    @SerializedName("password")
    val password: String? = null,

    @SerializedName("email")
    val email: String,

    @SerializedName("photo")
    val photo: String? = null,

    @SerializedName("mobile")
    val mobile: String? = null,

    @SerializedName("fullName")
    val fullName: String? = null,

    @SerializedName("follower")
    val follower: List<Int> = emptyList(),

    @SerializedName("followersUserIds")
    val followersUserIds: List<Int> = emptyList(),
) : Parcelable