package com.financetracker.domain

import java.time.YearMonth
import java.time.ZoneId
import kotlin.math.abs

/** Vale desde [month] hasta la siguiente. [value] son centavos de peso o un porcentaje de 1 a 100. */
data class SavingsGoal(
    val month: YearMonth,
    val type: GoalType,
    val value: Long,
    val updatedAt: Long = 0,
) {
    companion object {
        fun isValid(type: GoalType, value: Long) = when (type) {
            GoalType.MONTO -> Money.isValidMovementAmount(value)
            GoalType.PORCENTAJE -> value in 1..100
            GoalType.SIN_META -> value == 0L
        }

        /** La meta que rige en [month], o `null` si no hay. */
        fun of(goals: List<SavingsGoal>, month: YearMonth): SavingsGoal? =
            goals.filter { it.month <= month }.maxByOrNull { it.month }?.takeIf { it.type != GoalType.SIN_META }

        fun evaluate(
            goals: List<SavingsGoal>,
            movements: List<Movement>,
            month: YearMonth,
            zone: ZoneId,
        ): GoalResult {
            val goal = of(goals, month) ?: return GoalResult.None
            val summary = MonthSummary.of(movements, month, Currency.ARS, zone)
            val target = if (goal.type == GoalType.MONTO) {
                goal.value
            } else {
                val salary = MonthSummary.salary(movements, month, zone)
                if (salary == 0L) return GoalResult.Uncalculated
                (salary * goal.value + 50) / 100
            }
            return GoalResult.Progress(target, summary.netSavings)
        }
    }
}

enum class GoalStatus { NO_CUMPLIDA, CUMPLIDA, SUPERADA }

sealed interface GoalResult {
    data object None : GoalResult

    /** La meta es un porcentaje y el mes todavía no tiene ingresos "Sueldo". */
    data object Uncalculated : GoalResult

    data class Progress(val target: Long, val saved: Long) : GoalResult {
        val status
            get() = when {
                saved < target -> GoalStatus.NO_CUMPLIDA
                saved == target -> GoalStatus.CUMPLIDA
                else -> GoalStatus.SUPERADA
            }

        /** Lo que falta o lo que sobra. */
        val difference get() = abs(target - saved)

        val fraction
            get() = if (saved >= target) 1f else (saved.toDouble() / target).coerceAtLeast(0.0).toFloat()
    }
}
