package com.meradost.data.remote.utils


/**
 * THIS RESOURCE CLASS IS USED TO HANDLE THE STATE OF THE API CALL
 * */
sealed class Resource<DataResponse, ErrorResponse> {
    // LOADING STATE
    data class Loading<DataResponse, ErrorResponse>(
        val data: DataResponse? = null,
        val error: Throwable? = null,
        val errorData: ErrorResponse? = null
    ) : Resource<DataResponse, ErrorResponse>()

    // SUCCESS STATE
    data class Success<DataResponse, ErrorResponse>(
        val data: DataResponse?,
        val error: Throwable? = null,
        val errorData: ErrorResponse? = null
    ) : Resource<DataResponse, ErrorResponse>()

    // ERROR STATE
    data class Error<DataResponse, ErrorResponse>(
        val data: DataResponse? = null,
        val error: Throwable,
        val errorData: ErrorResponse? = null
    ) : Resource<DataResponse, ErrorResponse>()

}