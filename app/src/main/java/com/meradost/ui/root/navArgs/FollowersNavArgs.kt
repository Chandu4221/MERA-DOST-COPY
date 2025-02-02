package com.meradost.ui.root.navArgs

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class FollowersNavArgs(
    val username: String,
) : Parcelable