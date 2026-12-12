package com.example.lab1.presentation.monitor

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab1.domain.model.AccessClass
import com.example.lab1.domain.model.ConnectionState
import com.example.lab1.domain.model.DashboardSnapshot
import com.example.lab1.domain.model.GuardState
import com.example.lab1.domain.model.Prediction
import com.example.lab1.domain.model.SafeState
import com.example.lab1.domain.model.SensorRecord
import com.example.lab1.presentation.common.ScreenColumn
import com.example.lab1.presentation.monitor.components.AiInsightsCard
import com.example.lab1.presentation.monitor.components.BleStatusCard
import com.example.lab1.presentation.monitor.components.CloudSyncCard
import com.example.lab1.presentation.monitor.components.QuickControlsCard
import com.example.lab1.presentation.monitor.components.RecentRecordsCard
import com.example.lab1.presentation.monitor.components.SafeStatusCard
import com.example.lab1.presentation.theme.SafeBoxTheme

/**
 * "Dashboard" tab (the main screen): the state of the safe and of every module of the system in real time -
 * the sensor, the AI, the cloud, the BLE hub, the quick actuator buttons and the last database records.
 * A pure function: State in, Action out. Easy to preview.
 */
@Composable
fun MonitorScreen(state: MonitorState, onAction: (MonitorAction) -> Unit, modifier: Modifier = Modifier) {
    ScreenColumn(modifier) {
        if (!state.sensorAvailable) {
            Text("The device has no light sensor (TYPE_LIGHT)", color = MaterialTheme.colorScheme.error)
        }
        SafeStatusCard(state.isSafeBreached, state.lightLevel)
        AiInsightsCard(state.ai)
        CloudSyncCard(status = state.syncStatus, isOnline = state.isOnline, deviceId = state.deviceId)
        BleStatusCard(state.dashboard.bleConnection)
        QuickControlsCard(state.guard, state.dashboard.actuators, onAction)
        RecentRecordsCard(state.dashboard.recentRecords, state.dashboard.pendingCount)
    }
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun MonitorScreenPreview() {
    val now = System.currentTimeMillis()
    val records = listOf(60f, 60f, 3f).mapIndexed { i, lux ->
        SensorRecord(
            id = i.toLong(), timestamp = now - i * 5000L, sensorValue = lux, actionTriggered = i == 1,
            state = if (lux > 15f) SafeState.OPEN else SafeState.CLOSED, synced = i > 0
        )
    }
    SafeBoxTheme {
        MonitorScreen(
            state = MonitorState(
                lightLevel = 60f,
                isSafeBreached = true,
                syncStatus = SyncStatus.Synced(now),
                deviceId = "safebox-1a2b3c4d",
                ai = AiState(
                    available = true,
                    prediction = Prediction(AccessClass.OPENED, 0.92f, listOf(0.01f, 0.05f, 0.92f, 0.02f))
                ),
                guard = GuardState(safeState = SafeState.OPEN, alarm = true, flashlight = true),
                dashboard = DashboardSnapshot(records, pendingCount = 1, bleConnection = ConnectionState.Connected)
            ),
            onAction = {}
        )
    }
}
