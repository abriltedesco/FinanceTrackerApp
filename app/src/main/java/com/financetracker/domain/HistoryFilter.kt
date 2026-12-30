package com.financetracker.domain

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/** "Ahorro" reúne todo lo que toca un ahorro, sin importar el lugar. */
enum class PlaceFilter { EFECTIVO, MERCADO_PAGO, AHORRO }

data class HistoryDay(val date: LocalDate, val movements: List<Movement>)

/** Cada filtro en `null` deja pasar todo. */
data class HistoryFilter(
    val month: YearMonth? = null,
    val type: MovementType? = null,
    val place: PlaceFilter? = null,
    val currency: Currency? = null,
    val categoryId: String? = null,
) {
    fun apply(movements: List<Movement>, zone: ZoneId): List<HistoryDay> = movements
        .sortedWith(compareByDescending<Movement> { it.occurredAt }.thenByDescending { it.createdAt })
        .filter { matches(it, zone) }
        .groupBy { date(it, zone) }
        .map { (date, list) -> HistoryDay(date, list) }

    private fun matches(movement: Movement, zone: ZoneId) =
        (month == null || YearMonth.from(date(movement, zone)) == month) &&
            (type == null || movement.type == type) &&
            (currency == null || movement.currency == currency) &&
            (categoryId == null || movement.categoryId == categoryId) &&
            when (place) {
                null -> true
                PlaceFilter.EFECTIVO -> Place.EFECTIVO in listOf(movement.fromPlace, movement.toPlace)
                PlaceFilter.MERCADO_PAGO -> Place.MERCADO_PAGO in listOf(movement.fromPlace, movement.toPlace)
                PlaceFilter.AHORRO -> Pocket.AHORRO in listOf(movement.fromPocket, movement.toPocket)
            }

    private fun date(movement: Movement, zone: ZoneId) =
        Instant.ofEpochMilli(movement.occurredAt).atZone(zone).toLocalDate()
}
