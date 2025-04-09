package com.meradost.data.remote

import android.util.Log
import com.meradost.data.models.login.LoginReqDto
import com.meradost.data.models.login.LoginResDto
import com.meradost.data.models.register.RegisterReqDto
import com.meradost.data.models.register.RegisterResDto
import com.meradost.data.models.searchUser.SearchUserReqDto
import com.meradost.data.models.token.TokenReqDto
import com.meradost.data.remote.api.MeraDostApi
import com.meradost.data.remote.dto.common.UserResDto
import com.meradost.data.remote.dto.createComment.request.CreateCommentReqDto
import com.meradost.data.remote.dto.findByEmail.FindByEmailResDto
import com.meradost.data.remote.dto.followers.FollowersResDtoItem
import com.meradost.data.remote.dto.following.FollowingResDtoItem
import com.meradost.data.remote.dto.getComments.response.CommentItemResDto
import com.meradost.data.remote.dto.getReels.response.ReelItemResDto
import com.meradost.data.remote.dto.getUserDetails.GetUserDetailsResDto
import com.meradost.data.remote.dto.postLike.response.PostLikeResDto
import com.meradost.data.remote.dto.reelLikes.response.ReelLikeItemResDto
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

    // GET COMMENTS BY POST ID
    override suspend fun getCommentsByPostId(postId: String): List<CommentItemResDto> {
        Log.d(TAG, "getCommentsByPostId: $postId")
        val apiResponse = meraDostApi.getCommentsByPostId(postId.toInt())
        return apiResponse;
    }

    // GET USER REELS
    override suspend fun getReelsByUser(userId: Int, reelOwnerId: Int): List<ReelItemResDto> {
        val apiResponse = meraDostApi.getReelsByUser(userId, reelOwnerId = reelOwnerId)
        return apiResponse;
    }

    // CREATE COMMENT
    override suspend fun createComment(createCommentReqDto: CreateCommentReqDto): CommentItemResDto {
        val apiResponse = meraDostApi.createComment(createCommentReqDto)
        return apiResponse;
    }

    // GET ALL REELS
    override suspend fun getAllReels(): List<ReelItemResDto> {
        val allReelsResponse = meraDostApi.getReels()
        return allReelsResponse;
    }

    // LOGIN
    override suspend fun login(loginReqDto: LoginReqDto): LoginResDto {
        val usernameBody = loginReqDto.username.toRequestBody(MultipartBody.FORM)
        val passwordBody = loginReqDto.password.toRequestBody(MultipartBody.FORM)
        val fcmTokenBody = loginReqDto.fcmToken?.toRequestBody(MultipartBody.FORM)
        val apiResponse = meraDostApi.login(
            username = usernameBody,
            password = passwordBody,
            fcmToken = fcmTokenBody
        );
        return apiResponse;
    }

    // LIST USERS
    override suspend fun listUsers(): List<UserResDto> {
        val apiResponse = meraDostApi.listUsers()
        return apiResponse
    }

    // POST LIKE
    override suspend fun postLike(userId: Int, reelId: Int): PostLikeResDto {
        val apiResponse = meraDostApi.likePost(userId, reelId)
        return apiResponse
    }

    //  REGISTER
    override suspend fun register(registerReqDto: RegisterReqDto): RegisterResDto {

        val usernameBody = registerReqDto.username.toRequestBody(MultipartBody.FORM)
        val emailBody = registerReqDto.email.toRequestBody(MultipartBody.FORM)
        val passwordBody = registerReqDto.password.toRequestBody(MultipartBody.FORM)
        val fullNameBody = registerReqDto.fullName.toRequestBody(MultipartBody.FORM)
        val mobileBody = registerReqDto.mobile.toRequestBody(MultipartBody.FORM)
        val fcmTokenBody = registerReqDto.fcmToken?.toRequestBody(MultipartBody.FORM)

        Log.d(TAG, "REGISTER REQ: $registerReqDto")
        val apiResponse = meraDostApi.register(
            username = usernameBody,
            email = emailBody,
            password = passwordBody,
            fullName = fullNameBody,
            fcmToken = fcmTokenBody
        )
        return apiResponse
    }

    // TOKEN
    override suspend fun token(tokenReqDto: TokenReqDto): String {
        val apiResponse = meraDostApi.token(tokenReqDto)
        return apiResponse
    }

    // USER SEARCH
    override suspend fun searchUser(searchUserReqDto: SearchUserReqDto): List<UserResDto> {
        val keywordBody = searchUserReqDto.keyword.toRequestBody(MultipartBody.FORM)
        val apiResponse = meraDostApi.searchUser(keyword = keywordBody)
        return apiResponse
    }

    override suspend fun postReel(
        images: List<MultipartBody.Part>,
        reelName: RequestBody,
        date: RequestBody,
        description: RequestBody,
        sharedOnSocial: RequestBody,
        location: RequestBody,
        tagPeople: RequestBody,
        userId: RequestBody,
    ): Response<ResponseBody> {

        val apiResponse = meraDostApi.postReel(
            image = images,
            reelName = reelName,
            date = date,
            description = description,
            sharedOnSocial = sharedOnSocial,
            location = location,
            tagPeople = tagPeople,
            userId = userId
        )
        return apiResponse
    }

    override suspend fun userDetails(username: String): GetUserDetailsResDto {
        val apiResponse =
            meraDostApi.userDetails(username = username.toRequestBody(MultipartBody.FORM))
        return apiResponse
    }

    // UNLIKE POST
    override suspend fun unlikePost(userId: Int, postId: Int): String {
        val apiResponse = meraDostApi.unlikePost(userId, postId)
        return if (apiResponse.isSuccessful) {
            apiResponse.body()?.string() ?: "Unknown error"
        } else {
            "Failed: ${apiResponse.errorBody()?.string()}"
        }
    }

    // UPDATE USER
    override suspend fun updateUser(
        photo: MultipartBody.Part?,
        userDetails: Map<String, RequestBody>
    ): UserResDto {
        val response = meraDostApi.userUpdate(photo = photo, userDetails = userDetails)
        return response
    }

    // REFRESH TOKEN
    override suspend fun refreshToken(username: String): LoginResDto {
        val apiResponse = meraDostApi.refreshToken(username.toRequestBody(MultipartBody.FORM))
        return apiResponse
    }

    // REEL LIKE
    override suspend fun reelLikes(userId: Int): List<ReelLikeItemResDto> {
        val apiResponse = meraDostApi.reelLikes(userId.toString().toRequestBody(MultipartBody.FORM))
        return apiResponse
    }

    // FOLLOW
    override suspend fun follow(followUserId: Int): String {
        val apiResponse = meraDostApi.follow(followUserId = followUserId)
        return if (apiResponse.isSuccessful) {
            apiResponse.body()?.string() ?: "Unknown error"
        } else {
            "Failed: ${apiResponse.errorBody()?.string()}"
        }
    }

    // UNFOLLOW
    override suspend fun unfollow(followUserId: Int): String {
        val apiResponse = meraDostApi.unfollow(followUserId = followUserId)
        return if (apiResponse.isSuccessful) {
            apiResponse.body()?.string() ?: "Unknown error"
        } else {
            "Failed: ${apiResponse.errorBody()?.string()}"
        }
    }

    // VERIFY SYNC CONTACTS
    override suspend fun syncContacts(phoneNumbers: List<String>): Map<String, String> {
        val apiResponse = meraDostApi.verifySyncContacts(phoneNumbers = phoneNumbers)
        return apiResponse
    }

    // FIND BY EMAIL
    override suspend fun findByEmail(email: String): FindByEmailResDto {
        val apiResponse = meraDostApi.findByEmail(email = email.toRequestBody(MultipartBody.FORM))
        return apiResponse
    }

    // FOLLOWERS
    override suspend fun followers(username: String): List<FollowersResDtoItem> {
        val apiResponse =
            meraDostApi.followers(username = username.toRequestBody(MultipartBody.FORM))
        return apiResponse
    }

    // FOLLOWING
    override suspend fun following(username: String): List<FollowingResDtoItem> {
        val apiResponse =
            meraDostApi.following(username = username.toRequestBody(MultipartBody.FORM))
        return apiResponse
    }


}