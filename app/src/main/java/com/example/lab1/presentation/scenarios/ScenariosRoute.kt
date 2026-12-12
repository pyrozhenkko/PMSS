package com.example.lab1.presentation.scenarios

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Connects the Scenarios screen to its ViewModel. */
@Composable
fun ScenariosRoute(viewModel: ScenariosViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ScenariosScreen(state = state, onAction = viewModel::onAction, modifier = modifier)
}
