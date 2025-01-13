package com.meradost.data.remote.dto.getReels.response


import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.meradost.ui.utils.diffUtil.Identifiable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ReelItemResDto(

    @SerializedName("isFollowing")
    val isFollowing:Boolean,

    @SerializedName("date")
    val date: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("username")
    val username: String,

    @SerializedName("reelName")
    val reelName: String,

    @SerializedName("reelId")
    val reelId: Int,

    @SerializedName("image")
    val image: String?,

    @SerializedName("photo")
    val photo: String?,

    @SerializedName("likeCount")
    val likeCount: Int,

    @SerializedName("isLiked")
    val isLiked: Boolean,

    @SerializedName("userId")
    val userId: String,

    @SerializedName("userPhoto")
    val userPhoto: String?
) : Parcelable, Identifiable {
    override val id: String
        get() = reelId.toString()
}