package com.example.lab1.core.coroutines

import kotlinx.coroutines.CoroutineDispatcher

/** Dispatchers behind an interface, so the tests can run everything on one virtual-time scheduler. */
interface DispatcherProvider {
    val main: CoroutineDispatcher
    val io: CoroutineDispatcher
    val default: CoroutineDispatcher
}
