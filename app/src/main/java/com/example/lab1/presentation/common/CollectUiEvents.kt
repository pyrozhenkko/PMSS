package com.example.lab1.presentation.common

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.example.lab1.presentation.mvi.UiEvent
import kotlinx.coroutines.flow.Flow

/** Shows every one-shot event of a ViewModel as a pop-up message. */
@Composable
fun CollectUiEvents(events: Flow<UiEvent>, snackbarHostState: SnackbarHostState) {
    val context = LocalContext.current
    LaunchedEffect(events) {
        events.collect { event ->
            val visuals = when (event) {
                is UiEvent.Message -> SafeBoxSnackbarVisuals(event.text.asString(context), isError = false)
                is UiEvent.Error -> SafeBoxSnackbarVisuals(event.text.asString(context), isError = true)
            }
            snackbarHostState.showSnackbar(visuals)
        }
    }
}
