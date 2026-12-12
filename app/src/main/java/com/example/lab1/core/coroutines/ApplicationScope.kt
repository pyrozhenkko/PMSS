package com.example.lab1.core.coroutines

import javax.inject.Qualifier

/** Marks the CoroutineScope that lives as long as the application process. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
