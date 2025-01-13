package com.meradost.di.libs.localStore

import com.meradost.libs.localStore.LocalStoreManager
import com.meradost.libs.localStore.LocalStoreManagerImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LocalStoreModule {

    @Singleton
    @Binds
    abstract fun bindsLocalStoreManager(
        localStoreManagerImpl: LocalStoreManagerImpl
    ): LocalStoreManager
}