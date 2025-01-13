package com.meradost.data.remote.dto.reelLikes.response


import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.meradost.ui.utils.diffUtil.Identifiable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ReelLikeItemResDto(
    @SerializedName("likeByUserPhoto")
    val likeByUserPhoto: String?,

    @SerializedName("likedreelimage")
    val likedReelImage: List<String> = emptyList(),

    @SerializedName("likeId")
    val likeId: Int,

    @SerializedName("likedByUserId")
    val likedByUserId: Int,

    @SerializedName("likedByUserName")
    val likedByUserName: String,

    @SerializedName("reelDescription")
    val reelDescription: String,

    @SerializedName("reelId")
    val reelId: Int?,

    @SerializedName("reelTitle")
    val reelTitle: String
) : Identifiable, Parcelable {
    override val id: String get() = likeId.toString()
}