package com.meradost.data.repositories.user

import com.meradost.data.models.core.User
import com.meradost.data.models.searchUser.SearchUserReqDto
import com.meradost.data.remote.RemoteDataSource
import com.meradost.data.remote.dto.getReels.response.GetReelsResponseDto
import com.meradost.data.remote.utils.NetworkResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteDataSource
) : UserRepository {
    private val TAG = this::class.java.simpleName

    // GET ALL REELS
    override suspend fun getReels(): Flow<NetworkResponse<GetReelsResponseDto, String>> {
        return flow {
            emit(NetworkResponse.Loading())
            try {
                val apiResponse = remoteDataSource.getAllReels()
                emit(NetworkResponse.Success(data = apiResponse))
            } catch (e: Exception) {
                emit(NetworkResponse.Error(error = e))
            }
        }
    }

    // POST REEL
    override suspend fun postReel(
        image: MultipartBody.Part,
        reelName: RequestBody,
        date: RequestBody,
        description: RequestBody,
        sharedOnSocial: RequestBody
    ): Flow<NetworkResponse<ResponseBody, String>> = flow {
        emit(NetworkResponse.Loading())
        try {
            val response = remoteDataSource.postReel(
                image,
                reelName,
                date,
                description,
                sharedOnSocial
            )
            if (response.isSuccessful) {
                emit(NetworkResponse.Success(data = response.body()!!))
            } else {
                emit(
                    NetworkResponse.Error(
                        errorData = response.message(),
                        error = Error("Something went wrong")
                    )
                )
            }
        } catch (e: IOException) {
            emit(NetworkResponse.Error(errorData = "Network error occurred", error = e))
        } catch (e: HttpException) {
            emit(NetworkResponse.Error(errorData = "HTTP error occurred", error = e))
        }
    }

    // SEARCH USER
    override suspend fun searchUser(searchUserReqDto: SearchUserReqDto): Flow<NetworkResponse<List<User>, String>> {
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