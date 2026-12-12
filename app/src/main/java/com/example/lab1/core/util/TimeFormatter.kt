package com.example.lab1.core.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** The date/time patterns shared by the UI and the logs. SimpleDateFormat is not thread-safe, so one per call. */
object TimeFormatter {
    private const val TIME = "HH:mm:ss"
    private const val TIME_MILLIS = "HH:mm:ss.SSS"
    private const val DATE_TIME = "dd.MM HH:mm:ss"

    fun time(millis: Long): String = format(TIME, millis)

    fun timeMillis(millis: Long): String = format(TIME_MILLIS, millis)

    fun dateTime(millis: Long): String = format(DATE_TIME, millis)

    private fun format(pattern: String, millis: Long): String =
        SimpleDateFormat(pattern, Locale.getDefault()).format(Date(millis))
}
