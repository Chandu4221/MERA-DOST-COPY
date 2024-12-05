package com.meradost.data.remote

import com.meradost.data.models.core.User
import com.meradost.data.models.login.LoginReqDto
import com.meradost.data.models.login.LoginResDto
import com.meradost.data.models.register.RegisterReqDto
import com.meradost.data.models.searchUser.SearchUserReqDto
import com.meradost.data.models.token.TokenReqDto
import com.meradost.data.remote.dto.getReels.response.ReelItem
import com.meradost.data.remote.dto.postLike.response.PostLikeResponseDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response

interface RemoteDataSource {
    // GET_ALL_REELS
    suspend fun getAllReels(): List<ReelItem>

    // LOGIN
    suspend fun login(loginReqDto: LoginReqDto): LoginResDto

    // LIST USERS
    suspend fun listUsers(): List<User>

    // POST LIKE
    suspend fun postLike(userId: Int, reelId: Int): PostLikeResponseDto

    // REGISTER
    suspend fun register(registerReqDto: RegisterReqDto): String

    // TOKEN
    suspend fun token(tokenReqDto: TokenReqDto): String

    // SEARCH USER
    suspend fun searchUser(searchUserReqDto: SearchUserReqDto): List<User>

    // POST REEL
    suspend fun postReel(
        image: MultipartBody.Part,
        reelName: RequestBody,
        date: RequestBody,
        description: RequestBody,
        sharedOnSocial: RequestBody,
        location: RequestBody,
        tagPeople: RequestBody,
        userId: RequestBody
    ): Response<ResponseBody>


    // USER DETAILS
    suspend fun userDetails(username: String): User
}