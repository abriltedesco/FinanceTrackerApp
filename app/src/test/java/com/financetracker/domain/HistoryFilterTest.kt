package com.financetracker.domain

import com.financetracker.domain.Place.EFECTIVO
import com.financetracker.domain.Place.MERCADO_PAGO
import com.financetracker.domain.Pocket.AHORRO
import com.financetracker.domain.Pocket.DISPONIBLE
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryFilterTest {
    private val zone = ZoneId.of("America/Argentina/Buenos_Aires")

    private fun at(month: Int, day: Int, hour: Int) =
        LocalDateTime.of(2026, month, day, hour, 0).atZone(zone).toInstant().toEpochMilli()

    private val lunch = expense(100).copy(id = "almuerzo", occurredAt = at(11, 30, 13), categoryId = "gasto-comida")
    private val salary = income(1_000, MERCADO_PAGO).copy(id = "sueldo", occurredAt = at(12, 1, 9))
    private val saving = transfer(50, MERCADO_PAGO, DISPONIBLE, EFECTIVO, AHORRO)
        .copy(id = "ahorro", occurredAt = at(12, 1, 23))
    private val dollars = expense(5, currency = Currency.USD)
        .copy(id = "dolares", occurredAt = at(12, 2, 0), categoryId = "gasto-comida")
    private val movements = listOf(lunch, salary, dollars, saving)

    private fun ids(filter: HistoryFilter) =
        filter.apply(movements, zone).flatMap { it.movements }.map { it.id }

    @Test
    fun `ordena del mas reciente al mas antiguo agrupando por dia local`() {
        val days = HistoryFilter().apply(movements, zone)

        assertEquals(
            listOf(LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 1), LocalDate.of(2026, 11, 30)),
            days.map { it.date },
        )
        assertEquals(listOf("ahorro", "sueldo"), days[1].movements.map { it.id })
    }

    @Test
    fun `filtra por mes, tipo, moneda y categoria`() {
        assertEquals(listOf("almuerzo"), ids(HistoryFilter(month = YearMonth.of(2026, 11))))
        assertEquals(listOf("sueldo"), ids(HistoryFilter(type = MovementType.INGRESO)))
        assertEquals(listOf("dolares"), ids(HistoryFilter(currency = Currency.USD)))
        assertEquals(listOf("dolares", "almuerzo"), ids(HistoryFilter(categoryId = "gasto-comida")))
    }

    @Test
    fun `el lugar incluye movimientos propios por origen o destino`() {
        assertEquals(listOf("dolares", "ahorro", "almuerzo"), ids(HistoryFilter(place = PlaceFilter.EFECTIVO)))
        assertEquals(listOf("ahorro", "sueldo"), ids(HistoryFilter(place = PlaceFilter.MERCADO_PAGO)))
        assertEquals(listOf("ahorro"), ids(HistoryFilter(place = PlaceFilter.AHORRO)))
    }

    @Test
    fun `los filtros se combinan`() {
        val filter = HistoryFilter(
            month = YearMonth.of(2026, 12),
            type = MovementType.GASTO,
            place = PlaceFilter.EFECTIVO,
            categoryId = "gasto-comida",
        )

        assertEquals(listOf("dolares"), ids(filter))
        assertEquals(emptyList<String>(), ids(filter.copy(currency = Currency.ARS)))
    }
}
