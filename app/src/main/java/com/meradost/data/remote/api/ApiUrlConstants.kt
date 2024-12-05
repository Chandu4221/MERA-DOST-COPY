package com.meradost.data.remote.api


/**
 * ALL URLS ARE DEFINED HERE
 * */

object ApiUrlConstants {
    private const val API_V1 = "mera/api/v1"

    // === G ===
    const val GET_REELS = "$API_V1/getallreels"

    // === L ===
    const val LOGIN = "$API_V1/login"
    const val LIST_USERS = "${API_V1}/list"

    // === P ===
    const val POST_REEL = "$API_V1/user/reels"
    const val POST_LIKE = "mera/api/posts/like"
    const val POST_UNLIKE = "mera/api/unlike"

    // === R ===
    const val REGISTER = "$API_V1/user/register"

    // === T ===
    const val TOKEN = "$API_V1/user/token"

    // === S ===
    const val SEARCH_USER = "$API_V1/user/search"

    // === U ===
    const val USER_DETAILS = "$API_V1/getUserDetails"


}