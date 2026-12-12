package com.example.lab1.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NumberInputTest {

    private fun decimal(text: String) = NumberInput.parseDecimal(text, 1f, 1000f, "lux")

    private fun assertInvalid(result: InputResult<*>) = assertTrue("expected Invalid but was $result", result is InputResult.Invalid)

    @Test
    fun decimal_acceptsPlainAndFractionalNumbers() {
        assertEquals(InputResult.Valid(15f), decimal("15"))
        assertEquals(InputResult.Valid(12.5f), decimal("12.5"))
        assertEquals(InputResult.Valid(12.5f), decimal("12,5"))
        assertEquals(InputResult.Valid(12.25f), decimal(" 12.25 "))
    }

    @Test
    fun decimal_acceptsTheBounds() {
        assertEquals(InputResult.Valid(1f), decimal("1"))
        assertEquals(InputResult.Valid(1000f), decimal("1000"))
    }

    @Test
    fun decimal_rejectsOutOfRange() {
        assertInvalid(decimal("0"))
        assertInvalid(decimal("0.99"))
        assertInvalid(decimal("1000.01"))
        assertInvalid(decimal("99999"))
    }

    @Test
    fun decimal_rejectsEmptyAndBlank() {
        assertEquals("Enter a value", (decimal("") as InputResult.Invalid).message)
        assertInvalid(decimal("   "))
    }

    @Test
    fun decimal_rejectsEverythingThatIsNotAPlainNumber() {
        listOf("NaN", "Infinity", "-Infinity", "-5", "+5", "1e3", "1E3", "0x10", "1.2.3", "1..2", ".5", "5.", "abc", "12abc", "1 000", "Ù¡Ù¢Ù£", "1.234", "9999999999")
            .forEach { assertInvalid(decimal(it)) }
    }

    @Test
    fun decimal_messageNamesTheRange() {
        assertEquals("Allowed range: 1 to 1000 lux", (decimal("5000") as InputResult.Invalid).message)
    }

    @Test
    fun integer_acceptsDigitsInsideTheRange() {
        assertEquals(InputResult.Valid(500L), NumberInput.parseInteger("500", 100, 10_000, "ms"))
        assertEquals(InputResult.Valid(100L), NumberInput.parseInteger("100", 100, 10_000, "ms"))
        assertEquals(InputResult.Valid(10_000L), NumberInput.parseInteger("10000", 100, 10_000, "ms"))
    }

    @Test
    fun integer_rejectsEverythingElse() {
        listOf("", " ", "99", "10001", "-1", "1.5", "1,5", "1e3", "abc", "9999999999999999999").forEach {
            assertInvalid(NumberInput.parseInteger(it, 100, 10_000, "ms"))
        }
    }

    @Test
    fun filterDecimal_keepsDigitsAndTheFirstSeparator() {
        assertEquals("12.5", NumberInput.filterDecimal("12,5"))
        assertEquals("12.5", NumberInput.filterDecimal("1a2.b5"))
        assertEquals("1.25", NumberInput.filterDecimal("1.2.5"))
        assertEquals("", NumberInput.filterDecimal("-+e NaN"))
        assertEquals("15", NumberInput.filterDecimal("-15"))
    }

    @Test
    fun filterDecimal_limitsTheLength() {
        assertEquals("1234567", NumberInput.filterDecimal("123456789012345"))
    }

    @Test
    fun filterDecimal_dropsNonAsciiDigits() {
        assertEquals("", NumberInput.filterDecimal("Ù¡Ù¢"))
    }

    @Test
    fun filterInteger_keepsDigitsOnly() {
        assertEquals("1250", NumberInput.filterInteger("1,2.5-0"))
        assertEquals("1234567", NumberInput.filterInteger("12345678901"))
    }
}
