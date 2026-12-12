package com.example.lab1.domain.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LightWindowBufferTest {

    @Test
    fun isFull_onlyAfterTheWholeWindowIsFilled() {
        val buffer = LightWindowBuffer(size = 3)
        buffer.add(1f)
        buffer.add(2f)
        assertFalse(buffer.isFull)
        buffer.add(3f)
        assertTrue(buffer.isFull)
    }

    @Test
    fun modelInput_isInChronologicalOrderAfterTheWindowSlides() {
        val buffer = LightWindowBuffer(size = 3)
        listOf(10f, 20f, 30f, 40f).forEach(buffer::add)    // 10 is overwritten
        val expected = floatArrayOf(20f, 30f, 40f).map(LightWindowBuffer::normalize)
        assertEquals(expected, buffer.toModelInput().toList())
    }

    @Test
    fun peak_isTheBrightestRawSample() {
        val buffer = LightWindowBuffer(size = 3)
        listOf(5f, 80f, 7f).forEach(buffer::add)
        assertEquals(80f, buffer.peak(), 0f)
    }

    @Test
    fun normalize_staysInsideZeroToOne() {
        assertEquals(0f, LightWindowBuffer.normalize(0f), 0f)
        assertEquals(0f, LightWindowBuffer.normalize(-5f), 0f)
        assertEquals(1f, LightWindowBuffer.normalize(1_000_000f), 0f)
        assertTrue(LightWindowBuffer.normalize(15f) in 0f..1f)
    }
}
