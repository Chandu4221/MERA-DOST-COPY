package com.meradost.data.remote

import com.meradost.data.models.login.LoginReqDto
import com.meradost.data.models.login.LoginResDto
import com.meradost.data.models.register.RegisterReqDto
import com.meradost.data.models.token.TokenReqDto
import com.meradost.data.remote.api.MeraDostApi
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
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
    // LOGIN
    override suspend fun login(loginReqDto: LoginReqDto): LoginResDto {
        val usernameBody = loginReqDto.username.toRequestBody(MultipartBody.FORM)
        val passwordBody = loginReqDto.password.toRequestBody(MultipartBody.FORM)
        val apiResponse = meraDostApi.login(usernameBody, passwordBody);
        return apiResponse;
    }

    //  REGISTER
    override suspend fun register(registerReqDto: RegisterReqDto): String {
        val usernameBody = registerReqDto.username.toRequestBody(MultipartBody.FORM)
        val emailBody = registerReqDto.email.toRequestBody(MultipartBody.FORM)
        val passwordBody = registerReqDto.password.toRequestBody(MultipartBody.FORM)
        val photoBody = MultipartBody.Part.createFormData(
            "photo",
            registerReqDto.photo.name,
            registerReqDto.photo.asRequestBody("image/*".toMediaTypeOrNull())
        )
        val apiResponse = meraDostApi.register(usernameBody, emailBody, passwordBody, photoBody)
        return apiResponse
    }

    // TOKEN
    override suspend fun token(tokenReqDto: TokenReqDto): String {
        val apiResponse = meraDostApi.token(tokenReqDto)
        return apiResponse
    }

}