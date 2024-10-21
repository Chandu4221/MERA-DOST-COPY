package com.meradost.di.data.remote

import com.meradost.data.remote.RemoteDataSource
import com.meradost.data.remote.RemoteDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * THIS IS A DAGGER HILT MODULE FOR PROVIDING
 * REMOTE DATA SOURCE AS THE DEPENDENCY
 *
 * WE ARE USING BINDS INSTEAD OF PROVIDES BECAUSE WE ARE USING ABSTRACT CLASS
 * BINDING THE REMOTE DATA SOURCE WITH THEIR IMPLEMENTATION CLASSES
 * */
@InstallIn(SingletonComponent::class)
@Module
abstract class RemoteDataSourceModule {

    @Binds
    @Singleton
    abstract fun bindsRemoteDataSource(remoteDataSourceImpl: RemoteDataSourceImpl): RemoteDataSource
}