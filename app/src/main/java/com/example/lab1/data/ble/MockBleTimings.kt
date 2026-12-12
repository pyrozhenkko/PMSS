package com.example.lab1.data.ble

/** Parameters of the virtual BLE device: delays and failures reproduce the behaviour of a real one. */
object MockBleTimings {
    const val SCAN_DURATION_MS = 2000L
    const val CONNECT_DELAY_MS = 800L
    const val CONNECT_TIMEOUT_MS = 3000L
    const val WRITE_DELAY_MS = 300L
    const val MAX_RETRIES = 3
    const val RETRY_BASE_DELAY_MS = 400L
    const val FAILURE_RATE = 0.1f
    const val NOTIFY_PERIOD_MS = 5000L
}
