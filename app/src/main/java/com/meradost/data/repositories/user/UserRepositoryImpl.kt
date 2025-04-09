package com.meradost.data.repositories.user

import com.google.gson.Gson
import com.meradost.BuildConfig.BASE_URL
import com.meradost.config.AppConstants
import com.meradost.data.models.searchUser.SearchUserReqDto
import com.meradost.data.remote.RemoteDataSource
import com.meradost.data.remote.api.MeraDostApi
import com.meradost.data.remote.dto.common.UserResDto
import com.meradost.data.remote.dto.createComment.request.CreateCommentReqDto
import com.meradost.data.remote.dto.findByEmail.FindByEmailErrorResDto
import com.meradost.data.remote.dto.findByEmail.FindByEmailResDto
import com.meradost.data.remote.dto.followers.FollowersResDtoItem
import com.meradost.data.remote.dto.following.FollowingResDtoItem
import com.meradost.data.remote.dto.getComments.response.CommentItemResDto
import com.meradost.data.remote.dto.getReels.response.ReelItemResDto
import com.meradost.data.remote.dto.getUserDetails.GetUserDetailsResDto
import com.meradost.data.remote.dto.postLike.response.PostLikeResDto
import com.meradost.data.remote.dto.postReel.PostReelErrorResDto
import com.meradost.data.remote.dto.reelLikes.response.ReelLikeItemResDto
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.localStore.LocalStoreManager
import com.meradost.libs.logger.LoggerManager
import com.meradost.ui.root.adapters.syncContactsAdapter.SyncContactItem
import handleTokenRefresh
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteDataSource,
    private val dataStoreManager: DataStoreManager,
    private val localStoreManager: LocalStoreManager,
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
    override suspend fun getCommentsByPostId(postId: String): Flow<NetworkResponse<List<CommentItemResDto>, String>> {
        val methodName = ::getCommentsByPostId.name
        return handleTokenRefresh(
            gson = gson,
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = { remoteDataSource.getCommentsByPostId(postId) },
            errorClass = String::class.java,
            loggerManager = loggerManager,
            className = TAG,
            methodName = methodName
        )
    }

    // GET REELS BY USER
    override suspend fun getReelsByUser(
        userId: Int,
        reelOwnerId: Int
    ): Flow<NetworkResponse<List<ReelItemResDto>, String>> {
        val methodName = ::getReelsByUser.name
        return handleTokenRefresh(
            gson = gson,
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = { remoteDataSource.getReelsByUser(userId, reelOwnerId) },
            errorClass = String::class.java,
            loggerManager = loggerManager,
            className = TAG,
            methodName = methodName
        )
    }

    // CREATE COMMENTS
    override suspend fun createComment(commentReqDto: CreateCommentReqDto): Flow<NetworkResponse<CommentItemResDto, String>> {
        val methodName = ::createComment.name
        return handleTokenRefresh(
            gson = gson,
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = { remoteDataSource.createComment(commentReqDto) },
            errorClass = String::class.java,
            loggerManager = loggerManager,
            className = TAG,
            methodName = methodName
        )
    }

    // GET ALL REELS
    override suspend fun getReels(): Flow<NetworkResponse<List<ReelItemResDto>, String>> {
        val methodName = ::getReels.name
        return handleTokenRefresh(
            gson = gson,
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = { remoteDataSource.getAllReels() },
            errorClass = String::class.java,
            loggerManager = loggerManager,
            className = TAG,
            methodName = methodName
        )
    }

    // LIST ALL USERS
    override suspend fun listUsers(): Flow<NetworkResponse<List<UserResDto>, String>> {
        val methodName = ::listUsers.name
        return handleTokenRefresh(
            gson = gson,
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = { remoteDataSource.listUsers() },
            errorClass = String::class.java,
            loggerManager = loggerManager,
            className = TAG,
            methodName = methodName
        )
    }

    // POST LIKE
    override suspend fun postLike(reelId: Int): Flow<NetworkResponse<PostLikeResDto, String>> {
        val methodName = ::postLike.name
        val userId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
        if (userId.isNullOrEmpty()) {
            throw Exception("User is null")
        }
        return handleTokenRefresh(
            gson = gson,
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = {
                remoteDataSource.postLike(
                    userId = userId.toInt(),
                    reelId = reelId
                )
            },
            errorClass = String::class.java,
            loggerManager = loggerManager,
            className = TAG,
            methodName = methodName
        )
    }

    // POST REEL
    override suspend fun postReel(
        images: List<MultipartBody.Part>,
        reelName: RequestBody,
        date: RequestBody,
        description: RequestBody,
        sharedOnSocial: RequestBody,
        location: RequestBody,
        tagPeople: RequestBody,
        userId: RequestBody,
    ): Flow<NetworkResponse<ResponseBody, PostReelErrorResDto>> = flow {
        val methodName = ::postReel.name
        emit(NetworkResponse.Loading())

        try {
            val response = remoteDataSource.postReel(
                images = images,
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
                // val errorBody = response.errorBody()?.string()
//                val errorResponse: PostReelErrorResDto =
//                    gson.fromJson(errorBody, PostReelErrorResDto::class.java)
                val errorData = PostReelErrorResDto(
                    status = 0,
                    message = "Something went wrong",
                    timestamp = System.currentTimeMillis()
                )
                emit(NetworkResponse.Error(errorData = errorData))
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
    override suspend fun searchUser(searchUserReqDto: SearchUserReqDto): Flow<NetworkResponse<List<UserResDto>, String>> {
        val methodName = ::searchUser.name
        return handleTokenRefresh(
            gson = gson,
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = { remoteDataSource.searchUser(searchUserReqDto) },
            errorClass = String::class.java,
            loggerManager = loggerManager,
            className = TAG,
            methodName = methodName
        )
    }

    // USER DETAILS
    override suspend fun userDetails(username: String): Flow<NetworkResponse<GetUserDetailsResDto, String>> {
        val methodName = ::userDetails.name
        return handleTokenRefresh(
            gson = gson,
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = { remoteDataSource.userDetails(username) },
            errorClass = String::class.java,
            loggerManager = loggerManager,
            className = TAG,
            methodName = methodName
        )
    }

    // GET CURRENT LOGGED IN USER DETAILS
    override suspend fun getCurrentUserDetails(): Flow<NetworkResponse<GetUserDetailsResDto, String>> {
        val methodName = ::getCurrentUserDetails.name
        return handleTokenRefresh(
            gson = gson,
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = {
                val username = dataStoreManager.getStringPreferenceKey(AppConstants.USERNAME_KEY)
                if (username.isNullOrEmpty()) {
                    throw Exception("User is null")
                }
                val response = remoteDataSource.userDetails(username = username)
                // STORE FOLLOWERS
                val followers = gson.toJson(response.followersUserIds)
                dataStoreManager.saveStringPreferenceKey(
                    key = AppConstants.FOLLOWERS_IDS_KEY,
                    value = followers
                )
                response
            },
            errorClass = String::class.java,
            loggerManager = loggerManager,
            className = TAG,
            methodName = methodName
        )
    }

    // UNLIKE POST
    override suspend fun unlikePost(postId: Int): Flow<NetworkResponse<String, String>> {
        val methodName = ::unlikePost.name
        val userId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
        if (userId.isNullOrEmpty()) {
            throw Exception("User is null")
        }
        return handleTokenRefresh(
            gson = gson,
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = {
                remoteDataSource.unlikePost(
                    userId = userId.toInt(),
                    postId = postId
                )
            },
            errorClass = String::class.java,
            loggerManager = loggerManager,
            className = TAG,
            methodName = methodName
        )
    }

    // UPDATE USER
    override suspend fun userUpdate(
        photo: MultipartBody.Part?,
        userDetails: Map<String, RequestBody>
    ): Flow<NetworkResponse<UserResDto, String>> {
        val methodName = ::userUpdate.name
        return handleTokenRefresh(
            gson = gson,
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = {
                remoteDataSource.updateUser(
                    photo = photo,
                    userDetails = userDetails
                )
            },
            errorClass = String::class.java,
            loggerManager = loggerManager,
            className = TAG,
            methodName = methodName
        )
    }

    // USER UPDATE WITH TOKEN
    override suspend fun userUpdateWithAuthToken(
        authToken: String,
        photo: MultipartBody.Part?,
        userDetails: Map<String, RequestBody>
    ): Flow<NetworkResponse<UserResDto, String>> {
        return flow {
            emit(NetworkResponse.Loading())
            try {
                // CREATE OK HTTP CLIENT
                val okHttpClient = OkHttpClient.Builder().addInterceptor { chain ->
                    val requestBuilder = chain.request().newBuilder()
                    requestBuilder.addHeader("Authorization", "Bearer $authToken")
                    chain.proceed(requestBuilder.build())
                }.build()

                // CREATE RETROFIT INSTANCE WITH OKHTTP CLIENT
                val retrofit = Retrofit.Builder()
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(okHttpClient)
                    .baseUrl(BASE_URL)
                    .build()

                // CREATE INSTANCE OF THE MERA DOST API
                val api = retrofit.create(MeraDostApi::class.java)

                // MAKE USER UPDATE API CALL
                val response = api.userUpdate(photo = photo, userDetails = userDetails)

                // EMIT SUCCESS RESPONSE
                emit(NetworkResponse.Success(data = response))
            } catch (e: HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                val errorResponse = Gson().fromJson(errorBody, String::class.java)
                emit(
                    NetworkResponse.Error(
                        error = e,
                        errorData = errorResponse ?: "An unknown HTTP error occurred"
                    )
                )
            } catch (e: Exception) {
                emit(
                    NetworkResponse.Error(
                        error = e,
                        errorData = "An unknown error occurred: ${e.message}"
                    )
                )
            }
        }
    }

    // REEL LIKE
    override suspend fun reelLikes(): Flow<NetworkResponse<List<ReelLikeItemResDto>, String>> {
        val methodName = ::reelLikes.name
        val userId = dataStoreManager.getStringPreferenceKey(AppConstants.USER_ID_KEY)
        if (userId.isNullOrEmpty()) {
            throw Exception("User is null")
        }
        return handleTokenRefresh(
            gson = gson,
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = {
                remoteDataSource.reelLikes(userId.toInt())
            },
            errorClass = String::class.java,
            loggerManager = loggerManager,
            className = TAG,
            methodName = methodName
        )
    }

    // FOLLOW
    override suspend fun follow(followUserId: Int): Flow<NetworkResponse<String, String>> {
        val methodName = ::follow.name
        return handleTokenRefresh(
            gson = gson,
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = {
                remoteDataSource.follow(followUserId)
            },
            errorClass = String::class.java,
            loggerManager = loggerManager,
            className = TAG,
            methodName = methodName
        )
    }

    // UNFOLLOW
    override suspend fun unfollow(followUserId: Int): Flow<NetworkResponse<String, String>> {
        val methodName = ::unfollow.name
        return handleTokenRefresh(
            gson = gson,
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = {
                remoteDataSource.unfollow(followUserId)
            },
            errorClass = String::class.java,
            loggerManager = loggerManager,
            className = TAG,
            methodName = methodName
        )
    }

    // SYNC CONTACTS VERIFY
    override suspend fun syncContacts(phoneNumbers: List<String>): Flow<NetworkResponse<Map<String, String>, String>> {
        val methodName = ::syncContacts.name
        return handleTokenRefresh(
            gson = gson,
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = {
                val result = remoteDataSource.syncContacts(phoneNumbers = phoneNumbers)
                val contactsList = result.map {
                    val contactListItemKey = it.key.split(":")
                    val concatListItemValue = it.value.split(",")
                    /**
                     * {
                     *     "sree:1111111111": "9,Sreenu,phote.jpg",
                     *     "vade:(222) 222-2222": "User Not found",
                     *     "sedds:(333) 333-3333":"mamdi,user.jpg"
                     * }
                     * */

                    SyncContactItem(
                        name = if (concatListItemValue[0] == "User Not found") {
                            contactListItemKey[0]
                        } else {
                            concatListItemValue[1]
                        },
                        phoneNumber = contactListItemKey[1],
                        inviteStatus = if (concatListItemValue[0] == "User Not found") {
                            "User Not found"
                        } else {
                            null
                        },
                        contactUserImage = concatListItemValue.takeIf { it.size > 1 }?.getOrNull(2),
                        userId = if (concatListItemValue[0] == "User Not found") {
                            null
                        } else {
                            concatListItemValue[0]
                        }
                    )
                }
                localStoreManager.updateAllSyncContacts(syncContactItems = contactsList)
                result
            },
            errorClass = String::class.java,
            loggerManager = loggerManager,
            className = TAG,
            methodName = methodName
        )
    }

    // READ ALL SYNC CONTACTS FROM LOCAL DATABASE
    override suspend fun readAllContactsAsFlow(): Flow<List<SyncContactItem>> {
        return localStoreManager.getAllSyncContactsAsFlow()
    }

    // FIND BY EMAIL
    override suspend fun findByEmail(email: String): Flow<NetworkResponse<FindByEmailResDto, FindByEmailErrorResDto>> {
        val methodName = ::findByEmail.name
        return handleTokenRefresh(
            gson = gson,
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = { remoteDataSource.findByEmail(email) },
            errorClass = FindByEmailErrorResDto::class.java,
            loggerManager = loggerManager,
            className = TAG,
            methodName = methodName
        )
    }

    // FOLLOWERS
    override suspend fun followers(username: String): Flow<NetworkResponse<List<FollowersResDtoItem>, String>> {
        val methodName = ::followers.name
        return handleTokenRefresh(
            gson = gson,
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = { remoteDataSource.followers(username = username) },
            errorClass = String::class.java,
            loggerManager = loggerManager,
            className = TAG,
            methodName = methodName
        )
    }

    // FOLLOWING
    override suspend fun following(username: String): Flow<NetworkResponse<List<FollowingResDtoItem>, String>> {
        val methodName = ::following.name
        return handleTokenRefresh(
            gson = gson,
            dataStoreManager = dataStoreManager,
            remoteDataSource = remoteDataSource,
            originalApiCall = { remoteDataSource.following(username = username) },
            errorClass = String::class.java,
            loggerManager = loggerManager,
            className = TAG,
            methodName = methodName
        )
    }

}