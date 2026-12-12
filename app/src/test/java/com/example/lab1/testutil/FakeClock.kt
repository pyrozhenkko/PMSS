package com.example.lab1.testutil

import com.example.lab1.domain.device.Clock

class FakeClock(var elapsed: Long = 0L, var now: Long = 1_700_000_000_000L) : Clock {
    override fun elapsedRealtime(): Long = elapsed

    override fun currentTimeMillis(): Long = now

    fun advance(ms: Long) {
        elapsed += ms
        now += ms
    }
}
