package com.meradost.ui.utils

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
//
//fun formatTimeAgo(dateString: String): String {
//    val possibleDateFormats = listOf(
//        "dd-MM-yyyy",
//        "dd/MM/yyyy"
//    )
//    var parsedDate: Date? = null
//
//    for (format in possibleDateFormats) {
//        try {
//            val sdf = SimpleDateFormat(format, Locale.getDefault())
//            sdf.timeZone = TimeZone.getDefault()
//            parsedDate = sdf.parse(dateString)
//            if (parsedDate != null) break
//        } catch (e: Exception) {
//            // Ignore and try the next format
//        }
//    }
//
//    return if (parsedDate != null) {
//        TimeAgo.using(parsedDate.time)
//    } else {
//        "Invalid date"
//    }
//}

//fun formatTimeAgo(dateString: String?, timeAgoFormatter: (Long) -> String): String {
//    return if (dateString != null) {
//        val timeInMillis = dateString.toLongOrNull()
//        if (timeInMillis != null) {
//            timeAgoFormatter(timeInMillis)
//        } else {
//            "Invalid date"
//        }
//    } else {
//        "No date available"
//    }
//}

fun formatTimeAgo(dateString: String?, timeAgoFormatter: (Long) -> String): String {
    return if (dateString != null) {
        val timeInMillis = dateString.toLongOrNull()
        if (timeInMillis != null) {
            timeAgoFormatter(timeInMillis)
        } else {
            // Try parsing as date in "dd/MM/yyyy" format
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            try {
                val date = dateFormat.parse(dateString)
                val outputDateFormat = SimpleDateFormat("dd-MMM-yy", Locale.getDefault())
                outputDateFormat.format(date)
            } catch (e: Exception) {
                dateString // Fallback to original date string if parsing fails
            }
        }
    } else {
        "No date available"
    }
}





