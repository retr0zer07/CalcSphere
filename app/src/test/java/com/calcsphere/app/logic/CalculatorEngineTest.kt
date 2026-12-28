package com.calcsphere.app.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class CalculatorEngineTest {
    @Test
    fun `evaluates precedence and parentheses`() {
        assertEquals(BigDecimal("14"), CalculatorEngine.evaluate("2 + 3 × 4"))
        assertEquals(BigDecimal("20"), CalculatorEngine.evaluate("(2 + 3) × 4"))
    }

    @Test
    fun `supports unary signs and percentages`() {
        assertEquals(BigDecimal("7.5"), CalculatorEngine.evaluate("-2.5 + 10"))
        assertEquals(BigDecimal("0.16"), CalculatorEngine.evaluate("16%"))
    }

    @Test
    fun `counts values regardless of signs and parentheses`() {
        assertEquals(3, CalculatorEngine.countValues("-2.5 + (10 − 3)"))
        assertEquals(2, CalculatorEngine.countValues("1,5-.5"))
        assertTrue(CalculatorEngine.hasOperation("16%"))
        assertFalse(CalculatorEngine.hasOperation("-8"))
    }

    @Test
    fun `rejects invalid division`() {
        assertThrows(ArithmeticException::class.java) {
            CalculatorEngine.evaluate("9 / 0")
        }
    }

    @Test
    fun `converts temperature with offsets`() {
        val fahrenheit = BigDecimal("0.5555555555555556")
        val fahrenheitOffset = BigDecimal("-32")
        val result = CalculatorEngine.convertUnit(
            BigDecimal("32"),
            fahrenheit,
            BigDecimal.ONE,
            fahrenheitOffset
        )
        assertTrue(result.abs() < BigDecimal("0.00000001"))
    }

    @Test
    fun `adds and removes vat`() {
        assertEquals(BigDecimal("116.00"), CalculatorEngine.addVat(BigDecimal("100"), BigDecimal("16")))
        assertEquals(
            0,
            BigDecimal("100").compareTo(
                CalculatorEngine.removeVat(BigDecimal("116"), BigDecimal("16"))
                    .setScale(8, java.math.RoundingMode.HALF_UP)
                    .stripTrailingZeros()
            )
        )
    }

    @Test
    fun `formats configurable grouping and decimals`() {
        assertEquals("12,345.68", NumberFormatter.format(BigDecimal("12345.678"), 2, true, false))
        assertEquals("12.5", NumberFormatter.format(BigDecimal("12.50"), 4, false, false))
    }
}
