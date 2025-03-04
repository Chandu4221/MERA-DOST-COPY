package com.meradost.config

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.WorkManager
import com.google.firebase.FirebaseApp
import com.meradost.libs.exoPlayerManager.ExoPlayerManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MeraDostApp : Application() {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory // Inject HiltWorkerFactory


    override fun onCreate() {
        super.onCreate()
        // INITIALIZE FIREBASE
        FirebaseApp.initializeApp(this)
        createNotificationChannel()
        setupWorkManager()
        ExoPlayerManager.initialize(applicationContext)
    }

    private fun setupWorkManager() {
        // Initialize WorkManager with HiltWorkerFactory
        val workManagerConfiguration = Configuration.Builder()
            .setWorkerFactory(workerFactory) // Use the injected workerFactory
            .build()

        WorkManager.initialize(this, workManagerConfiguration)
    }


    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = AppConstants.MERA_DOST_NOTIFICATION_CHANNEL
            val descriptionText = AppConstants.MERA_DOST_NOTIFICATION_CHANNEL_DESCRIPTION
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(
                AppConstants.MERA_DOST_NOTIFICATION_CHANNEL_ID,
                name,
                importance
            ).apply {
                description = descriptionText
            }
            // Register the channel with the system
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

}