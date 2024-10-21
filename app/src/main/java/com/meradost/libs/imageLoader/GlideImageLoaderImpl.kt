package com.meradost.libs.imageLoader

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.widget.ImageView
import com.bumptech.glide.RequestManager
import javax.inject.Inject

/**
 * Implementation class of the ImageLoader interface.
 * @param glideRequestManager - Glide's RequestManager for loading images, Injected by dagger hilt injection
 *
 * @see ImageLoader - Interface for loading images
 * @see com.meradost.di.AppModule.providesRequestManager - Dagger Hilt module for providing the Glide's RequestManager
 * */
class GlideImageLoaderImpl @Inject constructor(private val glideRequestManager: RequestManager) :
    ImageLoader {
    override fun loadImage(imageUrl: String, imageView: ImageView) {
        glideRequestManager.load(imageUrl).placeholder(ColorDrawable(Color.GRAY)).into(imageView)
    }

    override fun loadImage(resourceId: Int, imageView: ImageView) {
        glideRequestManager.load(resourceId).placeholder(ColorDrawable(Color.GRAY)).into(imageView)
    }
}