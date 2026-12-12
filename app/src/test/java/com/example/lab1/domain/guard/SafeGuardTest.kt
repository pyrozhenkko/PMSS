package com.example.lab1.domain.guard

import com.example.lab1.domain.model.AccessClass
import com.example.lab1.domain.model.BleProtocol
import com.example.lab1.domain.model.CommandSource
import com.example.lab1.domain.model.ControlCommand
import com.example.lab1.domain.model.EventTypes
import com.example.lab1.domain.model.GuardSettings
import com.example.lab1.domain.model.LedStatus
import com.example.lab1.domain.model.SafeState
import com.example.lab1.domain.model.ScenarioAction
import com.example.lab1.domain.model.ScenarioCondition
import com.example.lab1.domain.model.ScenarioRule
import com.example.lab1.testutil.FakeActuator
import com.example.lab1.testutil.FakeClock
import com.example.lab1.testutil.FakeCloudControlRepository
import com.example.lab1.testutil.FakeScenarioRepository
import com.example.lab1.testutil.FakeSettingsRepository
import com.example.lab1.testutil.MainDispatcherRule
import com.example.lab1.testutil.TestDispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SafeGuardTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val actuator = FakeActuator()
    private val cloud = FakeCloudControlRepository()
    private val scenarios = FakeScenarioRepository()
    private val settings = FakeSettingsRepository()
    private val clock = FakeClock()

    private val guards = mutableListOf<SafeGuard>()

    private fun TestScope.createGuard(): SafeGuard {
        val guard = SafeGuard(actuator, cloud, scenarios, settings, clock, TestDispatchers(mainRule.dispatcher))
        guards += guard
        runCurrent()
        return guard
    }

    /**
     * The guard restarts its confirmation timer while the fake clock stands still, so the scheduler would
     * never become idle: the guard is stopped before runTest waits for it.
     */
    private fun guardTest(block: suspend TestScope.() -> Unit) = runTest {
        try {
            block()
        } finally {
            guards.forEach(SafeGuard::close)
        }
    }

    /** The light stays above the threshold for the whole confirmation time. */
    private fun TestScope.openTheSafe(guard: SafeGuard, lux: Float = 60f) {
        guard.onLight(lux)
        clock.advance(500)
        advanceTimeBy(501)
        runCurrent()
    }

    @Test
    fun startsClosedAndQuiet() = guardTest {
        val guard = createGuard()
        assertEquals(SafeState.CLOSED, guard.state.value.safeState)
        assertFalse(guard.state.value.alarm)
        assertFalse(actuator.state.value.alarmOn)
    }

    @Test
    fun lightHeldForTheConfirmTime_opensTheSafeAndRaisesTheAlarm() = guardTest {
        val guard = createGuard()
        guard.onLight(60f)
        // not yet: the debounce is still running
        assertEquals(SafeState.CLOSED, guard.state.value.safeState)
        clock.advance(500)
        advanceTimeBy(501)
        runCurrent()

        assertEquals(SafeState.OPEN, guard.state.value.safeState)
        assertTrue(guard.state.value.alarm)
        assertTrue(actuator.state.value.alarmOn)
        assertTrue(actuator.state.value.flashlightOn)
        assertTrue(cloud.events.any { it.first == EventTypes.ALARM_ON })
        assertEquals(SafeState.OPEN, cloud.statuses.last().safeState)
    }

    @Test
    fun shortFlash_doesNotOpenTheSafe() = guardTest {
        val guard = createGuard()
        guard.onLight(60f)
        clock.advance(200)
        guard.onLight(2f)
        advanceTimeBy(600)
        runCurrent()
        assertEquals(SafeState.CLOSED, guard.state.value.safeState)
        assertFalse(actuator.state.value.alarmOn)
    }

    @Test
    fun disarmedGuard_opensWithoutAlarm() = guardTest {
        val guard = createGuard()
        guard.setArmed(false)
        openTheSafe(guard)
        assertEquals(SafeState.OPEN, guard.state.value.safeState)
        assertFalse(guard.state.value.alarm)
        assertEquals(listOf(false), cloud.armedValues)
    }

    @Test
    fun resetAlarm_silencesTheCurrentAlarm() = guardTest {
        val guard = createGuard()
        openTheSafe(guard)
        assertTrue(actuator.state.value.alarmOn)
        guard.resetAlarm()
        assertFalse(guard.state.value.alarm)
        assertFalse(actuator.state.value.alarmOn)
        assertTrue(cloud.events.any { it.first == EventTypes.ALARM_OFF })
    }

    @Test
    fun manualSiren_hasPriorityAndReleasesItselfWhenSwitchedOff() = guardTest {
        val guard = createGuard()
        guard.setManualAlarm(true)
        assertTrue(actuator.state.value.alarmOn)
        assertEquals(CommandSource.MANUAL, guard.state.value.source)
        guard.setManualAlarm(false)
        assertFalse(actuator.state.value.alarmOn)
        assertEquals(CommandSource.AUTO, guard.state.value.source)
    }

    @Test
    fun manualFlashlight_worksWithoutAnAlarm() = guardTest {
        val guard = createGuard()
        guard.setManualFlashlight(true)
        assertTrue(actuator.state.value.flashlightOn)
        guard.setManualFlashlight(false)
        assertFalse(actuator.state.value.flashlightOn)
    }

    @Test
    fun cloudCommand_drivesTheActuatorsAndTheLamp() = guardTest {
        val guard = createGuard()
        cloud.commandFlow.emit(ControlCommand(alarm = true, flashlight = true, armed = false, ledStatus = LedStatus.RED))
        runCurrent()
        assertEquals(CommandSource.CLOUD, guard.state.value.source)
        assertTrue(actuator.state.value.alarmOn)
        assertTrue(actuator.state.value.flashlightOn)
        assertFalse(guard.state.value.armed)
        assertEquals(LedStatus.RED, guard.state.value.ledStatus)
    }

    @Test
    fun aiThreat_raisesTheAlarmEvenWithoutAConfirmedOpening() = guardTest {
        val guard = createGuard()
        guard.onAiResult(confidentThreat = true, confidentClass = AccessClass.TAMPERING)
        assertTrue(guard.state.value.alarm)
        assertEquals(SafeState.CLOSED, guard.state.value.safeState)
    }

    @Test
    fun aiAlarmSwitchedOffByTheUser_neverRaisesTheAlarm() = guardTest {
        settings.save(GuardSettings(aiAlarm = false))
        val guard = createGuard()
        guard.onAiResult(confidentThreat = true, confidentClass = AccessClass.OPENED)
        assertFalse(guard.state.value.alarm)
    }

    @Test
    fun sirenSwitchedOff_alarmStaysSilentButExplicitCommandStillWorks() = guardTest {
        settings.save(GuardSettings(siren = false))
        val guard = createGuard()
        openTheSafe(guard)
        assertTrue(guard.state.value.alarm)
        assertFalse(actuator.state.value.alarmOn)
        guard.setManualAlarm(true)
        assertTrue(actuator.state.value.alarmOn)
    }

    @Test
    fun flashlightSwitchedOff_alarmDoesNotLightTheFloodlight() = guardTest {
        settings.save(GuardSettings(flashlight = false))
        val guard = createGuard()
        openTheSafe(guard)
        assertTrue(guard.state.value.alarm)
        assertFalse(guard.state.value.flashlight)
        assertFalse(actuator.state.value.flashlightOn)
    }

    @Test
    fun newThreshold_appliesAtOnce() = guardTest {
        val guard = createGuard()
        settings.save(GuardSettings(openThreshold = 100f, closeThreshold = 60f))
        runCurrent()
        openTheSafe(guard, lux = 60f)
        assertEquals(SafeState.CLOSED, guard.state.value.safeState)
        openTheSafe(guard, lux = 150f)
        assertEquals(SafeState.OPEN, guard.state.value.safeState)
    }

    @Test
    fun longerConfirmTime_isRespected() = guardTest {
        settings.save(GuardSettings(confirmMs = 2000))
        val guard = createGuard()
        guard.onLight(60f)
        clock.advance(500)
        advanceTimeBy(501)
        runCurrent()
        assertEquals(SafeState.CLOSED, guard.state.value.safeState)
        clock.advance(1500)
        advanceTimeBy(1500)
        runCurrent()
        assertEquals(SafeState.OPEN, guard.state.value.safeState)
    }

    @Test
    fun bleHub_receivesAlarmOnAndOff() = guardTest {
        val guard = createGuard()
        val commands = mutableListOf<String>()
        backgroundScope.launch { guard.bleCommands.toList(commands) }
        runCurrent()
        openTheSafe(guard)
        guard.resetAlarm()
        runCurrent()
        assertEquals(listOf(BleProtocol.CMD_ALARM_ON, BleProtocol.CMD_ALARM_OFF), commands)
    }

    @Test
    fun luxScenario_firesAfterTheConfirmTimeAndActsOnTheActuators() = guardTest {
        val rule = ScenarioRule(
            id = 1, condition = ScenarioCondition.LUX_ABOVE, threshold = 5f, action = ScenarioAction.VIBRATION
        )
        val cloudRule = rule.copy(id = 2, action = ScenarioAction.CLOUD_EVENT)
        scenarios.add(rule)
        scenarios.add(cloudRule)
        val guard = createGuard()
        settings.save(GuardSettings(openThreshold = 500f, closeThreshold = 400f))
        runCurrent()

        guard.onLight(8f)
        clock.advance(500)
        advanceTimeBy(501)
        runCurrent()

        assertTrue(actuator.state.value.pulseOn)
        assertEquals(2, guard.state.value.activeScenarios.size)
        assertEquals(CommandSource.SCENARIO, guard.state.value.source)
        assertTrue(guard.state.value.reason.startsWith("Scenario: "))
        assertTrue(cloud.events.any { it.first.startsWith(EventTypes.SCENARIO_PREFIX) })
    }

    @Test
    fun scenarioFlashlightAndBleAlarm_reachTheirOutputs() = guardTest {
        scenarios.add(ScenarioRule(1, ScenarioCondition.AI_CLASS, aiClass = AccessClass.TAMPERING, action = ScenarioAction.FLASHLIGHT))
        scenarios.add(ScenarioRule(2, ScenarioCondition.AI_CLASS, aiClass = AccessClass.TAMPERING, action = ScenarioAction.BLE_ALARM))
        val guard = createGuard()
        val commands = mutableListOf<String>()
        backgroundScope.launch { guard.bleCommands.toList(commands) }
        runCurrent()

        guard.onAiResult(confidentThreat = false, confidentClass = AccessClass.TAMPERING)
        runCurrent()

        assertTrue(actuator.state.value.flashlightOn)
        assertEquals(listOf(BleProtocol.CMD_ALARM_ON), commands)
        assertTrue(guard.state.value.hubAlarm)
    }

    @Test
    fun removedRule_releasesItsAction() = guardTest {
        val rule = ScenarioRule(id = 1, condition = ScenarioCondition.LUX_ABOVE, threshold = 5f, action = ScenarioAction.VIBRATION)
        scenarios.add(rule)
        val guard = createGuard()
        settings.save(GuardSettings(openThreshold = 500f, closeThreshold = 400f))
        runCurrent()
        guard.onLight(8f)
        clock.advance(500)
        advanceTimeBy(501)
        runCurrent()
        assertTrue(actuator.state.value.pulseOn)

        scenarios.delete(1)
        runCurrent()
        assertFalse(actuator.state.value.pulseOn)
    }

    @Test
    fun logEvent_carriesTheCurrentLight() = guardTest {
        val guard = createGuard()
        guard.onLight(33f)
        guard.logEvent("BLE_LOCK", "MANUAL")
        assertEquals(Triple("BLE_LOCK", 33f, "MANUAL"), cloud.events.last())
    }

    @Test
    fun shutdown_switchesEverythingOffAndForgetsTheManualState() = guardTest {
        val guard = createGuard()
        guard.setManualAlarm(true)
        guard.shutdown()
        assertEquals(1, actuator.shutdownCalls)
        assertFalse(guard.state.value.alarm)
        assertEquals(CommandSource.AUTO, guard.state.value.source)
    }

    @Test
    fun cloudAvailability_isForwarded() = guardTest {
        assertTrue(createGuard().isCloudControlAvailable)
    }
}
