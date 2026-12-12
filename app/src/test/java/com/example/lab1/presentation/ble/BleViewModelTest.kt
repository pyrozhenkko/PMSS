package com.example.lab1.presentation.ble

import com.example.lab1.domain.model.BleDevice
import com.example.lab1.domain.model.BleProtocol
import com.example.lab1.domain.model.ConnectionState
import com.example.lab1.domain.model.EventTypes
import com.example.lab1.presentation.mvi.UiEvent
import com.example.lab1.testutil.FakeBleConnector
import com.example.lab1.testutil.FakeBleScanner
import com.example.lab1.testutil.MviTestBase
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BleViewModelTest : MviTestBase() {

    private val device = BleDevice("SafeBox-Lock-14", "AA:BB:CC", -50)
    private val connector = FakeBleConnector()

    private fun createViewModel(scanner: FakeBleScanner = FakeBleScanner(listOf(device))) =
        BleViewModel(scanner, connector, createGuard(), clock).track()

    @Test
    fun scan_collectsDevicesAndStops() = vmTest {
        val viewModel = createViewModel()
        runCurrent()
        viewModel.onAction(BleAction.Scan)
        runCurrent()
        assertTrue(viewModel.state.value.isScanning)
        assertEquals(ConnectionState.Scanning, viewModel.state.value.status)
        advanceTimeBy(150)
        runCurrent()
        assertFalse(viewModel.state.value.isScanning)
        assertEquals(listOf(device), viewModel.state.value.devices)
        assertTrue(viewModel.state.value.terminal.any { it.contains("FOUND: SafeBox-Lock-14") })
    }

    @Test
    fun scanFailure_doesNotLeaveTheProgressBarSpinning_andIsReported() = vmTest {
        val viewModel = createViewModel(FakeBleScanner(emptyList(), failWith = IllegalStateException("radio off")))
        val events = collectEvents(viewModel)
        viewModel.onAction(BleAction.Scan)
        advanceTimeBy(500)
        runCurrent()
        assertFalse(viewModel.state.value.isScanning)
        assertTrue(events.single() is UiEvent.Error)
    }

    @Test
    fun connect_remembersTheDevice_andDisconnectForgetsIt() = vmTest {
        val viewModel = createViewModel()
        runCurrent()
        viewModel.onAction(BleAction.Connect(device))
        runCurrent()
        assertEquals(device, viewModel.state.value.connectedDevice)

        viewModel.onAction(BleAction.Disconnect)
        runCurrent()
        assertNull(viewModel.state.value.connectedDevice)
        assertEquals(1, connector.disconnectCalls)
    }

    @Test
    fun connectionError_clearsTheConnectedDevice() = vmTest {
        val viewModel = createViewModel()
        viewModel.onAction(BleAction.Connect(device))
        runCurrent()
        connector.connection.value = ConnectionState.Error("timeout")
        runCurrent()
        assertNull(viewModel.state.value.connectedDevice)
        assertTrue(viewModel.state.value.terminal.any { it.contains("Error (timeout)") })
    }

    @Test
    fun alarmOnCommand_raisesTheAlarmAndIsSentToTheHubOnce() = vmTest {
        val viewModel = createViewModel()
        runCurrent()
        viewModel.onAction(BleAction.Connect(device))
        runCurrent()
        viewModel.onAction(BleAction.SendCommand(BleProtocol.CMD_ALARM_ON))
        runCurrent()
        assertTrue(actuator.state.value.alarmOn)
        assertEquals(listOf(BleProtocol.CMD_ALARM_ON), connector.sent)
    }

    @Test
    fun alarmOffCommand_silencesTheAlarm() = vmTest {
        val viewModel = createViewModel()
        runCurrent()
        viewModel.onAction(BleAction.Connect(device))
        runCurrent()
        viewModel.onAction(BleAction.SendCommand(BleProtocol.CMD_ALARM_ON))
        runCurrent()
        viewModel.onAction(BleAction.SendCommand(BleProtocol.CMD_ALARM_OFF))
        runCurrent()
        assertFalse(actuator.state.value.alarmOn)
        assertEquals(BleProtocol.CMD_ALARM_OFF, connector.sent.last())
    }

    @Test
    fun lockCommand_goesToTheCloudLog_andToTheHub() = vmTest {
        val viewModel = createViewModel()
        runCurrent()
        viewModel.onAction(BleAction.Connect(device))
        runCurrent()
        viewModel.onAction(BleAction.SendCommand(BleProtocol.CMD_LOCK))
        runCurrent()
        assertTrue(cloud.events.any { it.first == EventTypes.BLE_PREFIX + BleProtocol.CMD_LOCK })
        assertEquals(listOf(BleProtocol.CMD_LOCK), connector.sent)
    }

    @Test
    fun commandWithoutAHub_isReportedInTheTerminal() = vmTest {
        val viewModel = createViewModel()
        runCurrent()
        viewModel.onAction(BleAction.SendCommand(BleProtocol.CMD_UNLOCK))
        runCurrent()
        assertTrue(connector.sent.isEmpty())
        assertTrue(viewModel.state.value.terminal.last().contains("no hub connected"))
    }

    @Test
    fun undeliveredCommand_isMarkedInTheTerminal() = vmTest {
        val viewModel = createViewModel()
        runCurrent()
        viewModel.onAction(BleAction.Connect(device))
        runCurrent()
        connector.deliver = false
        viewModel.onAction(BleAction.SendCommand(BleProtocol.CMD_LOCK))
        runCurrent()
        assertTrue(viewModel.state.value.terminal.last().contains("not delivered"))
    }

    @Test
    fun incomingNotification_appearsInTheTerminal() = vmTest {
        val viewModel = createViewModel()
        runCurrent()
        connector.incomingFlow.emit("STATUS:LOCKED")
        runCurrent()
        assertTrue(viewModel.state.value.terminal.any { it.contains("RX <- STATUS:LOCKED") })
    }

    @Test
    fun permissionDenied_showsAMessageAndLogsInTheTerminal() = vmTest {
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)
        viewModel.onAction(BleAction.PermissionDenied)
        runCurrent()
        assertTrue(events.single() is UiEvent.Message)
        assertTrue(viewModel.state.value.terminal.last().contains("permissions"))
    }

    @Test
    fun terminal_keepsOnlyTheLastLines() = vmTest {
        val viewModel = createViewModel()
        runCurrent()
        repeat(150) { connector.incomingFlow.emit("line $it") ; runCurrent() }
        assertEquals(100, viewModel.state.value.terminal.size)
        assertTrue(viewModel.state.value.terminal.last().endsWith("line 149"))
    }
}
