package com.meradost.utils

import java.util.UUID

fun generateUniqueChatId(senderId: String, receiverId: String): String {
    val concatenatedId = if (senderId < receiverId) {
        "$senderId-$receiverId"
    } else {
        "$receiverId-$senderId"
    } // Generate a UUID based on the concatenated IDs
    val uuid = UUID.nameUUIDFromBytes(concatenatedId.toByteArray())
    return uuid.toString()
}