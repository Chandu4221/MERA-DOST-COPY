package com.meradost.data.repositories.user

import com.meradost.data.models.searchUser.SearchUserReqDto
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
import com.meradost.ui.root.adapters.syncContactsAdapter.SyncContactItem
import kotlinx.coroutines.flow.Flow
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody

interface UserRepository {
    // TEST CRASHLYTICS LOG
    suspend fun testCrashlyticsLog()

    // GET ALL REELS
    suspend fun getReels(): Flow<NetworkResponse<List<ReelItemResDto>, String>>

    // GET COMMENTS BY POST ID
    suspend fun getCommentsByPostId(postId: String): Flow<NetworkResponse<List<CommentItemResDto>, String>>

    // GET REELS BY USER
    suspend fun getReelsByUser(
        userId: Int,
        reelOwnerId: Int
    ): Flow<NetworkResponse<List<ReelItemResDto>, String>>

    // CREATE COMMENT
    suspend fun createComment(commentReqDto: CreateCommentReqDto): Flow<NetworkResponse<CommentItemResDto, String>>

    // LIST USERS
    suspend fun listUsers(): Flow<NetworkResponse<List<UserResDto>, String>>

    // POST LIKE
    suspend fun postLike(
        reelId: Int
    ): Flow<NetworkResponse<PostLikeResDto, String>>

    // UNLIKE POST
    suspend fun unlikePost(
        postId: Int
    ): Flow<NetworkResponse<String, String>>

    // POST REEL
    suspend fun postReel(
        images: List<MultipartBody.Part>,
        reelName: RequestBody,
        date: RequestBody,
        description: RequestBody,
        sharedOnSocial: RequestBody,
        location: RequestBody,
        tagPeople: RequestBody,
        userId: RequestBody,
    ): Flow<NetworkResponse<ResponseBody, PostReelErrorResDto>>

    // SEARCH USER
    suspend fun searchUser(searchUserReqDto: SearchUserReqDto): Flow<NetworkResponse<List<UserResDto>, String>>

    // USER DETAILS
    suspend fun userDetails(username: String): Flow<NetworkResponse<GetUserDetailsResDto, String>>

    // GET CURRENT LOGGED IN USER DETAILS
    suspend fun getCurrentUserDetails(): Flow<NetworkResponse<GetUserDetailsResDto, String>>

    // UPDATE USER
    suspend fun userUpdate(
        photo: MultipartBody.Part?,
        userDetails: Map<String, RequestBody>
    ): Flow<NetworkResponse<UserResDto, String>>

    // UPDATE USER
    suspend fun userUpdateWithAuthToken(
        authToken: String,
        photo: MultipartBody.Part?,
        userDetails: Map<String, RequestBody>
    ): Flow<NetworkResponse<UserResDto, String>>

    // REEL LIKE
    suspend fun reelLikes(): Flow<NetworkResponse<List<ReelLikeItemResDto>, String>>

    // FOLLOW
    suspend fun follow(followUserId: Int): Flow<NetworkResponse<String, String>>

    // UNFOLLOW
    suspend fun unfollow(followUserId: Int): Flow<NetworkResponse<String, String>>

    // SYNC VERIFY CONTACTS
    suspend fun syncContacts(phoneNumbers: List<String>): Flow<NetworkResponse<Map<String, String>, String>>

    // READ ALL CONTACTS AS FLOW FROM LOCAL DATABASE
    suspend fun readAllContactsAsFlow(): Flow<List<SyncContactItem>>

    // FIND BY EMAIL
    suspend fun findByEmail(email: String): Flow<NetworkResponse<FindByEmailResDto, FindByEmailErrorResDto>>

    // FOLLOWERS
    suspend fun followers(username: String): Flow<NetworkResponse<List<FollowersResDtoItem>, String>>

    // FOLLOWING
    suspend fun following(username: String): Flow<NetworkResponse<List<FollowingResDtoItem>, String>>


}