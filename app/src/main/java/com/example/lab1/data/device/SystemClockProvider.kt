package com.example.lab1.data.device

import android.os.SystemClock
import com.example.lab1.domain.device.Clock
import javax.inject.Inject

class SystemClockProvider @Inject constructor() : Clock {
    override fun elapsedRealtime(): Long = SystemClock.elapsedRealtime()

    override fun currentTimeMillis(): Long = System.currentTimeMillis()
}
