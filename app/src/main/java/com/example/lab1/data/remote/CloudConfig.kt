package com.example.lab1.data.remote

/** Where the cloud database lives; the values come from local.properties through BuildConfig. */
data class CloudConfig(val dbUrl: String, val namespace: String?) {
    /** false - FIREBASE_DB_URL is not set, the app works offline only. */
    val isConfigured: Boolean get() = dbUrl.isNotBlank()

    /** Retrofit requires a valid base URL even when the database is not configured. */
    val baseUrl: String get() = dbUrl.ifBlank { FALLBACK_BASE_URL }

    private companion object {
        const val FALLBACK_BASE_URL = "http://localhost/"
    }
}
