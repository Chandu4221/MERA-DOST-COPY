package com.meradost.data.repositories.user

import com.meradost.data.models.searchUser.SearchUserReqDto
import com.meradost.data.models.searchUser.SearchUserResDto
import com.meradost.data.remote.utils.NetworkResponse
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    // SEARCH USER
    suspend fun searchUser(searchUserReqDto: SearchUserReqDto): Flow<NetworkResponse<SearchUserResDto, String>>
}