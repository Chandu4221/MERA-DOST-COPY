package com.meradost.libs.imageLoader

import android.content.Context
import android.net.Uri
import android.widget.ImageView

/**
 * Interface for loading images using Glide.
 * */
interface ImageLoader {
    /**
     * Loads an image from the given URL into the specified ImageView.
     *
     * @param imageUrl - URL of the image to load
     * @param imageView - ImageView to load the image into
     * */
    fun loadImage(imageUrl: String, imageView: ImageView)

    /**
     * Loads an image from the given resource ID into the specified ImageView.
     *
     * @param resourceId - Resource ID of the image to load
     * @param imageView - ImageView to load the image into
     * */
    fun loadImage(resourceId: Int, imageView: ImageView)

    /***
     * Function for sharing image
     */
    suspend fun getImageUriForSharing(context: Context, imageUrl: String): Uri?
}