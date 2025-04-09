package com.meradost.workers

import android.annotation.SuppressLint
import android.app.Notification
import android.content.ContentResolver
import android.content.Context
import android.content.pm.ServiceInfo
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.meradost.R
import com.meradost.config.AppConstants
import com.meradost.data.remote.dto.common.asProgressRequestBody
import com.meradost.data.remote.utils.NetworkResponse
import com.meradost.data.repositories.user.UserRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

@HiltWorker
class UploadPostWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val userRepository: UserRepository
) : CoroutineWorker(context, workerParams) {
    // TAG
    private val TAG = this::class.java.simpleName
    private val notificationId = NOTIFICATION_ID
    private val channelId = AppConstants.MERA_DOST_NOTIFICATION_CHANNEL_ID
    private lateinit var notificationBuilder: NotificationCompat.Builder
    private val areNotificationsEnabled = inputData.getBoolean("areNotificationsEnabled", false)


    override suspend fun doWork(): Result {
        // INITIALIZE NOTIFICATION BUILDER
        notificationBuilder = NotificationCompat.Builder(applicationContext, channelId)
            .setContentTitle("Reel Upload")
            .setContentText("Preparing to Upload...")
            .setSmallIcon(R.drawable.outline_file_upload_24)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setOnlyAlertOnce(true)

        if (areNotificationsEnabled) {
            setForegroundAsync(createForegroundInfo(notification = notificationBuilder.build()))
        }

        // ACCESS INPUT DATA SENT TO THE WORKER
        val mediaUris =
            inputData.getStringArray(AppConstants.FILE_PATHS)?.map { Uri.parse(it) } ?: emptyList()
        val reelName = inputData.getString(AppConstants.REEL_NAME) ?: ""
        val description = inputData.getString(AppConstants.DESCRIPTION) ?: ""
        val userId = inputData.getString(AppConstants.USERID) ?: ""
        val peopleTagSelectedUserIds =
            inputData.getIntArray(AppConstants.PEOPLE_TAG_SELECTED_USER_IDS) ?: intArrayOf()
        val date = System.currentTimeMillis().toString()

        try {
            val mediaParts = mediaUris.mapNotNull { uri ->
                val file = getFileFromUri(uri)

                file?.let {
                    Log.d(TAG, "doWork: $file")
                    val mimeType = applicationContext.contentResolver.getType(uri)
                    file.asProgressRequestBody(mimeType ?: "video/*") { progress ->
                        updateNotificationProgress(
                            "Uploading...",
                            progress,
                            100
                        ) // Call progress update
                    }.let { progressReqBody ->
                        MultipartBody.Part.createFormData("image", file.name, progressReqBody)

                    }
                }
            }
            Log.d(TAG, "MEDIA_PARTS, DATE: $mediaParts, $date")

            val reelNamePart = reelName.toRequestBody("text/plain".toMediaTypeOrNull())
            val descriptionPart = description.toRequestBody("text/plain".toMediaTypeOrNull())
            val sharedOnSocialPart = true.toString().toRequestBody("text/plain".toMediaTypeOrNull())
            val datePart = date.toRequestBody("text/plain".toMediaTypeOrNull())
            val locationPart = "".toRequestBody("text/plain".toMediaTypeOrNull())
            val tagPeoplePart =
                peopleTagSelectedUserIds.toString().toRequestBody("text/plain".toMediaTypeOrNull())
            val userIdPart = userId.toRequestBody("text/plain".toMediaTypeOrNull())


            var workerResult: Result = Result.failure()
            userRepository.postReel(
                images = mediaParts,
                reelName = reelNamePart,
                date = datePart,
                description = descriptionPart,
                sharedOnSocial = sharedOnSocialPart,
                location = locationPart,
                tagPeople = tagPeoplePart,
                userId = userIdPart,
            ).collect {
                when (it) {
                    is NetworkResponse.Error -> {
                        Log.d(TAG, "doWork: ERROR ${it.error}")
                        workerResult = Result.failure()
                    }

                    is NetworkResponse.Loading -> {
                        Log.d(TAG, "doWork: LOADING")
                    }

                    is NetworkResponse.Reset -> {}
                    is NetworkResponse.Success -> {
                        Log.d(TAG, "doWork: SUCCESS ${it.data}")
                        workerResult = Result.success()
                    }
                }
                Log.d(TAG, "Response $it")
            }
            return workerResult
        } catch (e: Exception) {
            Log.d(TAG, "Exception $e")
            return Result.failure()
        }
    }


    private fun createForegroundInfo(notification: Notification): ForegroundInfo {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            ForegroundInfo(NOTIFICATION_ID, notification)
        }
    }

    private fun getFileFromUri(uri: Uri): File? {
        Log.d(TAG, "getFileFromUri: $uri")
        val contentResolver: ContentResolver = applicationContext.contentResolver
        var inputStream: InputStream? = null
        try {
            inputStream = contentResolver.openInputStream(uri)
            if (inputStream == null) {
                Log.e(TAG, "Failed to open input stream for URI: $uri")
                return null
            }

            val fileName = getFileName(uri)
            val file = File.createTempFile("temp_", fileName, applicationContext.cacheDir)

            FileOutputStream(file).use { outputStream ->
                val buffer = ByteArray(4 * 1024) // 4kb buffer
                var read: Int
                while (inputStream.read(buffer).also { read = it } != -1) {
                    outputStream.write(buffer, 0, read)
                }
                outputStream.flush()
            }
            Log.d(TAG, "Created temp file: ${file.absolutePath}")
            return file
        } catch (e: Exception) {
            Log.e(TAG, "Error converting Uri to File", e)
            return null
        } finally {
            inputStream?.close()
        }
    }

    private fun getFileName(uri: Uri): String {
        var name = "unknown"
        val contentResolver = applicationContext.contentResolver
        val cursor: Cursor? = contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val displayNameColumn = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (displayNameColumn >= 0) {
                    name = it.getString(displayNameColumn)
                }
            }
        }
        Log.d(TAG, "getFileName: $name")
        return name
    }

    companion object {
        private const val NOTIFICATION_ID = 1
    }

    @SuppressLint("MissingPermission")
    private fun updateNotificationProgress(contentText: String, progress: Int, maxProgress: Int) {
        notificationBuilder.setContentText(contentText)
            .setProgress(maxProgress, progress, false)
        NotificationManagerCompat.from(applicationContext)
            .notify(notificationId, notificationBuilder.build())
    }

    @SuppressLint("MissingPermission")
    private fun updateNotification(contentText: String) {
        notificationBuilder.setContentText(contentText)
            .setProgress(0, 0, false) // Remove progress bar
            .setOngoing(false) // Allow dismissal when done
        NotificationManagerCompat.from(applicationContext)
            .notify(notificationId, notificationBuilder.build())
    }

}