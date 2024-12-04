package com.meradost.libs.base64Encoder

import android.util.Base64
import javax.inject.Inject

class Base64Encoder @Inject constructor() {
    fun encodeToBase64(input: String): String {
        return Base64.encodeToString(input.toByteArray(Charsets.UTF_8), Base64.DEFAULT)
    }
}