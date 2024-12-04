package com.meradost.data.firebaseModels

import com.meradost.ui.utils.diffUtil.Identifiable
import java.util.UUID


data class ChatFB(
    val isseen: Boolean = false,
    val message: String = "",
    val `receiver`: String = "",
    val sender: String = "",
    override val id: String = UUID.randomUUID().toString()
) : Identifiable