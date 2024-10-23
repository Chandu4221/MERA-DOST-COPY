package com.meradost.data.remote.api

import com.meradost.data.models.login.LoginResDto
import com.meradost.data.models.token.TokenReqDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface MeraDostApi {
    // === L ===
    // LOGIN
    @Multipart
    @POST(ApiUrlConstants.LOGIN)
    suspend fun login(
        @Part("username") username: RequestBody,
        @Part("password") password: RequestBody
    ): LoginResDto

    // === R ===
    // REGISTER
    @Multipart
    @POST(ApiUrlConstants.REGISTER)
    suspend fun register(
        @Part("username") username: RequestBody,
        @Part("email") email: RequestBody,
        @Part("password") password: RequestBody,
        @Part photo: MultipartBody.Part
    ): String

    // === T ===
    // TOKEN
    @POST(ApiUrlConstants.TOKEN)
    suspend fun token(
        @Body tokenReqDto: TokenReqDto
    ): String

}