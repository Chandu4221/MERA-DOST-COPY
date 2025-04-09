package com.meradost.data.remote

import com.meradost.data.models.login.LoginReqDto
import com.meradost.data.models.login.LoginResDto
import com.meradost.data.models.register.RegisterReqDto
import com.meradost.data.models.register.RegisterResDto
import com.meradost.data.models.searchUser.SearchUserReqDto
import com.meradost.data.models.token.TokenReqDto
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
import okhttp3.ResponseBody
import retrofit2.Response

interface RemoteDataSource {
    // GET_ALL_REELS
    suspend fun getAllReels(): List<ReelItemResDto>

    // GET COMMENTS BY POST ID
    suspend fun getCommentsByPostId(postId: String): List<CommentItemResDto>

    // GET REELS BY USER
    suspend fun getReelsByUser(userId: Int, reelOwnerId: Int): List<ReelItemResDto>

    // CREATE COMMENT
    suspend fun createComment(createCommentReqDto: CreateCommentReqDto): CommentItemResDto

    // LOGIN
    suspend fun login(loginReqDto: LoginReqDto): LoginResDto

    // LIST USERS
    suspend fun listUsers(): List<UserResDto>

    // POST LIKE
    suspend fun postLike(userId: Int, reelId: Int): PostLikeResDto

    // REGISTER
    suspend fun register(registerReqDto: RegisterReqDto): RegisterResDto

    // TOKEN
    suspend fun token(tokenReqDto: TokenReqDto): String

    // SEARCH USER
    suspend fun searchUser(searchUserReqDto: SearchUserReqDto): List<UserResDto>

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
    ): Response<ResponseBody>

    // UNLIKE POST
    suspend fun unlikePost(userId: Int, postId: Int): String


    // USER DETAILS
    suspend fun userDetails(username: String): GetUserDetailsResDto

    // UPDATE USER
    suspend fun updateUser(
        photo: MultipartBody.Part?,
        userDetails: Map<String, RequestBody>
    ): UserResDto

    // REFRESH TOKEN
    suspend fun refreshToken(username: String): LoginResDto

    // REEL LIKES
    suspend fun reelLikes(userId: Int): List<ReelLikeItemResDto>

    // FOLLOW
    suspend fun follow(followUserId: Int): String

    // UNFOLLOW
    suspend fun unfollow(followUserId: Int): String

    // SYNC VERIFY CONTACTS
    suspend fun syncContacts(phoneNumbers: List<String>): Map<String, String>

    // FIND BY EMAIL
    suspend fun findByEmail(email: String): FindByEmailResDto

    // FOLLOWERS
    suspend fun followers(username: String): List<FollowersResDtoItem>

    // FOLLOWING
    suspend fun following(username: String): List<FollowingResDtoItem>
}