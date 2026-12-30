package com.financetracker.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class EntryDefaultsTest {
    @Test
    fun `la primera vez sugiere Efectivo y Otros`() {
        assertEquals(
            EntrySuggestion(Place.EFECTIVO, SystemCategories.EXPENSE_OTHERS, Method.EFECTIVO),
            EntryDefaults.forType(MovementType.GASTO, emptyList()),
        )
        assertEquals(
            EntrySuggestion(Place.EFECTIVO, SystemCategories.INCOME_OTHERS, Method.EFECTIVO),
            EntryDefaults.forType(MovementType.INGRESO, emptyList()),
        )
    }

    @Test
    fun `usa lugar y categoria del ultimo creado del mismo tipo, sin ajustes`() {
        val movements = listOf(
            // Ocurrió después pero se cargó antes: manda la fecha de creación.
            expense(1).copy(categoryId = "gasto-hogar", occurredAt = 9_000, createdAt = 1),
            expense(1, place = Place.MERCADO_PAGO).copy(categoryId = "gasto-comida", createdAt = 2),
            expense(1).copy(categoryId = SystemCategories.EXPENSE_ADJUSTMENT, createdAt = 3),
            income(1).copy(categoryId = SystemCategories.INCOME_SALARY, createdAt = 4),
        )

        assertEquals(
            EntrySuggestion(Place.MERCADO_PAGO, "gasto-comida", Method.TRANSFERENCIA),
            EntryDefaults.forType(MovementType.GASTO, movements),
        )
        assertEquals(
            EntrySuggestion(Place.EFECTIVO, SystemCategories.INCOME_SALARY, Method.EFECTIVO),
            EntryDefaults.forType(MovementType.INGRESO, movements),
        )
    }

    @Test
    fun `en Mercado Pago sugiere el ultimo medio usado alli`() {
        val movements = listOf(
            income(1, place = Place.MERCADO_PAGO).copy(method = Method.QR, createdAt = 1),
            expense(1).copy(createdAt = 2),
            transfer(1, Place.MERCADO_PAGO, Pocket.DISPONIBLE, Place.MERCADO_PAGO, Pocket.AHORRO)
                .copy(createdAt = 3),
        )

        assertEquals(Method.QR, EntryDefaults.method(Place.MERCADO_PAGO, movements))
        assertEquals(Method.EFECTIVO, EntryDefaults.method(Place.EFECTIVO, movements))
        assertEquals(Method.TRANSFERENCIA, EntryDefaults.method(Place.MERCADO_PAGO, emptyList()))
    }

    @Test
    fun `un movimiento propio repite las cuentas del anterior`() {
        assertEquals(
            TransferSuggestion(Place.EFECTIVO, Pocket.DISPONIBLE, Place.MERCADO_PAGO, Pocket.DISPONIBLE),
            EntryDefaults.transfer(emptyList()),
        )
        val movements = listOf(
            transfer(1, Place.MERCADO_PAGO, Pocket.DISPONIBLE, Place.MERCADO_PAGO, Pocket.AHORRO)
                .copy(createdAt = 1),
        )
        assertEquals(
            TransferSuggestion(Place.MERCADO_PAGO, Pocket.DISPONIBLE, Place.MERCADO_PAGO, Pocket.AHORRO),
            EntryDefaults.transfer(movements),
        )
    }
}
