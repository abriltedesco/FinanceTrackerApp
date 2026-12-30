package com.financetracker.domain

import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

data class MonthSummary(val incomes: Long, val expenses: Long) {
    companion object {
        fun of(movements: List<Movement>, month: YearMonth, currency: Currency, zone: ZoneId): MonthSummary {
            val inMonth = movements.filter {
                it.currency == currency &&
                    YearMonth.from(Instant.ofEpochMilli(it.occurredAt).atZone(zone)) == month
            }
            fun total(type: MovementType) = inMonth.filter { it.type == type }.sumOf { it.amountMinor }
            return MonthSummary(total(MovementType.INGRESO), total(MovementType.GASTO))
        }
    }
}
