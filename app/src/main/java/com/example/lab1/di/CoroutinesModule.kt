package com.example.lab1.di

import com.example.lab1.core.coroutines.ApplicationScope
import com.example.lab1.core.coroutines.DefaultDispatcherProvider
import com.example.lab1.core.coroutines.DispatcherProvider
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CoroutinesModule {

    @Binds
    @Singleton
    abstract fun bindDispatchers(impl: DefaultDispatcherProvider): DispatcherProvider

    companion object {
        /** SupervisorJob - a failure of one background task does not cancel the others. */
        @Provides
        @Singleton
        @ApplicationScope
        fun provideApplicationScope(dispatchers: DispatcherProvider): CoroutineScope =
            CoroutineScope(SupervisorJob() + dispatchers.default)
    }
}
