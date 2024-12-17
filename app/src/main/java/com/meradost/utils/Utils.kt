package com.meradost.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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


fun getCurrentFormattedDate(): String {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val currentDate = Date()
    return dateFormat.format(currentDate)
}