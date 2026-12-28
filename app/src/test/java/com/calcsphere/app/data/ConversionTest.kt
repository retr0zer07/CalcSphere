package com.calcsphere.app.data

import com.calcsphere.app.logic.CalculatorEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class ConversionTest {
    private val rates = ExchangeRates(
        mapOf(
            "USD" to CurrencyRate(BigDecimal("1"), "2026-12-28"),
            "EUR" to CurrencyRate(BigDecimal("0.8"), "2026-12-27"),
            "COP" to CurrencyRate(BigDecimal("4000"), "2026-12-28")
        )
    )

    @Test
    fun `crosses currencies through the base and reports the oldest date`() {
        val rate = rates.between("EUR", "COP")!!

        assertEquals(0, BigDecimal("5000").compareTo(rate.value))
        assertEquals("2026-12-27", rate.date)
        assertNull(rates.between("USD", "XXX"))
    }

    @Test
    fun `eight bits are one byte`() {
        val units = UnitCatalog.categories.first { it.id == "data" }.units.associateBy { it.id }

        val bytes = CalculatorEngine.convertUnit(
            BigDecimal("8"), units.getValue("bit").factor, units.getValue("byte").factor
        )

        assertEquals(0, BigDecimal.ONE.compareTo(bytes))
    }
}
