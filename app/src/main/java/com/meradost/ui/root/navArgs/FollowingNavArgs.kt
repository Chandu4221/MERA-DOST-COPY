package com.meradost.ui.root.navArgs

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class FollowingNavArgs(
    val username: String,
) : Parcelable