package com.meradost.data.repositories.auth

import com.meradost.data.models.login.LoginReqDto
import com.meradost.data.models.login.LoginResDto
import com.meradost.data.models.register.RegisterReqDto
import com.meradost.data.models.register.RegisterResDto
import com.meradost.data.models.token.TokenReqDto
import com.meradost.data.remote.utils.NetworkResponse
import kotlinx.coroutines.flow.Flow

/**
 * AUTH REPOSITORY INTERFACE FOR HANDLING LOGIN AND REGISTER REQUESTS
 *
 * */
interface AuthRepository {
    // LOGIN
    suspend fun login(loginReqDto: LoginReqDto): Flow<NetworkResponse<LoginResDto, String>>

    //  REGISTER
    suspend fun register(registerReqDto: RegisterReqDto): Flow<NetworkResponse<RegisterResDto, String>>

    // TOKEN
    suspend fun token(tokenReqDto: TokenReqDto): Flow<NetworkResponse<String, String>>

    // REFRESH TOKEN
    suspend fun refreshToken(username: String): Flow<NetworkResponse<LoginResDto, String>>
}