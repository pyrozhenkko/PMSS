package com.example.lab1.di

import android.content.Context
import android.content.SharedPreferences
import com.example.lab1.data.device.SharedPrefsDeviceIdProvider
import com.example.lab1.data.local.prefs.DevicePrefs
import com.example.lab1.data.local.prefs.GuardPrefs
import com.example.lab1.data.local.prefs.GuardSettingsStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PreferencesModule {

    @Provides
    @Singleton
    @GuardPrefs
    fun provideGuardPrefs(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences(GuardSettingsStorage.PREFS_NAME, Context.MODE_PRIVATE)

    @Provides
    @Singleton
    @DevicePrefs
    fun provideDevicePrefs(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences(SharedPrefsDeviceIdProvider.PREFS_NAME, Context.MODE_PRIVATE)
}
