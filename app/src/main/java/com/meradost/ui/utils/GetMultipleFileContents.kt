package com.meradost.ui.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContract

class GetMultipleFileContents : ActivityResultContract<Array<String>, List<Uri>>() {
    override fun createIntent(context: Context, input: Array<String>): Intent {
        return Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, input)
        }
    }

    override fun parseResult(resultCode: Int, intent: Intent?): List<Uri> {
        val clipData = intent?.clipData
        if (clipData != null) {
            return (0 until clipData.itemCount).map { clipData.getItemAt(it).uri }
        } else {
            intent?.data?.let { return listOf(it) }
        }
        return emptyList()
    }
}