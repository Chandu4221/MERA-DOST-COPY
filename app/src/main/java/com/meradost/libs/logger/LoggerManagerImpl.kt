package com.meradost.libs.logger

import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import javax.inject.Inject

/**
 * implementation class of the LoggerManager interface.
 *
 * @see LoggerManager - Interface for logging exceptions
 * */
class LoggerManagerImpl @Inject constructor(private val firebaseCrashlytics: FirebaseCrashlytics) :
    LoggerManager {
    override fun logException(className: String, methodName: String, exception: Throwable) {
        Log.d(className, "$methodName - ${exception.message}")
        firebaseCrashlytics.log("$className -> $methodName")
        firebaseCrashlytics.recordException(exception)
    }
}