package com.example.lab1.di

import com.example.lab1.BuildConfig
import com.example.lab1.data.remote.CloudConfig
import com.example.lab1.data.remote.api.CloudApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /** The database URL comes from local.properties through BuildConfig, not from the code. */
    @Provides
    @Singleton
    fun provideCloudConfig(): CloudConfig = CloudConfig(
        dbUrl = BuildConfig.FIREBASE_DB_URL,
        namespace = BuildConfig.FIREBASE_DB_NS.ifBlank { null }
    )

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val builder = OkHttpClient.Builder()
        // Request bodies are logged only in the debug build
        if (BuildConfig.DEBUG) {
            builder.addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
        }
        return builder.build()
    }

    @Provides
    @Singleton
    fun provideCloudApi(config: CloudConfig, client: OkHttpClient): CloudApi =
        Retrofit.Builder()
            .baseUrl(config.baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CloudApi::class.java)
}
