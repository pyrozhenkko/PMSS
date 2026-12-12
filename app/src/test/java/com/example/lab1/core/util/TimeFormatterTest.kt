package com.example.lab1.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TimeFormatterTest {

    @Test
    fun time_hasHoursMinutesSeconds() {
        assertTrue(Regex("""\d{2}:\d{2}:\d{2}""").matches(TimeFormatter.time(1_700_000_000_000L)))
    }

    @Test
    fun timeMillis_addsMilliseconds() {
        assertTrue(Regex("""\d{2}:\d{2}:\d{2}\.\d{3}""").matches(TimeFormatter.timeMillis(1_700_000_000_123L)))
    }

    @Test
    fun dateTime_hasDayAndMonth() {
        assertTrue(Regex("""\d{2}\.\d{2} \d{2}:\d{2}:\d{2}""").matches(TimeFormatter.dateTime(1_700_000_000_000L)))
    }

    @Test
    fun sameInstant_givesTheSameText() {
        assertEquals(TimeFormatter.time(5_000L), TimeFormatter.time(5_000L))
    }
}
