package com.example.lab1.presentation.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab1.core.logging.AppLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * The base of every screen ViewModel (MVI): one immutable State goes to the screen, the screen sends Actions
 * to [onAction] - the only entry point - and one-shot [UiEvent]s go through a Channel.
 */
abstract class MviViewModel<S : Any, A : Any>(initialState: S) : ViewModel() {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()

    // A Channel delivers every event exactly once (it is not repeated after a rotation)
    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events: Flow<UiEvent> = _events.receiveAsFlow()

    private val tag = "SafeBox/${javaClass.simpleName}"

    open fun onAction(action: A) = Unit

    protected val currentState: S get() = _state.value

    protected fun setState(reduce: S.() -> S) = _state.update { it.reduce() }

    protected fun showMessage(text: UiText) {
        _events.trySend(UiEvent.Message(text))
    }

    /** Logs the original error with the stack trace and shows the user-safe text. */
    protected fun reportError(throwable: Throwable, what: String = "Unexpected error") {
        AppLog.e(tag, what, throwable)
        showError(throwable)
    }

    /** Only shows the toast, for an error that has already been logged where it happened. */
    protected fun showError(throwable: Throwable) {
        _events.trySend(UiEvent.Error(throwable.toUiText()))
    }

    /** viewModelScope.launch where an uncaught exception becomes an error message instead of a crash. */
    protected fun launchSafely(block: suspend CoroutineScope.() -> Unit): Job = viewModelScope.launch {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            reportError(e)
        }
    }
}
