package com.example.lab1.presentation.control

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Connects the Control screen to its ViewModel. */
@Composable
fun ControlRoute(viewModel: ControlViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ControlScreen(state = state, onAction = viewModel::onAction, modifier = modifier)
}
