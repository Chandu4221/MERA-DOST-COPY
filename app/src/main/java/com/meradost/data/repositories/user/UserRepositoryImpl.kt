package com.meradost.data.repositories.user

import com.meradost.data.models.searchUser.SearchUserReqDto
import com.meradost.data.models.searchUser.SearchUserResDto
import com.meradost.data.remote.RemoteDataSource
import com.meradost.data.remote.utils.NetworkResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteDataSource
) : UserRepository {
    private val TAG = this::class.java.simpleName

    // SEARCH USER
    override suspend fun searchUser(searchUserReqDto: SearchUserReqDto): Flow<NetworkResponse<SearchUserResDto, String>> {
        return flow {
            emit(NetworkResponse.Loading())
            try {
                val apiResponse = remoteDataSource.searchUser(searchUserReqDto)
                emit(NetworkResponse.Success(apiResponse))
            } catch (e: Exception) {
                emit(NetworkResponse.Error(error = e))
            }
        }
    }
}