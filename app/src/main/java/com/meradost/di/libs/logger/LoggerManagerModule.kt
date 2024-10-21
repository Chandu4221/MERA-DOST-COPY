package com.meradost.di.libs.logger

import com.meradost.libs.logger.LoggerManager
import com.meradost.libs.logger.LoggerManagerImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * THIS IS A DAGGER HILT MODULE FOR PROVIDING
 * CRASH LOGGER, HELPS TO LOG EXCEPTIONS IN CLASS, METHOD
 *
 * WHENEVER `CRASH LOGGER` IS REQUIRED, DAGGER HILT WILL
 * TAKE CARE OF PROVIDING THE IMPLEMENTATION CLASS `CRASH LOGGER IMPL`
 *
 * @see LoggerManager - Interface for logging exceptions
 * */
@Module
@InstallIn(SingletonComponent::class)
abstract class LoggerManagerModule {

    @Binds
    @Singleton
    abstract fun bindCrashLogger(loggerManagerImpl: LoggerManagerImpl): LoggerManager

}