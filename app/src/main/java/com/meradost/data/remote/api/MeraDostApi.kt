package com.meradost.data.remote.api

import com.meradost.data.models.login.LoginResDto
import com.meradost.data.models.register.RegisterResDto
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
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.PartMap

interface MeraDostApi {

    // === F ===
    @Multipart
    @POST(ApiUrlConstants.FOLLOW)
    suspend fun follow(
        @Part("followUserId") followUserId: Int
    ): Response<ResponseBody>

    @Multipart
    @POST(ApiUrlConstants.UNFOLLOW)
    suspend fun unfollow(
        @Part("followUserId") followUserId: Int
    ): Response<ResponseBody>

    // === G ===
    // GET COMMENTS
    @Multipart
    @POST(ApiUrlConstants.GET_COMMENTS)
    suspend fun getCommentsByPostId(
        @Part("PostId")
        postId: Int
    ): List<CommentItemResDto>

    // GET REELS
    @GET(ApiUrlConstants.GET_REELS)
    suspend fun getReels(): List<ReelItemResDto>

    // GET REELS BY USER
    @Multipart
    @POST(ApiUrlConstants.REELS_BY_USER)
    suspend fun getReelsByUser(
        @Part("userId") userId: Int,
        @Part("reelOwnerId") reelOwnerId: Int
    ): List<ReelItemResDto>

    // CREATE COMMENT
    @POST(ApiUrlConstants.ADD_COMMENTS)
    suspend fun createComment(
        @Body createCommentReqDto: CreateCommentReqDto
    ): CommentItemResDto

    // FIND BY EMAIL
    @Multipart
    @POST(ApiUrlConstants.FIND_BY_EMAIL)
    suspend fun findByEmail(
        @Part("email") email: RequestBody
    ): FindByEmailResDto

    // FOLLOWERS
    @Multipart
    @POST(ApiUrlConstants.FOLLOWERS)
    suspend fun followers(
        @Part("username") username: RequestBody
    ): List<FollowersResDtoItem>

    // FOLLOWING
    @Multipart
    @POST(ApiUrlConstants.FOLLOWING)
    suspend fun following(
        @Part("username") username: RequestBody
    ): List<FollowingResDtoItem>

    @Multipart
    @POST(ApiUrlConstants.LIKE_POST)
    suspend fun likePost(
        @Part("user_id") userId: Int,
        @Part("reel_id") reelId: Int
    ): PostLikeResDto

    @Multipart
    @POST(ApiUrlConstants.UNLIKE_POST)
    suspend fun unlikePost(
        @Part("user_id") userId: Int,
        @Part("postId") postId: Int
    ): Response<ResponseBody>

    // === L ===
    // LOGIN
    @Multipart
    @POST(ApiUrlConstants.LOGIN)
    suspend fun login(
        @Part("username") username: RequestBody,
        @Part("password") password: RequestBody,
        @Part("token") fcmToken: RequestBody?
    ): LoginResDto


    // === P ===
    // POST REEL
    @Multipart
    @POST(ApiUrlConstants.POST_REEL)
    suspend fun postReel(
        @Part image: List<MultipartBody.Part>,
        @Part("reelName") reelName: RequestBody,
        @Part("date") date: RequestBody,
        @Part("description") description: RequestBody,
        @Part("sharedonsocial") sharedOnSocial: RequestBody,
        @Part("location") location: RequestBody,
        @Part("tagpeople") tagPeople: RequestBody,
        @Part("user_Id") userId: RequestBody,
    ): Response<ResponseBody>


    // === R ===
    // REGISTER
    @Multipart
    @POST(ApiUrlConstants.REGISTER)
    suspend fun register(
        @Part("username") username: RequestBody,
        @Part("email") email: RequestBody,
        @Part("password") password: RequestBody,
        @Part("fullName") fullName: RequestBody,
        @Part("token") fcmToken: RequestBody?
    ): RegisterResDto

    // === T ===
    // TOKEN
    @POST(ApiUrlConstants.TOKEN)
    suspend fun token(
        @Body tokenReqDto: TokenReqDto
    ): String

    // === U ===


    @Multipart
    @POST(ApiUrlConstants.USER_DETAILS)
    suspend fun userDetails(
        @Part("username") username: RequestBody
    ): GetUserDetailsResDto

    /**
     * ==========================================================
     * ========= SAME RESPONSE POJOS FOR ALL THESE API CALLS
     * 1. USER_LIST
     * 2. UPDATE_USER
     * 3. SEARCH_USER
     * */
    // SEARCH USER
    @POST(ApiUrlConstants.SEARCH_USER)
    @Multipart
    suspend fun searchUser(
        @Part("keyword") keyword: RequestBody
    ): List<UserResDto>


    // USER LIST
    // LIST USERS
    @GET(ApiUrlConstants.LIST_USERS)
    suspend fun listUsers(): List<UserResDto>


    // USER UPDATE
//    @Multipart
//    @PUT(ApiUrlConstants.USER_UPDATE)
//    suspend fun userUpdate(
//        @Part("username") username: RequestBody?,
//        @Part("email") email: RequestBody?,
//        @Part photo: MultipartBody.Part?,
//        @Part("id") userId: RequestBody?,
//        @Part("fullName") fullName: RequestBody?,
//        @Part("mobileNumber") mobile: RequestBody?,
//    ): UserResDto

    @Multipart
    @PUT(ApiUrlConstants.USER_UPDATE)
    @JvmSuppressWildcards
    suspend fun userUpdate(
        @Part photo: MultipartBody.Part?,
        @PartMap userDetails: Map<String, RequestBody>
    ): UserResDto


    /**
     * ==========================================================
     * */

    @Multipart
    @POST(ApiUrlConstants.REFRESH_TOKEN)
    suspend fun refreshToken(
        @Part("username") username: RequestBody,
    ): LoginResDto

    @Multipart
    @POST(ApiUrlConstants.REEL_LIKES)
    suspend fun reelLikes(
        @Part("userId") userId: RequestBody
    ): List<ReelLikeItemResDto>

    @POST(ApiUrlConstants.VERIFY_SYNC_CONTACTS)
    suspend fun verifySyncContacts(
        @Body phoneNumbers: List<String>
    ): Map<String, String>


}