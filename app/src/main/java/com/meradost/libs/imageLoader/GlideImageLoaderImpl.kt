package com.meradost.libs.imageLoader

import android.content.Context
import android.widget.ImageView
import androidx.swiperefreshlayout.widget.CircularProgressDrawable
import com.bumptech.glide.RequestManager
import com.meradost.R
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
        val loadingIndicator = createLoadingIndicator(imageView.context)
//        glideRequestManager.load(imageUrl).placeholder(ColorDrawable(Color.GRAY)).into(target)
        glideRequestManager.load(imageUrl).placeholder(loadingIndicator)
            .error(R.drawable.meradostlogo).into(imageView)
    }

    override fun loadImage(resourceId: Int, imageView: ImageView) {
        val loadingIndicator = createLoadingIndicator(imageView.context)
        glideRequestManager.load(resourceId).placeholder(loadingIndicator)
            .error(R.drawable.meradostlogo).into(imageView)
    }

    private fun createLoadingIndicator(context: Context): CircularProgressDrawable {
        return CircularProgressDrawable(context).apply {
            strokeWidth = 5f
            centerRadius = 30f
            setColorSchemeColors(
                context.getColor(R.color.md_theme_onSurface) // Ensure you have the colorOnSurface in your resources
            )
            start()
        }
    }
}