package com.example.lab1.presentation.monitor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Connects the Dashboard screen to its ViewModel: the State flows in, the Actions flow out. */
@Composable
fun MonitorRoute(viewModel: MonitorViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    MonitorScreen(state = state, onAction = viewModel::onAction, modifier = modifier)
}
