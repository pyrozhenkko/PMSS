package com.example.lab1.data.repository

import com.example.lab1.data.remote.firebase.FirebaseControlSource
import com.example.lab1.domain.model.CommandSource
import com.example.lab1.domain.model.ControlCommand
import com.example.lab1.domain.model.DeviceStatus
import com.example.lab1.domain.model.SafeState
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CloudControlRepositoryImplTest {

    private val firebase = mockk<FirebaseControlSource>(relaxed = true)
    private val repository = CloudControlRepositoryImpl(firebase)

    @Test
    fun commandsAndAvailability_comeFromFirebase() = runTest {
        val command = ControlCommand(alarm = true)
        every { firebase.observe() } returns flowOf(command)
        every { firebase.isAvailable } returns true
        assertTrue(repository.isAvailable)
        assertEquals(listOf(command), repository.commands().let { flow ->
            val list = mutableListOf<ControlCommand>()
            flow.collect(list::add)
            list
        })
    }

    @Test
    fun outgoingCalls_areForwarded() {
        val status = DeviceStatus(alarm = true, flashlight = false, safeState = SafeState.OPEN, source = CommandSource.AUTO)
        repository.logEvent("ALARM_ON", 12f, "AUTO")
        repository.reportStatus(status)
        repository.setArmed(false)
        verify { firebase.logEvent("ALARM_ON", 12f, "AUTO") }
        verify { firebase.reportStatus(status) }
        verify { firebase.setArmed(false) }
    }
}
