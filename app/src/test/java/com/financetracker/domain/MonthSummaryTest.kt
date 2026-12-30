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

        assertEquals(MonthSummary(51_000, 15_700, 4_300), MonthSummary.of(movements, march, Currency.ARS, zone))
        assertEquals(MonthSummary(0, 900, 0), MonthSummary.of(movements, march, Currency.USD, zone))
    }

    private fun netSavings(vararg movements: Movement) =
        MonthSummary.of(movements.map { it.copy(occurredAt = at(3, 10)) }, march, Currency.ARS, zone).netSavings

    private fun save(amount: Long, place: Place = Place.MERCADO_PAGO) =
        transfer(amount, place, Pocket.DISPONIBLE, place, Pocket.AHORRO)

    private fun unsave(amount: Long, place: Place = Place.MERCADO_PAGO) =
        transfer(amount, place, Pocket.AHORRO, place, Pocket.DISPONIBLE)

    @Test
    fun `el ahorro neto es lo apartado menos lo devuelto a disponible`() {
        assertEquals(70_000, netSavings(save(100_000), unsave(30_000)))
        assertEquals(-30_000, netSavings(unsave(30_000)))
    }

    @Test
    fun `mover ahorro entre lugares no cambia el ahorro neto`() {
        val move = transfer(100_000, Place.MERCADO_PAGO, Pocket.AHORRO, Place.EFECTIVO, Pocket.AHORRO)

        assertEquals(0, netSavings(move))
    }

    @Test
    fun `gastar desde el ahorro baja el ahorro neto`() {
        val spent = expense(20_000, Place.MERCADO_PAGO, Pocket.AHORRO)

        assertEquals(-20_000, netSavings(spent))
    }

    @Test
    fun `los ajustes no cuentan en el ahorro neto`() {
        val up = income(5_000, categoryId = SystemCategories.INCOME_ADJUSTMENT).copy(toPocket = Pocket.AHORRO)
        val down = expense(900, pocket = Pocket.AHORRO)
            .copy(categoryId = SystemCategories.EXPENSE_ADJUSTMENT)

        assertEquals(0, netSavings(up, down))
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
