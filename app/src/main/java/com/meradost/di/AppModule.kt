package com.meradost.di

import android.content.Context
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.bumptech.glide.Glide
import com.bumptech.glide.RequestManager
import com.github.marlonlom.utilities.timeago.TimeAgo
import com.github.marlonlom.utilities.timeago.TimeAgoMessages
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.Strictness
import com.meradost.di.qualifiers.TimeAgoFormatter
import com.meradost.libs.base64Encoder.Base64Encoder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.Locale
import javax.inject.Singleton


/**
 * THIS IS APP LEVEL DAGGER MODULE FOR PROVIDING
 * DEPENDENCIES THAT WILL BE USED THROUGHOUT THE APP
 * */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // PROVIDING GLIDE REQUEST MANAGER
    // THIS WILL BE USED TO LOAD IMAGES FROM URL
    @Provides
    @Singleton
    fun providesRequestManager(@ApplicationContext application: Context): RequestManager {
        return Glide.with(application)
    }

    // PROVIDES EXO PLAYER MODULE
    // THIS WILL BE USED TO PLAY VIDEOS
    @Provides
    @Singleton
    fun providesExoPlayer(@ApplicationContext application: Context): ExoPlayer {
        return ExoPlayer.Builder(application).build().apply {
            repeatMode = Player.REPEAT_MODE_ONE
        }
    }

    // PROVIDES FIREBASE DATABASE
    // THIS WILL BE USED TO STORE DATA IN FIREBASE DATABASE
    @Provides
    @Singleton
    fun providesFirebaseDatabase(): FirebaseDatabase {
        return FirebaseDatabase.getInstance()
    }

    @Provides
    @Singleton
    fun providesFirebaseCrashlytics(): FirebaseCrashlytics {
        return FirebaseCrashlytics.getInstance()
    }

    @Provides
    @Singleton
    fun providesFirebaseMessaging(): FirebaseMessaging {
        return FirebaseMessaging.getInstance()
    }

    // PROVIDERS BASE64 ENCODER
    @Provides
    @Singleton
    fun providesBase64Encoder(): Base64Encoder {
        return Base64Encoder()
    }

    @Provides
    @Singleton
    fun providesGson(): Gson {
        return GsonBuilder().setStrictness(Strictness.LENIENT).create()
    }


    @Provides
    @Singleton
    fun providesTimeAgoMessages(): TimeAgoMessages {
        val localeByLanguageTag = Locale.forLanguageTag("en") // ENGLISH
        return TimeAgoMessages.Builder().withLocale(localeByLanguageTag).build()
    }

    @Provides
    @Singleton
    @TimeAgoFormatter
    @JvmSuppressWildcards
    fun providesTimeAgoFormatter(messages: TimeAgoMessages): (Long) -> String {
        return { timeInMillis -> TimeAgo.using(timeInMillis, messages) }
    }
}