package com.example.lab1.domain.model

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/** 15.0 -> "15", 12.5 -> "12.5", 12.25 -> "12.25": the shortest text the user can type back. */
fun Float.formatLux(): String =
    DecimalFormat("0.##", DecimalFormatSymbols(Locale.US)).format(this.toDouble())
