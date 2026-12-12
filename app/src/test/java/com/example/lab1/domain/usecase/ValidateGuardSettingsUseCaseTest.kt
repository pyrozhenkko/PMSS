package com.example.lab1.domain.usecase

import com.example.lab1.domain.usecase.settings.ValidateGuardSettingsUseCase
import com.example.lab1.domain.validation.GuardSettingsInput
import com.example.lab1.domain.validation.GuardSettingsValidation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidateGuardSettingsUseCaseTest {

    private val validate = ValidateGuardSettingsUseCase()

    private fun input(open: String = "15", close: String = "10", confirm: String = "500", confidence: String = "70") =
        GuardSettingsInput(open, close, confirm, confidence)

    private fun errorsOf(input: GuardSettingsInput) = (validate(input) as GuardSettingsValidation.Invalid).errors

    @Test
    fun defaultValues_areValid() {
        val result = validate(input()) as GuardSettingsValidation.Valid
        assertEquals(15f, result.openThreshold, 0f)
        assertEquals(10f, result.closeThreshold, 0f)
        assertEquals(500L, result.confirmMs)
        assertEquals(70, result.aiConfidencePercent)
    }

    @Test
    fun commaAndFraction_areAccepted() {
        val result = validate(input(open = "20,5", close = "12.25")) as GuardSettingsValidation.Valid
        assertEquals(20.5f, result.openThreshold, 0f)
        assertEquals(12.25f, result.closeThreshold, 0f)
    }

    @Test
    fun everyFieldReportsItsOwnError() {
        val errors = errorsOf(input(open = "", close = "abc", confirm = "5", confidence = "100"))
        assertNotNull(errors.openThreshold)
        assertNotNull(errors.closeThreshold)
        assertNotNull(errors.confirmMs)
        assertNotNull(errors.aiConfidencePercent)
        assertTrue(errors.hasErrors)
    }

    @Test
    fun onlyTheBrokenFieldIsReported() {
        val errors = errorsOf(input(confirm = "99999"))
        assertNull(errors.openThreshold)
        assertNull(errors.closeThreshold)
        assertNotNull(errors.confirmMs)
        assertNull(errors.aiConfidencePercent)
    }

    @Test
    fun closeThreshold_mustBeBelowOpening() {
        assertNotNull(errorsOf(input(open = "15", close = "15")).closeThreshold)
        assertNotNull(errorsOf(input(open = "15", close = "30")).closeThreshold)
        // the margin is half a lux
        assertNull((validate(input(open = "15", close = "14.5")) as? GuardSettingsValidation.Invalid)?.errors?.closeThreshold)
        assertNotNull(errorsOf(input(open = "15", close = "14.6")).closeThreshold)
    }

    @Test
    fun closeThreshold_messageNamesTheLimit() {
        assertEquals(
            "Must be below the opening threshold: at most 14.5 lux",
            errorsOf(input(open = "15", close = "20")).closeThreshold
        )
    }

    @Test
    fun invalidOpening_doesNotHideTheCloseCheckAgainstTheRange() {
        val errors = errorsOf(input(open = "9999", close = "0.1"))
        assertNotNull(errors.openThreshold)
        assertNotNull(errors.closeThreshold)
    }

    @Test
    fun junkText_isNeverANumber() {
        listOf("NaN", "Infinity", "-1", "1e5", "0x1F").forEach {
            assertTrue(errorsOf(input(open = it)).openThreshold != null)
        }
    }
}
