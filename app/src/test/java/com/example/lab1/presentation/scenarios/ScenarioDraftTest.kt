package com.example.lab1.presentation.scenarios

import com.example.lab1.domain.model.ScenarioCondition
import com.example.lab1.domain.validation.InputResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScenarioDraftTest {

    @Test
    fun default_isValid() {
        val draft = ScenarioDraft()
        assertTrue(draft.isValid)
        assertEquals(InputResult.Valid(10f), draft.threshold)
        assertNull(draft.thresholdError)
    }

    @Test
    fun outOfRangeOrEmptyThreshold_isInvalidWithAMessage() {
        listOf("", "0", "0.05", "1001", "99999").forEach {
            val draft = ScenarioDraft(thresholdText = it)
            assertFalse(it, draft.isValid)
            assertNotNull(it, draft.thresholdError)
        }
    }

    @Test
    fun aiRule_doesNotUseTheThreshold() {
        val draft = ScenarioDraft(condition = ScenarioCondition.AI_CLASS, thresholdText = "")
        assertTrue(draft.isValid)
        assertNull(draft.thresholdError)
    }
}
