package com.example.lab1.data.local.prefs

import javax.inject.Qualifier

/** Marks the SharedPreferences file with the installation identifier. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DevicePrefs
