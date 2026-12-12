package com.example.lab1

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Hilt generates the dependency graph of the whole app from this class. */
@HiltAndroidApp
class SafeBoxApp : Application()
