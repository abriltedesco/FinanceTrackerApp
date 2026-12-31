package com.financetracker.domain

import java.time.LocalDate

/** Una suscripción o gasto fijo. No hay vencimientos anteriores a [startDate]. */
data class Subscription(
    val id: String = "",
    val name: String,
    val amountMinor: Long,
    val currency: Currency,
    val frequency: Frequency,
    val dueDay: Int,
    val dueMonth: Int? = null,
    val categoryId: String,
    val place: Place,
    val method: Method,
    val startDate: LocalDate,
    val updatedAt: Long = 0,
) {
    fun isValid(categories: List<Category>): Boolean =
        name.isNotBlank() &&
            Money.isValidMovementAmount(amountMinor) &&
            dueDay in 1..31 &&
            if (frequency == Frequency.ANUAL) {
                dueMonth in 1..12
            } else {
                dueMonth == null
            } &&
            !SystemCategories.isAdjustment(categoryId) &&
            categories.any { it.id == categoryId && it.kind == CategoryKind.GASTO } &&
            (method == Method.EFECTIVO) == (place == Place.EFECTIVO)

    /** El gasto que se registra al confirmar el vencimiento de [period]. */
    fun expense(period: String, amountMinor: Long, occurredAt: Long) = Movement(
        id = "sub-$id-$period",
        type = MovementType.GASTO,
        amountMinor = amountMinor,
        currency = currency,
        occurredAt = occurredAt,
        fromPlace = place,
        fromPocket = Pocket.DISPONIBLE,
        method = method,
        categoryId = categoryId,
        counterparty = name,
        loadMethod = LoadMethod.SUSCRIPCION,
    )
}

/** Lo que cuestan por mes y por año: las anuales se reparten en doce meses. */
data class SubscriptionTotals(val monthly: Long, val yearly: Long) {
    companion object {
        fun of(subscriptions: List<Subscription>, currency: Currency): SubscriptionTotals {
            val yearly = subscriptions.filter { it.currency == currency }
                .sumOf { if (it.frequency == Frequency.MENSUAL) it.amountMinor * 12 else it.amountMinor }
            return SubscriptionTotals((yearly + 6) / 12, yearly)
        }
    }
}

/** Qué se hizo con un vencimiento; [period] es "AAAA-MM" si es mensual y "AAAA" si es anual. */
data class DueResolution(
    val subscriptionId: String,
    val period: String,
    val status: Resolution,
    val movementId: String? = null,
    val updatedAt: Long = 0,
)
