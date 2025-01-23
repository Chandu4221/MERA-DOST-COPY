package com.meradost.ui.root.navArgs

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ChatMessagesNavArgs(
    val userId: String,
    val username: String,
    val photo: String?
) : Parcelable
