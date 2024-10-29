package com.meradost.di.data.repositories

import com.meradost.data.repositories.auth.AuthRepository
import com.meradost.data.repositories.auth.AuthRepositoryImpl
import com.meradost.data.repositories.user.UserRepository
import com.meradost.data.repositories.user.UserRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * THIS IS A DAGGER HILT MODULE FOR PROVIDING
 * "REPOSITORIES" AS THE DEPENDENCY
 *
 * WE USE ABSTRACT CLASS BECAUSE WE ARE USING BINDS INSTEAD OF PROVIDES
 * BINDING THE REPOSITORIES WITH THEIR IMPLEMENTATION CLASSES
 * */
@InstallIn(SingletonComponent::class)
@Module
abstract class RepositoriesModule {

    // BINDING THE AUTH REPOSITORY WITH THEIR IMPLEMENTATION CLASS
    @Binds
    @Singleton
    abstract fun bindsAuthRepository(authRepositoryImpl: AuthRepositoryImpl): AuthRepository

    // BINDING THE USER REPOSITORY WITH THEIR IMPLEMENTATION CLASS
    @Binds
    @Singleton
    abstract fun bindsUserRepository(userRepositoryImpl: UserRepositoryImpl): UserRepository

}