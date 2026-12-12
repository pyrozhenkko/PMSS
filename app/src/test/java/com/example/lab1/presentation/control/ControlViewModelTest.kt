package com.example.lab1.presentation.control

import com.example.lab1.domain.model.CommandSource
import com.example.lab1.testutil.MviTestBase
import kotlinx.coroutines.test.runCurrent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ControlViewModelTest : MviTestBase() {

    @Test
    fun startsWithTheStateOfTheGuard() = vmTest {
        val viewModel = ControlViewModel(createGuard()).track()
        runCurrent()
        val state = viewModel.state.value
        assertTrue(state.armed)
        assertTrue(state.cloudControlAvailable)
        assertEquals(CommandSource.AUTO, state.source)
    }

    @Test
    fun manualAlarm_reachesTheActuatorAndTheState() = vmTest {
        val viewModel = ControlViewModel(createGuard()).track()
        viewModel.onAction(ControlAction.SetAlarm(true))
        runCurrent()
        assertTrue(actuator.state.value.alarmOn)
        assertTrue(viewModel.state.value.actuators.alarmOn)
        assertEquals(CommandSource.MANUAL, viewModel.state.value.source)

        viewModel.onAction(ControlAction.ResetAlarm)
        runCurrent()
        assertFalse(viewModel.state.value.actuators.alarmOn)
    }

    @Test
    fun flashlight_andArmed_areForwarded() = vmTest {
        val viewModel = ControlViewModel(createGuard()).track()
        viewModel.onAction(ControlAction.SetFlashlight(true))
        viewModel.onAction(ControlAction.SetArmed(false))
        runCurrent()
        assertTrue(viewModel.state.value.actuators.flashlightOn)
        assertFalse(viewModel.state.value.armed)
        assertEquals(listOf(false), cloud.armedValues)
    }
}
