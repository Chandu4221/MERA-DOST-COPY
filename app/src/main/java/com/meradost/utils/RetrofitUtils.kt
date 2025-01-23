package com.meradost.utils

import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

// Helper function to create RequestBody
fun createRequestBody(key: String, value: String?): RequestBody? {
//    return value?.let { RequestBody.create(key.toMediaTypeOrNull(), it) }
    return value?.toRequestBody(MultipartBody.FORM)
}
