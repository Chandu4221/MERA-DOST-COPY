package com.meradost.data.remote.api

import com.meradost.data.models.login.LoginResDto
import com.meradost.data.models.searchUser.SearchUserResDto
import com.meradost.data.models.token.TokenReqDto
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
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
    ): Response<ResponseBody>

    // === T ===
    // TOKEN
    @POST(ApiUrlConstants.TOKEN)
    suspend fun token(
        @Body tokenReqDto: TokenReqDto
    ): String

    // === U ===
    @GET(ApiUrlConstants.SEARCH_USER)
    @Multipart
    suspend fun searchUser(
        @Part("keyword") keyword: RequestBody
    ): SearchUserResDto
}