package com.example.lab1.presentation.analytics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Connects the Analytics screen to its ViewModel. */
@Composable
fun AnalyticsRoute(viewModel: AnalyticsViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AnalyticsScreen(state = state, modifier = modifier)
}
