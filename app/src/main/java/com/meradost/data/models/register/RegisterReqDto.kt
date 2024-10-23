package com.meradost.data.models.register

import java.io.File

data class RegisterReqDto(
    val username: String,
    val password: String,
    val email: String,
    val photo: File
)