package com.example.lab1.testutil

import com.example.lab1.core.coroutines.DispatcherProvider
import kotlinx.coroutines.CoroutineDispatcher

/** All three dispatchers are the same test dispatcher. */
class TestDispatchers(dispatcher: CoroutineDispatcher) : DispatcherProvider {
    override val main: CoroutineDispatcher = dispatcher
    override val io: CoroutineDispatcher = dispatcher
    override val default: CoroutineDispatcher = dispatcher
}
