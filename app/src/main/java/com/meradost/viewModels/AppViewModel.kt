package com.meradost.viewModels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    private val firebaseMessaging: FirebaseMessaging
) : ViewModel() {
    private val TAG = this::class.java.simpleName

    // MutableStateFlow to store the FCM token
    private val _fcmToken = MutableStateFlow<String?>(null)
    val fcmToken: LiveData<String?> get() = _fcmToken.asLiveData()

    init {
        generateFcmToken()
    }

    private fun generateFcmToken() {
        firebaseMessaging.token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                _fcmToken.value = token
                Log.d(TAG, "FCM Token: $token")
            } else {
                Log.e(TAG, "Failed to get FCM token", task.exception)
            }

        }
    }
}