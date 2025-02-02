package com.meradost.data.remote.api


/**
 * ALL URLS ARE DEFINED HERE
 * */

object ApiUrlConstants {
    private const val API_V1 = "api/v1"

    // === F ===
    const val FOLLOW = "${API_V1}/follow"
    const val UNFOLLOW = "${API_V1}/unfollow"
    const val FIND_BY_EMAIL = "${API_V1}/findByEmail"
    const val FOLLOWERS = "${API_V1}/followers"
    const val FOLLOWING = "${API_V1}/following"

    // === G ===
    const val GET_REELS = "$API_V1/getallreels"
    const val GET_COMMENTS = "$API_V1/getComments"
    const val ADD_COMMENTS = "${API_V1}/addcomments"
    const val REELS_BY_USER = "${API_V1}/reels/byUser"

    // === L ===
    const val LOGIN = "$API_V1/login"
    const val LIST_USERS = "${API_V1}/list"
    const val REEL_LIKES = "${API_V1}/posts/myreels/likes"

    // === P ===
    const val POST_REEL = "$API_V1/user/reels"
    const val LIKE_POST = "${API_V1}/posts/like"

    // === R ===
    const val REGISTER = "$API_V1/user/register"
    const val REFRESH_TOKEN = "${API_V1}/refershtoken"

    // === T ===
    const val TOKEN = "$API_V1/user/token"

    // === S ===
    const val SEARCH_USER = "$API_V1/user/search"


    // === U ===
    const val USER_DETAILS = "$API_V1/getUserDetails"
    const val UNLIKE_POST = "${API_V1}/posts/unlike"
    const val USER_UPDATE = "${API_V1}/user/update"

    // === V ===
    const val VERIFY_SYNC_CONTACTS = "${API_V1}/verify"
}