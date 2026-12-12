package com.example.lab1.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelsTest {

    @Test
    fun formatLux_dropsTheZeroFraction() {
        assertEquals("15", 15f.formatLux())
        assertEquals("12.5", 12.5f.formatLux())
        assertEquals("12.25", 12.25f.formatLux())
        assertEquals("0", 0f.formatLux())
    }

    @Test
    fun ledStatus_knownAndUnknownWireValues() {
        assertEquals(LedStatus.GREEN, LedStatus.fromWire("green"))
        assertEquals(LedStatus.RED, LedStatus.fromWire("red"))
        assertEquals(LedStatus.OFF, LedStatus.fromWire("purple"))
        assertEquals(LedStatus.OFF, LedStatus.fromWire(null))
    }

    @Test
    fun connectionState_isLinkedOnlyWhenACommandCanBeSent() {
        assertTrue(ConnectionState.Connected.isLinked)
        assertTrue(ConnectionState.DataTransfer.isLinked)
        assertFalse(ConnectionState.Idle.isLinked)
        assertFalse(ConnectionState.Connecting.isLinked)
        assertFalse(ConnectionState.Error("x").isLinked)
    }

    @Test
    fun aiThreat_raisesAlarmOnlyWhenPlausibleAndConfident() {
        assertTrue(AiThreat(isThreat = true, isConfident = true, confidentClass = AccessClass.OPENED).raisesAlarm)
        assertFalse(AiThreat(isThreat = true, isConfident = false, confidentClass = null).raisesAlarm)
        assertFalse(AiThreat(isThreat = false, isConfident = true, confidentClass = AccessClass.CLOSED).raisesAlarm)
    }

    @Test
    fun bleProtocol_listsEveryCommand() {
        assertEquals(5, BleProtocol.COMMANDS.size)
        assertTrue(BleProtocol.CMD_ALARM_ON in BleProtocol.COMMANDS)
    }

    @Test
    fun bleUuids_shortFormIsTheFirstEightCharacters() {
        assertEquals("5afe0001", BleUuids.short(BleUuids.SERVICE))
    }
}
