package com.meradost.data.repositories.user

import com.meradost.data.models.core.User
import com.meradost.data.models.searchUser.SearchUserReqDto
import com.meradost.data.remote.dto.getReels.response.ReelItem
import com.meradost.data.remote.dto.postLike.response.PostLikeResponseDto
import com.meradost.data.remote.utils.NetworkResponse
import kotlinx.coroutines.flow.Flow
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody

interface UserRepository {
    // GET ALL REELS
    suspend fun getReels(): Flow<NetworkResponse<List<ReelItem>, String>>

    // LIST USERS
    suspend fun listUsers(): Flow<NetworkResponse<List<User>, String>>

    // POST LIKE
    suspend fun postLike(
        reelId: Int
    ): Flow<NetworkResponse<PostLikeResponseDto, String>>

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
    ): Flow<NetworkResponse<ResponseBody, String>>

    // SEARCH USER
    suspend fun searchUser(searchUserReqDto: SearchUserReqDto): Flow<NetworkResponse<List<User>, String>>

    // USER DETAILS
    suspend fun userDetails(username: String): Flow<NetworkResponse<User, String>>

}