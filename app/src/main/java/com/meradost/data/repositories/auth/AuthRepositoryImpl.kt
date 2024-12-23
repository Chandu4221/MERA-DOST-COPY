package com.meradost.data.repositories.auth

import com.google.gson.Gson
import com.meradost.config.AppConstants
import com.meradost.data.models.login.LoginReqDto
import com.meradost.data.models.login.LoginResDto
import com.meradost.data.models.register.RegisterReqDto
import com.meradost.data.models.register.RegisterResDto
import com.meradost.data.models.token.TokenReqDto
import com.meradost.data.remote.RemoteDataSource
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.libs.dataStore.DataStoreManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import javax.inject.Inject

/**
 * THIS IS AUTH REPOSITORY CLASS IMPLEMENTATION
 * TO HANDLE LOGIN AND REGISTER REQUESTS
 *
 * @param remoteDataSource - REMOTE_DATA_SOURCE(THIS IS A INTERFACE AND ITS IMPLEMENTATION CLASS IS INJECTED BY DAGGER HILT)
 * @see RemoteDataSource - INTERFACE FOR HANDLING API CALLS
 * */
class AuthRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteDataSource,
    private val gson: Gson,
    private val dataStoreManager: DataStoreManager
) : AuthRepository {
    // TAG
    private val TAG = this::class.java.simpleName

    // LOGIN
    override suspend fun login(loginReqDto: LoginReqDto): Flow<NetworkResponse<LoginResDto, String>> {
        return flow {
            emit(NetworkResponse.Loading())
            try {
                val result = remoteDataSource.login(loginReqDto)
                // STORE ACCESS TOKEN IN THE PREFERENCES DATA STORE
                dataStoreManager.saveStringPreferenceKey(
                    key = AppConstants.ACCESS_TOKEN_KEY,
                    value = result.token
                )
                // STORE USER ID IN THE PREFERENCES DATA STORE
                dataStoreManager.saveStringPreferenceKey(
                    key = AppConstants.USER_ID_KEY,
                    value = result.userId
                )
                // STORE USERNAME IN THE PREFERENCES DATA STORE
                dataStoreManager.saveStringPreferenceKey(
                    key = AppConstants.USERNAME_KEY,
                    value = result.username
                )
                // STORE FOLLOWERS
                val followers = gson.toJson(result.followersUserIds)
                dataStoreManager.saveStringPreferenceKey(
                    key = AppConstants.FOLLOWERS_IDS_KEY,
                    value = followers
                )

                emit(NetworkResponse.Success(data = result))
            } catch (e: HttpException) {
                val responseBody = e.response()?.errorBody()?.string()
                val errorMessage = responseBody ?: "Unknown error occurred"
                emit(NetworkResponse.Error(errorData = errorMessage, error = e))
            } catch (e: Exception) {
                emit(NetworkResponse.Error(error = e))
            }
        }
    }

    //  REGISTER
    override suspend fun register(registerReqDto: RegisterReqDto): Flow<NetworkResponse<RegisterResDto, String>> {
        return flow {
            emit(NetworkResponse.Loading())
            try {
                val result = remoteDataSource.register(registerReqDto)

                // STORE ACCESS TOKEN IN THE PREFERENCES DATA STORE
                dataStoreManager.saveStringPreferenceKey(
                    key = AppConstants.ACCESS_TOKEN_KEY,
                    value = result.token
                )
                // STORE USER ID IN THE PREFERENCES DATA STORE
                dataStoreManager.saveStringPreferenceKey(
                    key = AppConstants.USER_ID_KEY,
                    value = result.userId
                )
                // STORE USERNAME IN THE PREFERENCES DATA STORE
                dataStoreManager.saveStringPreferenceKey(
                    key = AppConstants.USERNAME_KEY,
                    value = result.username
                )
                // STORE FOLLOWERS
                val followers = gson.toJson(result.followersUserIds)
                dataStoreManager.saveStringPreferenceKey(
                    key = AppConstants.FOLLOWERS_IDS_KEY,
                    value = followers
                )

                emit(NetworkResponse.Success(data = result))
            } catch (e: HttpException) {
                val responseBody = e.response()?.errorBody()?.string()
                val errorMessage = responseBody ?: "Unknown error occurred"
                emit(NetworkResponse.Error(errorData = errorMessage, error = e))
            } catch (e: Exception) {
                emit(NetworkResponse.Error(error = e))
            }
        }
    }

    // TOKEN
    override suspend fun token(tokenReqDto: TokenReqDto): Flow<NetworkResponse<String, String>> {
        return flow {
            emit(NetworkResponse.Loading())
            try {
                val result = remoteDataSource.token(tokenReqDto)
                emit(NetworkResponse.Success(data = result))
            } catch (e: HttpException) {
                val responseBody = e.response()?.errorBody()?.string()
                val errorMessage = responseBody ?: "Unknown error occurred"
                emit(NetworkResponse.Error(errorData = errorMessage, error = e))
            } catch (e: Exception) {
                emit(NetworkResponse.Error(error = e))
            }
        }
    }

    // REFRESH TOKEN
    override suspend fun refreshToken(username: String): Flow<NetworkResponse<LoginResDto, String>> {
        return flow {
            emit(NetworkResponse.Loading())
            try {
                val result = remoteDataSource.refreshToken(username)
                // STORE ACCESS TOKEN IN THE PREFERENCES DATA STORE
                dataStoreManager.saveStringPreferenceKey(
                    key = AppConstants.ACCESS_TOKEN_KEY,
                    value = result.token
                )
                // STORE USER ID IN THE PREFERENCES DATA STORE
                dataStoreManager.saveStringPreferenceKey(
                    key = AppConstants.USER_ID_KEY,
                    value = result.userId
                )
                // STORE USERNAME IN THE PREFERENCES DATA STORE
                dataStoreManager.saveStringPreferenceKey(
                    key = AppConstants.USERNAME_KEY,
                    value = result.username
                )
                emit(NetworkResponse.Success(data = result))
            } catch (e: HttpException) {
                val responseBody = e.response()?.errorBody()?.string()
                val errorMessage = responseBody ?: "Unknown error occurred"
                emit(NetworkResponse.Error(errorData = errorMessage, error = e))
            } catch (e: Exception) {
                emit(NetworkResponse.Error(error = e))
            }
        }
    }
}