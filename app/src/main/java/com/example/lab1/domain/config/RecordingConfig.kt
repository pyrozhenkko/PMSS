package com.example.lab1.domain.config

/** How readings are recorded, kept and synchronized (Labs 3, 5, 7). */
object RecordingConfig {
    const val DELTA_LUX = 2f                     // significant change - record immediately
    const val INTERVAL_MS = 5000L                // otherwise record on a timer (heartbeat)
    const val INTERVAL_FAST_MS = 1000L           // more frequent records during an event
    const val CHART_POINTS = 50                  // last N points on the chart
    const val ALARM_LOG_SIZE = 20
    const val DASHBOARD_RECENT_RECORDS = 5       // the last DB records on the dashboard
    const val RETENTION_MS = 24 * 60 * 60 * 1000L
    const val NETWORK_TIMEOUT_MS = 10_000L
    const val PENDING_QUEUE_MAX = 200            // unsynced rows sent in one pass after the network is back
    const val STORAGE_FULL_TRIM = 500            // the oldest synced rows deleted when the disk is full
}
