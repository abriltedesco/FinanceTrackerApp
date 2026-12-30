package com.financetracker.domain

import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class MonthSummaryTest {
    private val zone = ZoneId.of("America/Argentina/Buenos_Aires")
    private val march = YearMonth.of(2026, 3)

    private fun at(month: Int, day: Int, hour: Int = 12, minute: Int = 0) =
        LocalDateTime.of(2026, month, day, hour, minute).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun `suma ingresos y gastos por moneda, con ajustes y sin movimientos propios`() {
        val movements = listOf(
            income(50_000).copy(occurredAt = at(3, 2)),
            income(1_000, categoryId = SystemCategories.INCOME_ADJUSTMENT).copy(occurredAt = at(3, 3)),
            expense(15_000).copy(occurredAt = at(3, 4)),
            expense(700, pocket = Pocket.AHORRO).copy(occurredAt = at(3, 5)),
            expense(900, currency = Currency.USD).copy(occurredAt = at(3, 6)),
            transfer(5_000, Place.EFECTIVO, Pocket.DISPONIBLE, Place.EFECTIVO, Pocket.AHORRO)
                .copy(occurredAt = at(3, 7)),
        )

        assertEquals(MonthSummary(51_000, 15_700), MonthSummary.of(movements, march, Currency.ARS, zone))
        assertEquals(MonthSummary(0, 900), MonthSummary.of(movements, march, Currency.USD, zone))
    }

    @Test
    fun `el mes es el calendario en la zona del telefono`() {
        val movements = listOf(
            income(1).copy(occurredAt = at(2, 28, 23, 59)),
            income(10).copy(occurredAt = at(3, 1, 0, 0)),
            // En UTC ya es abril, pero en el teléfono todavía es marzo.
            income(100).copy(occurredAt = at(3, 31, 23, 59)),
            income(1_000).copy(occurredAt = at(4, 1, 0, 0)),
        )

        assertEquals(110, MonthSummary.of(movements, march, Currency.ARS, zone).incomes)
    }
}
