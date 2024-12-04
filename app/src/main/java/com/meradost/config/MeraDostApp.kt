package com.meradost.config

import android.app.Application
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MeraDostApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // INITIALIZE FIREBASE
        FirebaseApp.initializeApp(this)
    }
}