package com.meradost.data.remote.utils

/**
 * THIS RESOURCE CLASS IS USED TO HANDLE THE STATE OF THE API CALL
 * */
sealed class NetworkResponse<DataResponse, ErrorResponse> {
    // LOADING STATE
    data class Loading<DataResponse, ErrorResponse>(
        val data: DataResponse? = null,
        val error: Throwable? = null,
        val errorData: ErrorResponse? = null
    ) : NetworkResponse<DataResponse, ErrorResponse>()

    // SUCCESS STATE
    data class Success<DataResponse, ErrorResponse>(
        val data: DataResponse?,
        val error: Throwable? = null,
        val errorData: ErrorResponse? = null
    ) : NetworkResponse<DataResponse, ErrorResponse>()

    // ERROR STATE
    data class Error<DataResponse, ErrorResponse>(
        val data: DataResponse? = null,
        val error: Throwable? = null,
        val errorData: ErrorResponse? = null
    ) : NetworkResponse<DataResponse, ErrorResponse>()

    // RESET STATE
    data class Reset<DataResponse, ErrorResponse>(
        val data: DataResponse? = null,
        val error: Throwable? = null,
        val errorData: ErrorResponse? = null
    ) : NetworkResponse<DataResponse, ErrorResponse>()
}
