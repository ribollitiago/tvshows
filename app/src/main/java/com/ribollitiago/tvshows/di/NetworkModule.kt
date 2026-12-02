package com.ribollitiago.tvshows.di

import com.ribollitiago.tvshows.data.remote.TvMazeApi
import dagger.Module
import dagger.Provides
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
object NetworkModule {

    @Provides @Singleton
    fun providesJson(): Json = Json { ignoreUnknownKeys = true}

    @Provides @Singleton
    fun provideRetrofit(client: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://api.tvmaze.com/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides @Singleton
    fun providesTvMazeApi(retrofit: Retrofit): TvMazeApi =
        retrofit.create(TvMazeApi::class.java)

    @Provides @Singleton
    fun provideOkHttp(): OkHttpClient = OkHttpClient.Builder().build()
}