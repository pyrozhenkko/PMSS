package com.example.lab1.presentation.common

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarVisuals

/** Snackbar content that remembers whether it is an error, so the host can colour it. */
data class SafeBoxSnackbarVisuals(
    override val message: String,
    val isError: Boolean,
    override val actionLabel: String? = null,
    override val withDismissAction: Boolean = true,
    override val duration: SnackbarDuration = SnackbarDuration.Short
) : SnackbarVisuals
