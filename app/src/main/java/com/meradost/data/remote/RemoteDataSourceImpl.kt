package com.meradost.data.remote

import com.meradost.data.remote.api.MeraDostApi
import javax.inject.Inject

/**
 * THIS IS REMOTE_DATA_SOURCE CLASS IMPLEMENTATION
 *
 * @param apiService - API_SERVICE(THIS IS A INTERFACE AND ITS IMPLEMENTATION CLASS IS INJECTED BY DAGGER HILT)
 * */
class RemoteDataSourceImpl @Inject constructor(
    private val apiService: MeraDostApi
) : RemoteDataSource {
}