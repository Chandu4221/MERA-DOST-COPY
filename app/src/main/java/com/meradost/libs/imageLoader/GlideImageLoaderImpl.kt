package com.meradost.libs.imageLoader

import android.content.Context
import android.net.Uri
import android.util.Log
import android.webkit.MimeTypeMap
import android.widget.ImageView
import androidx.core.content.FileProvider
import androidx.swiperefreshlayout.widget.CircularProgressDrawable
import com.bumptech.glide.RequestManager
import com.meradost.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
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
    // TAG
    private val TAG = this::class.java.simpleName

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

    override suspend fun getImageUriForSharing(context: Context, imageUrl: String): Uri? {
        return withContext(Dispatchers.IO) {
            try {
                val file = glideRequestManager.downloadOnly().load(imageUrl).submit().get()

                // Determine the file extension
                val fileExtension = MimeTypeMap.getFileExtensionFromUrl(imageUrl) ?: "jpg"
                val mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(fileExtension)
                    ?: "image/jpeg"
                Log.d(TAG, "FILE EXTENSION: $fileExtension")

                // Create the 'images' directory within the cache directory if it doesn't exist
                val imagesDir = File(context.cacheDir, "images")
                if (!imagesDir.exists()) {
                    imagesDir.mkdirs()
                }

                // Create a new file with the correct extension within the 'images' directory
                val newFileName = "${file.nameWithoutExtension}.$fileExtension"
                val newFile = File(imagesDir, newFileName)
                file.copyTo(newFile, overwrite = true)

                Log.d(TAG, "Downloaded file: ${file.absolutePath}")
                Log.d(TAG, "New file path: ${newFile.absolutePath}")

                // Generate URI for the new file
                val uri =
                    FileProvider.getUriForFile(context, "${context.packageName}.provider", newFile)
                Log.d(TAG, "Generated URI: $uri")
                uri
            } catch (e: Exception) {
                Log.e(TAG, "Error generating URI: ${e.message}", e)
                null
            }
        }
    }


}