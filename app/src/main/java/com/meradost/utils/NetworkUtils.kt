import com.google.gson.Gson
import com.meradost.config.AppConstants
import com.meradost.data.remote.RemoteDataSource
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.logger.LoggerManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException

suspend fun <T, S> handleTokenRefresh(
    dataStoreManager: DataStoreManager,
    remoteDataSource: RemoteDataSource,
    gson: Gson,
    loggerManager: LoggerManager,
    className: String,
    methodName: String,
    originalApiCall: suspend () -> T,
    errorClass: Class<S>
): Flow<NetworkResponse<T, S>> {
    return flow {
        emit(NetworkResponse.Loading())
        try {
            val result = originalApiCall()
            emit(NetworkResponse.Success(data = result))
        } catch (e: HttpException) {
            loggerManager.logException(
                className = className,
                methodName = methodName,
                exception = e
            )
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
                loggerManager.logException(
                    className = className,
                    methodName = methodName,
                    exception = e
                )
                // PARSE SERVER ERRORS
                val errorResponse =
                    e.response()?.errorBody()?.string()?.let { gson.fromJson(it, errorClass) }
                emit(NetworkResponse.Error(data = null, error = e, errorData = errorResponse))
            }
        } catch (e: Exception) {
            emit(NetworkResponse.Error(error = e))
        }
    }
}