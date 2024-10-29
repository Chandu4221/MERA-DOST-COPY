package com.meradost.data.remote

import com.meradost.data.models.login.LoginReqDto
import com.meradost.data.models.login.LoginResDto
import com.meradost.data.models.register.RegisterReqDto
import com.meradost.data.models.searchUser.SearchUserReqDto
import com.meradost.data.models.searchUser.SearchUserResDto
import com.meradost.data.models.token.TokenReqDto

interface RemoteDataSource {
    // LOGIN
    suspend fun login(loginReqDto: LoginReqDto): LoginResDto

    // REGISTER
    suspend fun register(registerReqDto: RegisterReqDto): String

    // TOKEN
    suspend fun token(tokenReqDto: TokenReqDto): String

    // SEARCH USER
    suspend fun searchUser(searchUserReqDto: SearchUserReqDto): SearchUserResDto

}