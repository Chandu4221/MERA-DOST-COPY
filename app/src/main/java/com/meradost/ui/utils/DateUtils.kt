package com.meradost.ui.utils

import java.text.SimpleDateFormat
import java.util.Date

fun getDate(date: Date): String {
    val dateFormatter = SimpleDateFormat("dd-MM-yyyy")
    val currentDate = dateFormatter.format(date)
    return currentDate
}