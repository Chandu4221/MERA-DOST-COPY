import com.meradost.config.AppConstants
import com.meradost.data.remote.RemoteDataSource
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.libs.dataStore.DataStoreManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException

suspend fun <T, S> handleTokenRefresh(
    dataStoreManager: DataStoreManager,
    remoteDataSource: RemoteDataSource,
    originalApiCall: suspend () -> T
): Flow<NetworkResponse<T, S>> {
    return flow {
        emit(NetworkResponse.Loading())
        try {
            val result = originalApiCall()
            emit(NetworkResponse.Success(data = result))
        } catch (e: HttpException) {
            // IF HAS HTTP EXCEPTION THEN REFRESH TOKEN
            if (e.code() == 401) {
                // REFRESH TOKEN
                // CHECK IF TOKEN EXISTS
                val token = dataStoreManager.hasPreferenceKey(AppConstants.ACCESS_TOKEN_KEY)
                val username = dataStoreManager.getStringPreferenceKey(AppConstants.USERNAME_KEY)
                // IF TOKEN EXISTS THEN REFRESH TOKEN
                if (token) {
                    // IF `USERNAME` EXISTS
                    username?.let {
                        // TRY REFRESH TOKEN API
                        try {
                            val refreshToken = remoteDataSource.refreshToken(username = username)
                            // STORE ACCESS TOKEN IN THE PREFERENCES DATA STORE
                            dataStoreManager.saveStringPreferenceKey(
                                key = AppConstants.ACCESS_TOKEN_KEY,
                                value = refreshToken.token
                            )
                            // STORE USER ID IN THE PREFERENCES DATA STORE
                            dataStoreManager.saveStringPreferenceKey(
                                key = AppConstants.USER_ID_KEY,
                                value = refreshToken.userId
                            )
                            // STORE USERNAME IN THE PREFERENCES DATA STORE
                            dataStoreManager.saveStringPreferenceKey(
                                key = AppConstants.USERNAME_KEY,
                                value = refreshToken.username
                            )
                            val newResult = originalApiCall()
                            emit(NetworkResponse.Success(data = newResult))

                        } catch (refreshTokenException: Exception) {
                            emit(NetworkResponse.Error(error = refreshTokenException))
                        }
                    } ?: emit(NetworkResponse.Error(error = Exception("Username not found")))
                }
                // ELSE RETURN TOKEN NOT FOUND EXCEPTION
                else {
                    emit(NetworkResponse.Error(error = Exception("Token not found")))
                }
            } else {
                emit(NetworkResponse.Error(error = e))
            }
        } catch (e: Exception) {
            emit(NetworkResponse.Error(error = e))
        }
    }
}