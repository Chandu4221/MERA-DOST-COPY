package com.meradost.di.data.remote

import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.meradost.BuildConfig
import com.meradost.config.AppConstants
import com.meradost.data.remote.api.MeraDostApi
import com.meradost.libs.dataStore.DataStoreManager
import com.meradost.ui.MainActivity
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

/**
 * THIS IS A DAGGER HILT MODULE FOR PROVIDING
 * RETROFIT DEPENDENCIES, OKHTTP CLIENT AND ALSO LOGGING INTERCEPTORS
 * THIS IS MADE SINGLETON SO THAT ONLY ONE INSTANCE IS AVAILABLE THROUGHOUT THE APPLICATION
 * */

@InstallIn(SingletonComponent::class)
@Module
object ApiModule {
    private const val BASE_URL = BuildConfig.BASE_URL

    /**
     * HTTP LOGGING INTERCEPTOR FOR LOGGING API REQUESTS AND RESPONSES
     * @see providesOkHttpClient - this is used to add this interceptor to the okhttp client
     * */
    @Singleton
    @Provides
    fun httpLoggingInterceptor(): HttpLoggingInterceptor {
        val TAG = ApiModule::httpLoggingInterceptor.name
        return HttpLoggingInterceptor { msg -> Log.d(TAG, msg) }.apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    /**
     * AUTH INTERCEPTOR FOR ADDING AUTHENTICATION TOKEN TO EACH REQUEST
     * @param token - authentication token to add to each request
     * @see providesOkHttpClient - this is used to add this interceptor to the okhttp client
     * */
    private fun authInterceptor(
        dataStoreManager: DataStoreManager
    ): Interceptor =
        Interceptor { chain: Interceptor.Chain ->
            val originalRequest = chain.request()
            val originalHttpUrl = originalRequest.url
            val newHttpUrl = originalHttpUrl.newBuilder()
                .build()

            val token = dataStoreManager.getStringPreferenceKey(AppConstants.ACCESS_TOKEN_KEY)

            val newRequestBuilder = originalRequest.newBuilder()
                .addHeader("Accept", "application/json")
                .addHeader("Content-Type", "application/json")
                .apply {
                    if (!token.isNullOrEmpty()) {
                        addHeader("Authorization", "Bearer $token")
                    }
                }
                .addHeader(
                    "x-device-info", "${Build.MANUFACTURER} ${Build.MODEL} ${Build.VERSION.RELEASE}"
                )
                .addHeader("x-app-version", BuildConfig.VERSION_NAME)
                .addHeader("x-app-version-code", BuildConfig.VERSION_CODE.toString())
                .url(newHttpUrl)
                .build()
            return@Interceptor chain.proceed(newRequestBuilder)
        }

    /**
     * UNAUTHORISED INTERCEPTOR FOR HANDLING UNAUTHORISED REQUESTS
     * IF THE REQUEST IS UNAUTHORISED, THE USER IS LOGGED OUT AND NAVIGATED TO THE LOGIN SCREEN
     * */
    private fun unauthorisedInterceptor(
        dataStoreManager: DataStoreManager,
        context: Context,
    ): Interceptor {
        return Interceptor { chain ->
            val request = chain.request()
            val response = chain.proceed(request)
            if (response.code == 401) { // Unauthorized
                // HANDLE LOGOUT AND NAVIGATE TO LOGIN SCREEN
                CoroutineScope(Dispatchers.IO).launch {
                    // CHECK IF HAS PREFERENCES KEY
                    val hasPreferenceKey =
                        dataStoreManager.hasPreferenceKey(key = AppConstants.ACCESS_TOKEN_KEY)
                    // IF HAS KEY THEN REMOVE IT
                    if (hasPreferenceKey) {
                        val res = async {
                            // dataStoreManager.removePreferenceKey(key = AppConstants.ACCESS_TOKEN_KEY)
                            dataStoreManager.clearPreferences()
                        }
                        res.await()
                        withContext(Dispatchers.Main) {
                            navigateToLoginScreen(context)
                        }
                    }
                }
            }
            response
        }
    }

    private fun navigateToLoginScreen(context: Context) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        context.startActivity(intent)
    }


    /**
     * DAGGER HILT MODULE FOR PROVIDING RETROFIT DEPENDENCIES, OKHTTP CLIENT AND ALSO LOGGING INTERCEPTORS,
     * IT ALSO TAKES CARE OF PROVIDING THE DATA STORE MANAGER DEPENDENCY
     *
     * @param dataStoreManager - data store manager to get the authentication token from the data store
     * @see DataStoreManager - Interface for data store manager
     * @see com.meradost.libs.dataStore.DataStoreManagerImpl - Implementation of data store manager
     *
     * */
    @Provides
    @Singleton
    fun providesOkHttpClient(
        dataStoreManager: DataStoreManager,
        @ApplicationContext context: Context,
    ): OkHttpClient {
        return OkHttpClient().newBuilder()
            .addInterceptor(authInterceptor(dataStoreManager = dataStoreManager))
//            .addInterceptor(
//                unauthorisedInterceptor(
//                    dataStoreManager = dataStoreManager,
//                    context = context,
//                )
//            )
            .addInterceptor(httpLoggingInterceptor())
            .build()
    }

    /**
     * DAGGER HILT MODULE FOR PROVIDING RETROFIT INSTANCE FOR MAKING API CALLS
     * @param okHttpClient - ok http client to add the interceptors to the retrofit
     * @see providesOkHttpClient - this function provides the ok http client
     * */
    @Singleton
    @Provides
    fun providesRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .baseUrl(BASE_URL)
            .build()
    }


    /**
     *  DAGGER HILT MODULE FOR PROVIDING THE API INSTANCE
     *  @param retrofit - retrofit instance to create the api instance
     *  @see providesRetrofit - this function provides the retrofit instance with base url and converter factory
     * */
    @Singleton
    @Provides
    fun providesApi(retrofit: Retrofit): MeraDostApi {
        return retrofit.create(MeraDostApi::class.java)
    }
    
}