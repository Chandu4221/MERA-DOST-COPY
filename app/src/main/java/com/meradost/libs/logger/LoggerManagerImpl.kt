package com.meradost.libs.logger

import android.util.Log
import com.meradost.libs.logger.LoggerManager
import javax.inject.Inject

/**
 * implementation class of the LoggerManager interface.
 *
 * @see LoggerManager - Interface for logging exceptions
 * */
class LoggerManagerImpl @Inject constructor() : LoggerManager {
    override fun logException(className: String, methodName: String, exception: Throwable) {
        Log.d(className, "$methodName - ${exception.message}")
    }
}