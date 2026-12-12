package com.example.lab1.testutil

import com.example.lab1.domain.model.BleDevice
import com.example.lab1.domain.model.ConnectionState
import com.example.lab1.domain.repository.BleConnector
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

class FakeBleConnector : BleConnector {
    val connection = MutableStateFlow<ConnectionState>(ConnectionState.Idle)
    val incomingFlow = MutableSharedFlow<String>(extraBufferCapacity = 8)

    override val state: StateFlow<ConnectionState> = connection
    override val incoming: SharedFlow<String> = incomingFlow

    val sent = mutableListOf<String>()
    var deliver = true
    var connectResult: ConnectionState = ConnectionState.Connected
    var disconnectCalls = 0
        private set

    override suspend fun connect(device: BleDevice) {
        connection.value = connectResult
    }

    override fun disconnect() {
        disconnectCalls++
        connection.value = ConnectionState.Disconnected
    }

    override suspend fun sendData(data: String): Boolean {
        sent += data
        return deliver
    }
}
