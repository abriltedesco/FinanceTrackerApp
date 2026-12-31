package com.financetracker.domain

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/** "Dónde está tu dinero": qué pasó con los ingresos del mes. */
data class MoneyDistribution(val incomes: Long, val spent: Long, val saved: Long, val free: Long, val excess: Long) {
    /** Porcentaje de los ingresos, o `null` si no hubo ingresos. */
    fun percent(amount: Long): Int? = if (incomes == 0L) null else ((amount * 100 + incomes / 2) / incomes).toInt()
}

data class CategoryTotal(val categoryId: String, val amount: Long)

data class MonthSummary(val incomes: Long, val expenses: Long, val netSavings: Long) {
    val distribution: MoneyDistribution
        get() {
            val saved = maxOf(netSavings, 0)
            val rest = incomes - expenses - saved
            return MoneyDistribution(incomes, expenses, saved, free = maxOf(rest, 0), excess = maxOf(-rest, 0))
        }

    companion object {
        private const val SERIES_MONTHS = 6

        private fun date(movement: Movement, zone: ZoneId): LocalDate =
            Instant.ofEpochMilli(movement.occurredAt).atZone(zone).toLocalDate()

        private fun inMonth(movements: List<Movement>, month: YearMonth, currency: Currency, zone: ZoneId) =
            movements.filter { it.currency == currency && YearMonth.from(date(it, zone)) == month }

        private fun monthsUpTo(month: YearMonth) = (SERIES_MONTHS - 1 downTo 0).map { month.minusMonths(it.toLong()) }

        /** Gastos del mes por categoría, de mayor a menor. */
        fun expensesByCategory(
            movements: List<Movement>,
            month: YearMonth,
            currency: Currency,
            zone: ZoneId,
        ): List<CategoryTotal> = inMonth(movements, month, currency, zone)
            .filter { it.type == MovementType.GASTO }
            .groupBy { it.categoryId.orEmpty() }
            .map { (id, list) -> CategoryTotal(id, list.sumOf { it.amountMinor }) }
            .sortedByDescending { it.amount }

        /** Un total por día desde el 1; el mes en curso llega hasta [today]. */
        fun expensesByDay(
            movements: List<Movement>,
            month: YearMonth,
            currency: Currency,
            zone: ZoneId,
            today: LocalDate,
        ): List<Long> {
            val byDay = inMonth(movements, month, currency, zone)
                .filter { it.type == MovementType.GASTO }
                .groupBy { date(it, zone).dayOfMonth }
            val days = if (month == YearMonth.from(today)) today.dayOfMonth else month.lengthOfMonth()
            return (1..days).map { day -> byDay[day].orEmpty().sumOf { it.amountMinor } }
        }

        /** Los 6 meses que terminan en [month]. */
        fun series(
            movements: List<Movement>,
            month: YearMonth,
            currency: Currency,
            zone: ZoneId,
        ): List<Pair<YearMonth, MonthSummary>> = monthsUpTo(month).map { it to of(movements, it, currency, zone) }

        /** Saldo de ahorro al terminar cada uno de los 6 meses que terminan en [month]. */
        fun savingsSeries(
            initial: List<InitialBalance>,
            movements: List<Movement>,
            month: YearMonth,
            currency: Currency,
            zone: ZoneId,
        ): List<Pair<YearMonth, Long>> = monthsUpTo(month).map { each ->
            val end = each.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
            val balances = BalanceCalculator.calculate(initial, movements.filter { it.occurredAt < end })
            each to balances.savings(currency)
        }

        /** Ingresos "Sueldo" del mes, en pesos. */
        fun salary(movements: List<Movement>, month: YearMonth, zone: ZoneId): Long =
            inMonth(movements, month, Currency.ARS, zone)
                .filter { it.categoryId == SystemCategories.INCOME_SALARY }
                .sumOf { it.amountMinor }

        fun of(movements: List<Movement>, month: YearMonth, currency: Currency, zone: ZoneId): MonthSummary {
            val inMonth = inMonth(movements, month, currency, zone)
            fun total(type: MovementType) = inMonth.filter { it.type == type }.sumOf { it.amountMinor }
            val netSavings = inMonth
                .filterNot { SystemCategories.isAdjustment(it.categoryId) }
                .sumOf {
                    val saved = if (it.toPocket == Pocket.AHORRO) it.amountMinor else 0
                    val taken = if (it.fromPocket == Pocket.AHORRO) it.amountMinor else 0
                    saved - taken
                }
            return MonthSummary(total(MovementType.INGRESO), total(MovementType.GASTO), netSavings)
        }
    }
}
