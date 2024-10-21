package com.meradost.di.libs.dataValidation

import com.meradost.libs.dataValidation.DataValidationManager
import com.meradost.libs.dataValidation.DataValidationManagerImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 *  THIS IS A DAGGER MODULE FOR PROVIDING
 *  DATA VALIDATION MANAGER IMPLEMENTATION
 *
 *  @see DataValidationManager - THIS IS THE INTERFACE
 *  @See DataValidationManagerImpl - THIS IS THE IMPLEMENTATION OF THE DATA VALIDATION MANAGER INTERFACE
 * */
@InstallIn(SingletonComponent::class)
@Module
abstract class DataValidationModule {

    @Binds
    @Singleton
    abstract fun bindDataValidationManager(
        dataValidationManagerImpl: DataValidationManagerImpl
    ): DataValidationManager

}