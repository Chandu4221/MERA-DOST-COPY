package com.meradost.data.remote

import android.util.Log
import com.meradost.data.models.core.User
import com.meradost.data.models.login.LoginReqDto
import com.meradost.data.models.login.LoginResDto
import com.meradost.data.models.register.RegisterReqDto
import com.meradost.data.models.searchUser.SearchUserReqDto
import com.meradost.data.models.token.TokenReqDto
import com.meradost.data.remote.api.MeraDostApi
import com.meradost.data.remote.dto.getReels.response.ReelItem
import com.meradost.data.remote.dto.postLike.response.PostLikeResponseDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import javax.inject.Inject

/**
 *  THIS IS REMOTE DATA SOURCE CLASS IMPLEMENTATION
 *
 *  @param meraDostApi - MERADOST_API(THIS IS A INTERFACE AND ITS IMPLEMENTATION CLASS IS INJECTED BY DAGGER HILT)
 *
 *  @see MeraDostApi - INTERFACE FOR HANDLING API CALLS
 *  @see com.meradost.di.data.remote.ApiModule.providesMeraDostApi - RETROFIT INSTANCE FOR PROVIDING MERADOST API USED FOR HANDLING API CALLS
 * */
class RemoteDataSourceImpl @Inject constructor(
    private val meraDostApi: MeraDostApi
) : RemoteDataSource {
    // TAG
    private val TAG = this::class.java.simpleName

    // GET ALL REELS
    override suspend fun getAllReels(): List<ReelItem> {
        val allReelsResponse = meraDostApi.getReels()
        return allReelsResponse;
    }

    // LOGIN
    override suspend fun login(loginReqDto: LoginReqDto): LoginResDto {
        val usernameBody = loginReqDto.username.toRequestBody(MultipartBody.FORM)
        val passwordBody = loginReqDto.password.toRequestBody(MultipartBody.FORM)
        val apiResponse = meraDostApi.login(usernameBody, passwordBody);
        return apiResponse;
    }

    // LIST USERS
    override suspend fun listUsers(): List<User> {
        val apiResponse = meraDostApi.listUsers()
        return apiResponse
    }

    // POST LIKE
    override suspend fun postLike(userId: Int, reelId: Int): PostLikeResponseDto {
        val apiResponse = meraDostApi.likePost(userId, reelId)
        return apiResponse
    }

    //  REGISTER
    override suspend fun register(registerReqDto: RegisterReqDto): String {

        val usernameBody = registerReqDto.username.toRequestBody(MultipartBody.FORM)
        val emailBody = registerReqDto.email.toRequestBody(MultipartBody.FORM)
        val passwordBody = registerReqDto.password.toRequestBody(MultipartBody.FORM)
        Log.d(TAG, "REGISTER REQ: $registerReqDto")
        val apiResponse = meraDostApi.register(
            username = usernameBody,
            email = emailBody,
            password = passwordBody
        )
        return if (apiResponse.isSuccessful) {
            apiResponse.body()?.string() ?: "Unknown error"
        } else {
            "Registration failed: ${apiResponse.errorBody()?.string()}"
        }
    }

    // TOKEN
    override suspend fun token(tokenReqDto: TokenReqDto): String {
        val apiResponse = meraDostApi.token(tokenReqDto)
        return apiResponse
    }

    // USER SEARCH
    override suspend fun searchUser(searchUserReqDto: SearchUserReqDto): List<User> {
        val keywordBody = searchUserReqDto.keyword.toRequestBody(MultipartBody.FORM)
        val apiResponse = meraDostApi.searchUser(keyword = keywordBody)
        return apiResponse
    }

    override suspend fun postReel(
        image: MultipartBody.Part,
        reelName: RequestBody,
        date: RequestBody,
        description: RequestBody,
        sharedOnSocial: RequestBody,
        location: RequestBody,
        tagPeople: RequestBody,
        userId: RequestBody
    ): Response<ResponseBody> {

        return meraDostApi.postReel(
            image = image,
            reelName = reelName, date = date,
            description = description,
            sharedOnSocial = sharedOnSocial,
            location = location,
            tagPeople = tagPeople,
            userId = userId
        )
    }

    override suspend fun userDetails(username: String): User {
        val apiResponse =
            meraDostApi.userDetails(username = username.toRequestBody(MultipartBody.FORM))
        return apiResponse
    }
}