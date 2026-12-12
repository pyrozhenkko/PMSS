package com.example.lab1.presentation.ble

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private val BLE_PERMISSIONS = arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)

/**
 * Connects the BLE screen to its ViewModel. The runtime permissions are requested here, before scanning,
 * as for real BLE (Android 12+): the screen itself stays a pure function of its State.
 */
@Composable
fun BleRoute(viewModel: BleViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        viewModel.onAction(if (result.values.all { it }) BleAction.Scan else BleAction.PermissionDenied)
    }
    BleScreen(
        state = state,
        onScanClick = { permissionLauncher.launch(BLE_PERMISSIONS) },
        onAction = viewModel::onAction,
        modifier = modifier
    )
}
