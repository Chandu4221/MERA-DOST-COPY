package com.meradost.data.remote.dto.common

import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okio.BufferedSink
import java.io.File
import java.io.FileInputStream

class ProgressReqBody(
    private val file: File,
    private val contentType: String,
    private val progressCallback: (percentage: Int) -> Unit = {}
) : RequestBody() {

    companion object {
        private const val BUFFER_SIZE = 8192 // 8KB - Optimal for large file uploads
    }

    override fun contentType(): MediaType? {
        return contentType.toMediaTypeOrNull()
    }

    override fun contentLength(): Long {
        return file.length()
    }

    override fun writeTo(sink: BufferedSink) {
        val fileLength = file.length()
        val buffer = ByteArray(BUFFER_SIZE)
        var uploaded = 0L

        FileInputStream(file).use { inputStream ->
            var read: Int
            while (inputStream.read(buffer).also { read = it } != -1) {
                sink.write(buffer, 0, read)
                uploaded += read
                // Calculate percentage with 1% granularity
                val progress = (uploaded * 100 / fileLength).toInt().coerceIn(0, 100)
                progressCallback(progress)
            }
        }
    }
}

// Extension function for cleaner usage
fun File.asProgressRequestBody(
    contentType: String,
    progressCallback: (Int) -> Unit
): ProgressReqBody {
    return ProgressReqBody(this, contentType, progressCallback)
}