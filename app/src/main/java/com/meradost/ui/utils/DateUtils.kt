package com.meradost.ui.utils

import com.github.marlonlom.utilities.timeago.TimeAgo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun getDate(date: Date): String {
    val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val currentDate = dateFormatter.format(date)
    return currentDate
}

//fun formatTimeAgo(dateString: String): String {
//    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
//    val date = sdf.parse(dateString)
//    return TimeAgo.using(date.time)
//}

fun formatTimeAgo(dateString: String): String {
    val possibleDateFormats = listOf(
        "dd-MM-yyyy",
        "dd/MM/yyyy"
    )
    var parsedDate: Date? = null

    for (format in possibleDateFormats) {
        try {
            val sdf = SimpleDateFormat(format, Locale.getDefault())
            parsedDate = sdf.parse(dateString)
            if (parsedDate != null) break
        } catch (e: Exception) {
            // Ignore and try the next format
        }
    }

    return if (parsedDate != null) {
        TimeAgo.using(parsedDate.time)
    } else {
        "Invalid date"
    }
}
