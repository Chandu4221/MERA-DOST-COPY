package com.meradost.di

import android.content.Context
import androidx.media3.exoplayer.ExoPlayer
import com.bumptech.glide.Glide
import com.bumptech.glide.RequestManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * THIS IS APP LEVEL DAGGER MODULE FOR PROVIDING
 * DEPENDENCIES THAT WILL BE USED THROUGHOUT THE APP
 * */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // PROVIDING GLIDE REQUEST MANAGER
    // THIS WILL BE USED TO LOAD IMAGES FROM URL
    @Provides
    @Singleton
    fun providesRequestManager(@ApplicationContext application: Context): RequestManager {
        return Glide.with(application)
    }

    // PROVIDES EXO PLAYER MODULE
    // THIS WILL BE USED TO PLAY VIDEOS
    @Provides
    @Singleton
    fun providesExoPlayer(@ApplicationContext application: Context): ExoPlayer {
        return ExoPlayer.Builder(application).build()
    }
}