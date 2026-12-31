package com.financetracker.domain

import java.time.YearMonth
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class SavingsGoalTest {
    private val december = YearMonth.of(2026, 12)
    private val inDecember = december.atDay(10).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()

    private fun movement(
        type: MovementType,
        amount: Long,
        category: String? = null,
        from: Pocket? = null,
        to: Pocket? = null,
        currency: Currency = Currency.ARS,
    ) = Movement(
        id = "$type$amount$category$from$to$currency",
        type = type,
        amountMinor = amount,
        currency = currency,
        occurredAt = inDecember,
        fromPlace = from?.let { Place.EFECTIVO },
        fromPocket = from,
        toPlace = to?.let { Place.EFECTIVO },
        toPocket = to,
        method = Method.EFECTIVO,
        categoryId = category,
        loadMethod = LoadMethod.MANUAL,
    )

    private fun salary(amount: Long) =
        movement(MovementType.INGRESO, amount, SystemCategories.INCOME_SALARY, to = Pocket.DISPONIBLE)

    private fun save(amount: Long, currency: Currency = Currency.ARS) =
        movement(MovementType.PROPIO, amount, from = Pocket.DISPONIBLE, to = Pocket.AHORRO, currency = currency)

    private fun fixed(amount: Long, month: YearMonth = december) = SavingsGoal(month, GoalType.MONTO, amount)

    private fun percent(value: Long) = SavingsGoal(december, GoalType.PORCENTAJE, value)

    private fun result(goal: SavingsGoal?, vararg movements: Movement, month: YearMonth = december) =
        SavingsGoal.evaluate(listOfNotNull(goal), movements.toList(), month, ZoneOffset.UTC)

    @Test
    fun `una meta fija tiene tres estados`() {
        fun progress(saved: Long) = result(fixed(100_000), save(saved)) as GoalResult.Progress

        assertEquals(GoalStatus.NO_CUMPLIDA, progress(80_000).status)
        assertEquals(20_000, progress(80_000).difference)
        assertEquals(0.8f, progress(80_000).fraction)
        assertEquals(GoalStatus.CUMPLIDA, progress(100_000).status)
        assertEquals(GoalStatus.SUPERADA, progress(120_000).status)
        assertEquals(20_000, progress(120_000).difference)
        assertEquals(1f, progress(120_000).fraction)
    }

    @Test
    fun `el porcentaje se calcula sobre los ingresos Sueldo, redondeado al centavo`() {
        val other = movement(MovementType.INGRESO, 999_999, SystemCategories.INCOME_OTHERS, to = Pocket.DISPONIBLE)

        assertEquals(GoalResult.Progress(8_000_000, 10_000_000), result(percent(10), salary(80_000_000), other, save(10_000_000)))
        assertEquals(GoalResult.Progress(2, 0), result(percent(10), salary(15)))
    }

    @Test
    fun `sin ingresos Sueldo el porcentaje queda sin calcular`() {
        assertEquals(GoalResult.Uncalculated, result(percent(10), save(100)))
    }

    @Test
    fun `el ahorro negativo deja la barra en cero y suma a lo que falta`() {
        val expense = movement(MovementType.GASTO, 30_000, SystemCategories.EXPENSE_OTHERS, from = Pocket.AHORRO)

        val progress = result(fixed(100_000), expense) as GoalResult.Progress

        assertEquals(GoalStatus.NO_CUMPLIDA, progress.status)
        assertEquals(130_000, progress.difference)
        assertEquals(0f, progress.fraction)
    }

    @Test
    fun `los dolares ahorrados no cuentan`() {
        assertEquals(GoalResult.Progress(100, 0), result(fixed(100), save(500, Currency.USD)))
    }

    @Test
    fun `cada mes usa la ultima meta anterior o igual`() {
        val goals = listOf(
            fixed(100, december.minusMonths(2)),
            fixed(150, december),
            SavingsGoal(december.plusMonths(1), GoalType.SIN_META, 0),
        )
        fun target(month: YearMonth) =
            (SavingsGoal.evaluate(goals, emptyList(), month, ZoneOffset.UTC) as? GoalResult.Progress)?.target

        assertEquals(null, target(december.minusMonths(3)))
        assertEquals(100L, target(december.minusMonths(1)))
        assertEquals(150L, target(december))
        assertEquals(null, target(december.plusMonths(1)))
        assertEquals(null, target(december.plusMonths(2)))
    }
}
