package com.example.lab1.core.logging

import android.util.Log
import com.example.lab1.BuildConfig

/**
 * The single entry to Logcat. Debug and info messages exist only in the debug build (R8 also strips them
 * from the release code); errors are always logged with the original stack trace.
 */
object AppLog {
    fun d(tag: String, message: String) {
        if (BuildConfig.DEBUG) Log.d(tag, message)
    }

    fun i(tag: String, message: String) {
        if (BuildConfig.DEBUG) Log.i(tag, message)
    }

    fun w(tag: String, message: String, throwable: Throwable? = null) {
        if (BuildConfig.DEBUG) Log.w(tag, message, throwable)
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        Log.e(tag, message, throwable)
    }
}
