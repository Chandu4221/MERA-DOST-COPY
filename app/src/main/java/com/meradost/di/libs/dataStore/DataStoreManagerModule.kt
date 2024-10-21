package com.meradost.di.libs.dataStore

import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.libs.dataStore.DataStoreManagerImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * THIS IS A DAGGER HILT MODULE FOR PROVIDING
 * PREFERENCES DATA STORE AS THE DEPENDENCY
 * THIS IS A ABSTRACT CLASS BECAUSE WE ARE USING BINDS INSTEAD OF PROVIDES
 *
 * WHENEVER `DATASTORE MANAGER` IS REQUIRED, DAGGER HILT WILL
 * TAKE CARE OF PROVIDING THE IMPLEMENTATION CLASS `DATASTORE MANAGER IMPL`
 *
 * @see DataStoreManager - Interface for managing data store preferences
 * */

@InstallIn(SingletonComponent::class)
@Module
abstract class DataStoreManagerModule {

    @Binds
    @Singleton
    abstract fun bindDataStoreManager(dataStoreManagerImpl: DataStoreManagerImpl): DataStoreManager

}