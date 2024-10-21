package com.meradost.libs.logger

/**
 * Interface for logging exceptions.
 * */
interface LoggerManager {
    /**
     * Logs the exception that occurred in the specified class and method.
     *
     * @param className - Name of the class where the exception occurred
     * @param methodName - Name of the method where the exception occurred
     * @param exception - The exception that occurred
     * */
    fun logException(className: String, methodName: String, exception: Throwable)
}