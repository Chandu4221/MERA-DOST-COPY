package com.meradost.di.libs.videoLoader

import com.meradost.libs.videoLoader.ExoVideoLoaderImpl
import com.meradost.libs.videoLoader.VideoLoader
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
abstract class VideoLoaderModule {

    @Binds
    @Singleton
    abstract fun bindVideoLoader(exoVideoLoaderImpl: ExoVideoLoaderImpl): VideoLoader
}