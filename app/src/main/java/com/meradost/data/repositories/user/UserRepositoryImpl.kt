package com.meradost.data.repositories.user

import com.meradost.config.AppConstants
import com.meradost.data.models.core.User
import com.meradost.data.models.searchUser.SearchUserReqDto
import com.meradost.data.remote.RemoteDataSource
import com.meradost.data.remote.dto.getReels.response.ReelItem
import com.meradost.data.remote.dto.postLike.response.PostLikeResponseDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.libs.dataStore.DataStoreManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteDataSource,
    private val dataStoreManager: DataStoreManager
) : UserRepository {
    private val TAG = this::class.java.simpleName

    // GET ALL REELS
    override suspend fun getReels(): Flow<NetworkResponse<List<ReelItem>, String>> {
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

    // LIST ALL USERS
    override suspend fun listUsers(): Flow<NetworkResponse<List<User>, String>> {
        return flow {
            emit(NetworkResponse.Loading())
            try {
                val apiResponse = remoteDataSource.listUsers()
                emit(NetworkResponse.Success(data = apiResponse))
            } catch (e: Exception) {
                emit(NetworkResponse.Error(error = e))
            }
        }
    }

    // POST LIKE
    override suspend fun postLike(reelId: Int): Flow<NetworkResponse<PostLikeResponseDto, String>> {
        return flow {
            emit(NetworkResponse.Loading())
            try {
                val userId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
                if (userId.isNullOrEmpty()) {
                    throw Exception("User is null")
                }
                val apiResponse = remoteDataSource.postLike(userId.toInt(), reelId)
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
        sharedOnSocial: RequestBody,
        location: RequestBody,
        tagPeople: RequestBody,
        userId: RequestBody
    ): Flow<NetworkResponse<ResponseBody, String>> = flow {
        emit(NetworkResponse.Loading())
        try {

            val response = remoteDataSource.postReel(
                image = image,
                reelName = reelName,
                date = date,
                description = description,
                sharedOnSocial = sharedOnSocial,
                location = location,
                tagPeople = tagPeople,
                userId = userId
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

    // USER DETAILS
    override suspend fun userDetails(username: String): Flow<NetworkResponse<User, String>> {
        return flow {
            emit(NetworkResponse.Loading())
            try {
                val apiResponse = remoteDataSource.userDetails(username)
                emit(NetworkResponse.Success(apiResponse))
            } catch (e: Exception) {
                emit(NetworkResponse.Error(error = e))
            }
        }
    }
}