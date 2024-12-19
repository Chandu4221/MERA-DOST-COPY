package com.meradost.data.remote.dto.userReels.response


import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.meradost.data.remote.dto.common.UserResDto
import com.meradost.ui.utils.diffUtil.Identifiable
import kotlinx.parcelize.Parcelize
import java.util.UUID

@Parcelize
data class UserReelsItemResDto(
    @SerializedName("description")
    val description: String,

    @SerializedName("image")
    val image: String?,

    @SerializedName("likesCount")
    val likesCount: Int?,

    @SerializedName("reelId")
    val reelId: Int,

    @SerializedName("reelName")
    val reelName: String,

    @SerializedName("user")
    val user: UserResDto,

    @SerializedName("date")
    val date: String,

    @SerializedName("sharedonsocial")
    val sharedOnSocial: Boolean,

    @SerializedName("location")
    val location: String,

    @SerializedName("postCount")
    val postCount: Int?,

    @SerializedName("postId")
    val postId: Int?,

//    @SerializedName("posts")
//    val posts: List<Any>,

    @SerializedName("tagpeople")
    val tagPeople: List<String>,

    @SerializedName("video")
    val video: String?,
) : Identifiable, Parcelable {
    override val id: String
        get() = UUID.randomUUID().toString()
}