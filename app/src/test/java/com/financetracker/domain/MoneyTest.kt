package com.financetracker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {
    @Test
    fun `abrevia miles y millones con un decimal sin redondear hacia arriba`() {
        assertEquals("$ 999", Money.compact(99_999L, Currency.ARS))
        assertEquals("$ 3 mil", Money.compact(300_000L, Currency.ARS))
        assertEquals("$ 3,9 mil", Money.compact(390_000L, Currency.ARS))
        assertEquals("$ 999,9 mil", Money.compact(99_999_999L, Currency.ARS))
        assertEquals("US$ 1,2 M", Money.compact(125_000_000L, Currency.USD))
    }

    @Test
    fun `lee miles con punto y centavos con coma`() {
        assertEquals(123_450L, Money.parse("1.234,50"))
        assertEquals(123_450L, Money.parse("1234,5"))
        assertEquals(100_000L, Money.parse("1000,"))
        assertEquals(10L, Money.parse("0,1"))
    }

    @Test
    fun `rechaza mas de dos decimales, vacio, negativo y puntos mal puestos`() {
        listOf("1,234", "", "   ", "-5", "1.23", "12.34,5", "abc", ",").forEach {
            assertNull(it, Money.parse(it))
        }
    }

    @Test
    fun `cero se lee pero no es un monto de movimiento`() {
        assertEquals(0L, Money.parse("0"))
        assertEquals(false, Money.isValidMovementAmount(0))
        assertEquals(true, Money.isValidMovementAmount(1))
    }

    @Test
    fun `respeta el maximo`() {
        assertEquals(Money.MAX_MINOR, Money.parse("999.999.999.999,99"))
        assertNull(Money.parse("1.000.000.000.000"))
        assertNull(Money.parse("99999999999999999999999"))
        assertEquals(false, Money.isValidMovementAmount(Money.MAX_MINOR + 1))
    }

    @Test
    fun `formatea en pesos y dolares`() {
        assertEquals("$ 1.234,50", Money.format(123_450, Currency.ARS))
        assertEquals("US$ 1.234,50", Money.format(123_450, Currency.USD))
        assertEquals("$ 0,05", Money.format(5, Currency.ARS))
        assertEquals("-$ 20,00", Money.format(-2_000, Currency.ARS))
        assertEquals("$ 999.999.999.999,99", Money.format(Money.MAX_MINOR, Currency.ARS))
    }
}
