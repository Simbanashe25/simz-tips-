package com.example.data.remote

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object PitchApiClient {

    const val BASE_URL = "https://api.pitchapi.dev/v1/"
    private const val PLACEHOLDER_KEY = "MY_PITCHAPI_API_KEY"

    fun hasValidApiKey(): Boolean {
        val key = BuildConfig.PITCHAPI_API_KEY
        return key.isNotBlank() && key != PLACEHOLDER_KEY
    }

    private val authInterceptor = Interceptor { chain ->
        val apiKey = BuildConfig.PITCHAPI_API_KEY.trim()
        val request = if (apiKey.isNotEmpty() && apiKey != PLACEHOLDER_KEY) {
            chain.request().newBuilder()
                .addHeader("X-API-KEY", apiKey)
                .addHeader("Accept", "application/json")
                .build()
        } else {
            chain.request().newBuilder()
                .addHeader("Accept", "application/json")
                .build()
        }
        chain.proceed(request)
    }

    // BASIC logging avoids ever printing X-API-KEY headers or payloads in logs.
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    val api: PitchApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(PitchApiService::class.java)
    }
}
