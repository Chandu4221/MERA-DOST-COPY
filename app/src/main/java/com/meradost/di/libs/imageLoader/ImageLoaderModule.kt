package com.meradost.di.libs.imageLoader

import com.meradost.libs.imageLoader.GlideImageLoaderImpl
import com.meradost.libs.imageLoader.ImageLoader
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


/**
 * THIS IS A DAGGER HILT MODULE FOR PROVIDING
 * GLIDE IMAGE LOADER, HELPS TO LOAD IMAGES FROM URL
 *
 * WHENEVER `IMAGE LOADER` IS REQUIRED, DAGGER HILT WILL
 * TAKE CARE OF PROVIDING THE IMPLEMENTATION CLASS `GLIDE IMAGE LOADER IMPL`
 *
 * @see ImageLoader - Interface for loading images
 * */

@InstallIn(SingletonComponent::class)
@Module
abstract class ImageLoaderModule {
    @Binds
    @Singleton
    abstract fun bindImageLoader(glideImageLoaderImpl: GlideImageLoaderImpl): ImageLoader

}