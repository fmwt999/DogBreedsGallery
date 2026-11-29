package com.example.dogbreedsgallery.di

import com.example.dogbreedsgallery.data.remote.api.DogApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import com.example.dogbreedsgallery.BuildConfig

object NetworkModule {

    private const val BASE_URL =
        "https://api.thedogapi.com/v1/"

    private val loggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

    private val okHttpClient: OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request()
                    .newBuilder()
                    .addHeader("x-api-key", BuildConfig.DOG_API_KEY)
                    .build()

                chain.proceed(request)
            }
            .addInterceptor(loggingInterceptor)
            .build()

    private val moshi: Moshi =
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

    private val retrofit: Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(
                MoshiConverterFactory.create(moshi)
            )
            .build()

    val dogApiService: DogApiService =
        retrofit.create(DogApiService::class.java)
}
