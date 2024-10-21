package com.meradost.data.repositories.auth

import com.meradost.data.remote.RemoteDataSource
import javax.inject.Inject

/**
 * THIS IS AUTH REPOSITORY CLASS IMPLEMENTATION
 * TO HANDLE LOGIN AND REGISTER REQUESTS
 *
 * @param remoteDataSource - REMOTE_DATA_SOURCE(THIS IS A INTERFACE AND ITS IMPLEMENTATION CLASS IS INJECTED BY DAGGER HILT)
 * */
class AuthRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteDataSource
) : AuthRepository {
}