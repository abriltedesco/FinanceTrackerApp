package com.financetracker.domain

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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

    @Test
    fun `los gastos por categoria incluyen ajustes y van de mayor a menor`() {
        val movements = listOf(
            expense(100).copy(occurredAt = at(3, 1), categoryId = "gasto-comida"),
            expense(900).copy(occurredAt = at(3, 2), categoryId = SystemCategories.EXPENSE_ADJUSTMENT),
            expense(300).copy(occurredAt = at(3, 3), categoryId = "gasto-comida"),
            expense(5_000).copy(occurredAt = at(2, 3)),
            expense(5_000, currency = Currency.USD).copy(occurredAt = at(3, 3)),
            income(5_000).copy(occurredAt = at(3, 3)),
        )

        assertEquals(
            listOf(CategoryTotal(SystemCategories.EXPENSE_ADJUSTMENT, 900), CategoryTotal("gasto-comida", 400)),
            MonthSummary.expensesByCategory(movements, march, Currency.ARS, zone),
        )
    }

    @Test
    fun `los gastos por dia llegan hasta hoy en el mes actual y hasta fin de mes en los anteriores`() {
        val movements = listOf(
            expense(100).copy(occurredAt = at(3, 1, 0, 0)),
            expense(200).copy(occurredAt = at(3, 1, 23, 59)),
            expense(700).copy(occurredAt = at(3, 4)),
        )

        assertEquals(
            listOf(300L, 0, 0, 700, 0),
            MonthSummary.expensesByDay(movements, march, Currency.ARS, zone, LocalDate.of(2026, 3, 5)),
        )
        val past = MonthSummary.expensesByDay(movements, march, Currency.ARS, zone, LocalDate.of(2026, 4, 2))
        assertEquals(31, past.size)
        assertEquals(1_000L, past.sum())
    }

    @Test
    fun `lo que no se gasto ni se ahorro queda libre`() {
        val distribution = MonthSummary(incomes = 1_000, expenses = 600, netSavings = 150).distribution

        assertEquals(MoneyDistribution(1_000, spent = 600, saved = 150, free = 250, excess = 0), distribution)
        assertEquals(60, distribution.percent(distribution.spent))
        assertEquals(25, distribution.percent(distribution.free))
    }

    @Test
    fun `si gastos y ahorro superan los ingresos hay exceso y no hay libre`() {
        val distribution = MonthSummary(incomes = 1_000, expenses = 900, netSavings = 300).distribution

        assertEquals(MoneyDistribution(1_000, spent = 900, saved = 300, free = 0, excess = 200), distribution)
    }

    @Test
    fun `un ahorro negativo cuenta como cero y sin ingresos no hay porcentajes`() {
        val distribution = MonthSummary(incomes = 0, expenses = 500, netSavings = -200).distribution

        assertEquals(MoneyDistribution(0, spent = 500, saved = 0, free = 0, excess = 500), distribution)
        assertNull(distribution.percent(distribution.spent))
    }

    @Test
    fun `la serie de 6 meses termina en el mes elegido`() {
        val movements = listOf(
            income(10).copy(occurredAt = at(1, 5)),
            expense(4).copy(occurredAt = at(3, 5)),
            income(1_000).copy(occurredAt = at(4, 5)),
        )

        val series = MonthSummary.series(movements, march, Currency.ARS, zone)

        assertEquals((0L..5L).map { march.minusMonths(5 - it) }, series.map { it.first })
        assertEquals(listOf(0L, 0, 0, 10, 0, 0), series.map { it.second.incomes })
        assertEquals(listOf(0L, 0, 0, 0, 0, 4), series.map { it.second.expenses })
    }

    @Test
    fun `el ahorro de cada mes es el saldo al terminarlo`() {
        val initial = listOf(InitialBalance(Place.EFECTIVO, Pocket.AHORRO, Currency.ARS, 500, 0))
        val movements = listOf(
            save(100).copy(occurredAt = at(1, 31, 23, 59)),
            unsave(30).copy(occurredAt = at(3, 1, 0, 0)),
            save(1_000).copy(occurredAt = at(4, 1, 0, 0)),
        )

        val series = MonthSummary.savingsSeries(initial, movements, march, Currency.ARS, zone)

        assertEquals(listOf(500L, 500, 500, 600, 600, 570), series.map { it.second })
    }
}
