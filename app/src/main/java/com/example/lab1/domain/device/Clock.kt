package com.example.lab1.domain.device

/** Time source; a fake one makes the debounce and the timers testable. */
interface Clock {
    /** Monotonic time since boot, ms - for measuring intervals. */
    fun elapsedRealtime(): Long

    /** Wall-clock time, ms since 1970. */
    fun currentTimeMillis(): Long
}
