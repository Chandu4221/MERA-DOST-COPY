package com.meradost.data.models.core


import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class User(
    @SerializedName("email")
    val email: String,

    @SerializedName("id")
    val id: Int,

    @SerializedName("mobile")
    val mobile: String?,

    @SerializedName("username")
    val username: String
) : Parcelable