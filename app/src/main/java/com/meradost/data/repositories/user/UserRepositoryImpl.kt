package com.meradost.data.repositories.user

import com.google.gson.Gson
import com.meradost.config.AppConstants
import com.meradost.data.models.searchUser.SearchUserReqDto
import com.meradost.data.remote.RemoteDataSource
import com.meradost.data.remote.dto.common.UserResDto
import com.meradost.data.remote.dto.createComment.request.CreateCommentReqDto
import com.meradost.data.remote.dto.getComments.response.CommentItemResDto
import com.meradost.data.remote.dto.getReels.response.ReelItemResDto
import com.meradost.data.remote.dto.postLike.response.PostLikeResDto
import com.meradost.data.remote.dto.postReel.PostReelErrorResDto
import com.meradost.data.remote.dto.reelLikes.response.ReelLikeItemResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.logger.LoggerManager
import handleTokenRefresh
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteDataSource,
    private val dataStoreManager: DataStoreManager,
    private val gson: Gson,
    private val loggerManager: LoggerManager
) : UserRepository {
    private val TAG = this::class.java.simpleName

    override suspend fun testCrashlyticsLog() {
        val methodName = ::testCrashlyticsLog.name
        try {
            throw RuntimeException("This is a test crashlytics exception")
        } catch (e: Exception) {
            loggerManager.logException(className = TAG, methodName = methodName, exception = e)
        }
    }


    // GET COMMENTS BY POST ID
//    override suspend fun getCommentsByPostId(postId: String): Flow<NetworkResponse<List<CommentItemResDto>, String>> {
//        return flow {
//            emit(NetworkResponse.Loading())
//            try {
//                val apiResponse = remoteDataSource.getCommentsByPostId(postId)
//                emit(NetworkResponse.Success(data = apiResponse))
//            } catch (e: Exception) {
//                emit(NetworkResponse.Error(error = e))
//            }
//        }
//    }
    override suspend fun getCommentsByPostId(postId: String): Flow<NetworkResponse<List<CommentItemResDto>, String>> {
        return handleTokenRefresh(
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = { remoteDataSource.getCommentsByPostId(postId) }
        )
    }

    // GET REELS BY USER
//    override suspend fun getReelsByUser(userId: Int): Flow<NetworkResponse<List<UserReelsItemResDto>, String>> {
//        return flow {
//            emit(NetworkResponse.Loading())
//            try {
//                val apiResponse = remoteDataSource.getReelsByUser(userId)
//                emit(NetworkResponse.Success(data = apiResponse))
//            } catch (e: Exception) {
//                emit(NetworkResponse.Error(error = e))
//            }
//        }
//    }
    override suspend fun getReelsByUser(
        userId: Int,
        reelOwnerId: Int
    ): Flow<NetworkResponse<List<ReelItemResDto>, String>> {
        return handleTokenRefresh(
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = { remoteDataSource.getReelsByUser(userId, reelOwnerId) }
        )
    }

    // CREATE COMMENTS
//    override suspend fun createComment(commentReqDto: CreateCommentReqDto): Flow<NetworkResponse<CommentItemResDto, String>> {
//        return flow {
//            emit(NetworkResponse.Loading())
//            try {
//                val apiResponse = remoteDataSource.createComment(commentReqDto)
//                emit(NetworkResponse.Success(data = apiResponse))
//            } catch (e: Exception) {
//                emit(NetworkResponse.Error(error = e))
//            }
//        }
//    }
    override suspend fun createComment(commentReqDto: CreateCommentReqDto): Flow<NetworkResponse<CommentItemResDto, String>> {
        return handleTokenRefresh(
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = { remoteDataSource.createComment(commentReqDto) }
        )
    }
    // GET ALL REELS
//    override suspend fun getReels(): Flow<NetworkResponse<List<ReelItemResDto>, String>> {
//        return flow {
//            emit(NetworkResponse.Loading())
//            try {
//                val apiResponse = remoteDataSource.getAllReels()
//                emit(NetworkResponse.Success(data = apiResponse))
//            } catch (e: Exception) {
//                emit(NetworkResponse.Error(error = e))
//            }
//        }
//    }

    override suspend fun getReels(): Flow<NetworkResponse<List<ReelItemResDto>, String>> {
        return handleTokenRefresh(
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = { remoteDataSource.getAllReels() }
        )
    }

    // LIST ALL USERS
//    override suspend fun listUsers(): Flow<NetworkResponse<List<UserResDto>, String>> {
//        return flow {
//            emit(NetworkResponse.Loading())
//            try {
//                val apiResponse = remoteDataSource.listUsers()
//                emit(NetworkResponse.Success(data = apiResponse))
//            } catch (e: Exception) {
//                emit(NetworkResponse.Error(error = e))
//            }
//        }
//    }
    override suspend fun listUsers(): Flow<NetworkResponse<List<UserResDto>, String>> {
        return handleTokenRefresh(
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = { remoteDataSource.listUsers() }
        )
    }

    // POST LIKE
//    override suspend fun postLike(reelId: Int): Flow<NetworkResponse<PostLikeResDto, String>> {
//        return flow {
//            emit(NetworkResponse.Loading())
//            try {
//                val userId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
//                if (userId.isNullOrEmpty()) {
//                    throw Exception("User is null")
//                }
//                val apiResponse = remoteDataSource.postLike(userId.toInt(), reelId)
//                emit(NetworkResponse.Success(data = apiResponse))
//            } catch (e: Exception) {
//                emit(NetworkResponse.Error(error = e))
//            }
//        }
//    }
    override suspend fun postLike(reelId: Int): Flow<NetworkResponse<PostLikeResDto, String>> {
        val userId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
        if (userId.isNullOrEmpty()) {
            throw Exception("User is null")
        }
        return handleTokenRefresh(
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = {
                remoteDataSource.postLike(
                    userId = userId.toInt(),
                    reelId = reelId
                )
            }
        )
    }

    // POST REEL
    override suspend fun postReel(
        image: List<MultipartBody.Part>?,
        reelName: RequestBody,
        date: RequestBody,
        description: RequestBody,
        sharedOnSocial: RequestBody,
        location: RequestBody,
        tagPeople: RequestBody,
        userId: RequestBody
    ): Flow<NetworkResponse<ResponseBody, PostReelErrorResDto>> = flow {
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
                val errorBody = response.errorBody()?.string()
                val errorResponse: PostReelErrorResDto =
                    gson.fromJson(errorBody, PostReelErrorResDto::class.java)
                emit(
                    NetworkResponse.Error(errorData = errorResponse)
                )
            }
        } catch (e: IOException) {
            val errorData = PostReelErrorResDto(
                status = 0,
                message = "Network Error occurred",
                timestamp = System.currentTimeMillis()
            )
            emit(NetworkResponse.Error(error = e, errorData = errorData))
        } catch (e: HttpException) {
            val errorData = PostReelErrorResDto(
                status = e.code(),
                message = "HTTP error occurred: ${e.message}",
                timestamp = System.currentTimeMillis()
            )
            emit(NetworkResponse.Error(errorData = errorData, error = e))
        }
    }

    // SEARCH USER
//    override suspend fun searchUser(searchUserReqDto: SearchUserReqDto): Flow<NetworkResponse<List<UserResDto>, String>> {
//        return flow {
//            emit(NetworkResponse.Loading())
//            try {
//                val apiResponse = remoteDataSource.searchUser(searchUserReqDto)
//                emit(NetworkResponse.Success(apiResponse))
//            } catch (e: Exception) {
//                emit(NetworkResponse.Error(error = e))
//            }
//        }
//    }
    override suspend fun searchUser(searchUserReqDto: SearchUserReqDto): Flow<NetworkResponse<List<UserResDto>, String>> {
        return handleTokenRefresh(
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = { remoteDataSource.searchUser(searchUserReqDto) }
        )
    }

    // USER DETAILS
//    override suspend fun userDetails(username: String): Flow<NetworkResponse<UserResDto, String>> {
//        return flow {
//            emit(NetworkResponse.Loading())
//            try {
//                val apiResponse = remoteDataSource.userDetails(username)
//                emit(NetworkResponse.Success(apiResponse))
//            } catch (e: Exception) {
//                emit(NetworkResponse.Error(error = e))
//            }
//        }
//    }
    override suspend fun userDetails(username: String): Flow<NetworkResponse<UserResDto, String>> {
        return handleTokenRefresh(
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = { remoteDataSource.userDetails(username) }
        )
    }

    // UNLIKE POST
//    override suspend fun unlikePost(postId: Int): Flow<NetworkResponse<String, String>> {
//        return flow {
//            emit(NetworkResponse.Loading())
//            try {
//                val userId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
//                if (userId.isNullOrEmpty()) {
//                    throw Exception("User is null")
//                }
//                val apiResponse = remoteDataSource.unlikePost(userId.toInt(), postId)
//                emit(NetworkResponse.Success(data = apiResponse))
//            } catch (e: Exception) {
//                emit(NetworkResponse.Error(error = e))
//            }
//        }
//    }
    override suspend fun unlikePost(postId: Int): Flow<NetworkResponse<String, String>> {
        val userId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
        if (userId.isNullOrEmpty()) {
            throw Exception("User is null")
        }
        return handleTokenRefresh(
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = {
                remoteDataSource.unlikePost(
                    userId = userId.toInt(),
                    postId = postId
                )
            }
        )
    }

    // UPDATE USER
//    override suspend fun userUpdate(
//        photo: MultipartBody.Part,
//        username: RequestBody,
//        email: RequestBody,
//        password: RequestBody,
//        fullName: RequestBody,
//        mobileNumber: RequestBody
//    ): Flow<NetworkResponse<UserResDto, String>> {
//        return flow {
//            emit(NetworkResponse.Loading())
//            try {
//                val userId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
//                if (userId.isNullOrEmpty()) {
//                    throw Exception("User is null")
//                }
//                val response = remoteDataSource.updateUser(
//                    photo = photo,
//                    username = username,
//                    email = email,
//                    password = password,
//                    fullName = fullName,
//                    mobileNumber = mobileNumber,
//                    userId = userId.toRequestBody("text/plain".toMediaTypeOrNull())
//                )
//                emit(NetworkResponse.Success(data = response))
//            } catch (e: Exception) {
//                emit(NetworkResponse.Error(error = e))
//            }
//        }
//    }
    override suspend fun userUpdate(
        photo: MultipartBody.Part?,
        username: RequestBody?,
        email: RequestBody?,
        fullName: RequestBody?,
        mobileNumber: RequestBody?
    ): Flow<NetworkResponse<UserResDto, String>> {
        val userId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
        if (userId.isNullOrEmpty()) {
            throw Exception("User is null")
        }
        return handleTokenRefresh(
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = {
                remoteDataSource.updateUser(
                    photo = photo,
                    username = username,
                    email = email,
                    fullName = fullName,
                    mobileNumber = mobileNumber,
                    userId = userId.toRequestBody("text/plain".toMediaTypeOrNull())
                )
            }
        )
    }

    // REEL LIKE
    override suspend fun reelLikes(): Flow<NetworkResponse<List<ReelLikeItemResDto>, String>> {
        val userId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
        if (userId.isNullOrEmpty()) {
            throw Exception("User is null")
        }
        return handleTokenRefresh(
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = {
                remoteDataSource.reelLikes(userId.toInt())
            }
        )
    }
}