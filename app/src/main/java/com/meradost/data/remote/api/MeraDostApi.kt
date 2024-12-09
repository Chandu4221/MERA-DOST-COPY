package com.meradost.data.remote.api

import com.meradost.data.models.core.User
import com.meradost.data.models.login.LoginResDto
import com.meradost.data.models.token.TokenReqDto
import com.meradost.data.remote.dto.getReels.response.ReelItem
import com.meradost.data.remote.dto.postLike.response.PostLikeResponseDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface MeraDostApi {
    // === G ===
    // GET REELS
    @GET(ApiUrlConstants.GET_REELS)
    suspend fun getReels(): List<ReelItem>

    @Multipart
    @POST(ApiUrlConstants.POST_LIKE)
    suspend fun likePost(
        @Part("user_id") userId: Int,
        @Part("reel_id") reelId: Int
    ): PostLikeResponseDto

    // === L ===
    // LOGIN
    @Multipart
    @POST(ApiUrlConstants.LOGIN)
    suspend fun login(
        @Part("username") username: RequestBody,
        @Part("password") password: RequestBody
    ): LoginResDto

    // LIST USERS
    @GET(ApiUrlConstants.LIST_USERS)
    suspend fun listUsers(): List<User>

    // === P ===
    // POST REEL
    @Multipart
    @POST(ApiUrlConstants.POST_REEL)
    suspend fun postReel(
        @Part image: MultipartBody.Part,
        @Part("reelName") reelName: RequestBody,
        @Part("date") date: RequestBody,
        @Part("description") description: RequestBody,
        @Part("sharedonsocial") sharedOnSocial: RequestBody,
        @Part("location") location: RequestBody,
        @Part("tagpeople") tagPeople: RequestBody,
        @Part("user_Id") userId: RequestBody,
    ): Response<ResponseBody>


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
    @POST(ApiUrlConstants.SEARCH_USER)
    @Multipart
    suspend fun searchUser(
        @Part("keyword") keyword: RequestBody
    ): List<User>

    @Multipart
    @POST(ApiUrlConstants.USER_DETAILS)
    suspend fun userDetails(
        @Part("username") username: RequestBody
    ): User

}