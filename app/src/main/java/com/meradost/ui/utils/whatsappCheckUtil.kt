package com.meradost.ui.utils

import android.content.Context
import android.content.Intent
import android.net.Uri

fun isWhatsAppNumber(context: Context, phoneNumber: String): Boolean {
    return try {
        val uri = "https://api.whatsapp.com/send?phone=$phoneNumber"
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse(uri)
            setPackage("com.whatsapp")
        }
        // Check if WhatsApp can handle the intent
        intent.resolveActivity(context.packageManager) != null
    } catch (e: Exception) {
        e.printStackTrace()
        false // Return false if any error occurs
    }
}
