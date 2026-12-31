package com.financetracker.domain

import java.time.LocalDate
import java.time.Year
import java.time.YearMonth

/** El vencimiento de una suscripción en un período. */
data class Due(val subscription: Subscription, val period: String, val date: LocalDate)

object DueDates {
    /** Vencimientos entre `startDate` y [today] sin confirmar ni omitir, del más viejo al más nuevo. */
    fun pending(subscriptions: List<Subscription>, resolutions: List<DueResolution>, today: LocalDate): List<Due> {
        val resolved = resolutions.mapTo(HashSet()) { it.subscriptionId to it.period }
        return subscriptions
            .flatMap { subscription ->
                periods(subscription, today)
                    .map { due(subscription, it) }
                    .filter { it.date >= subscription.startDate && it.date <= today }
                    .filterNot { (subscription.id to it.period) in resolved }
                    .toList()
            }
            .sortedWith(compareBy({ it.date }, { it.subscription.name }))
    }

    /** Los omitidos que se pueden volver a pendiente, del más nuevo al más viejo. */
    fun omitted(subscriptions: List<Subscription>, resolutions: List<DueResolution>): List<Due> {
        val byId = subscriptions.associateBy { it.id }
        return resolutions
            .filter { it.status == Resolution.OMITIDO }
            .mapNotNull { resolution ->
                val subscription = byId[resolution.subscriptionId] ?: return@mapNotNull null
                // Un período de la frecuencia anterior ya no tiene vencimiento.
                val annual = subscription.frequency == Frequency.ANUAL
                if (annual != ('-' !in resolution.period)) return@mapNotNull null
                due(subscription, resolution.period).takeIf { it.date >= subscription.startDate }
            }
            .sortedByDescending { it.date }
    }

    private fun periods(subscription: Subscription, today: LocalDate): Sequence<String> =
        when (subscription.frequency) {
            Frequency.MENSUAL -> {
                val last = YearMonth.from(today)
                generateSequence(YearMonth.from(subscription.startDate)) { it.plusMonths(1) }
                    .takeWhile { it <= last }
                    .map { it.toString() }
            }
            Frequency.ANUAL -> (subscription.startDate.year..today.year).asSequence().map { it.toString() }
        }

    // Un día que el mes no tiene vence el último día.
    private fun due(subscription: Subscription, period: String): Due {
        val month = when (subscription.frequency) {
            Frequency.MENSUAL -> YearMonth.parse(period)
            Frequency.ANUAL -> Year.parse(period).atMonth(subscription.dueMonth!!)
        }
        return Due(subscription, period, month.atDay(minOf(subscription.dueDay, month.lengthOfMonth())))
    }
}
