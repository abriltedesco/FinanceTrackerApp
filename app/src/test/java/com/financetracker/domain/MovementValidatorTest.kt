package com.financetracker.domain

import com.financetracker.domain.MovementError.AMOUNT
import com.financetracker.domain.MovementError.CATEGORY
import com.financetracker.domain.MovementError.COUNTERPARTY
import com.financetracker.domain.MovementError.DESTINATION
import com.financetracker.domain.MovementError.FUTURE_DATE
import com.financetracker.domain.MovementError.METHOD
import com.financetracker.domain.MovementError.ORIGIN
import com.financetracker.domain.MovementError.SAME_ORIGIN_AND_DESTINATION
import com.financetracker.domain.Place.EFECTIVO
import com.financetracker.domain.Place.MERCADO_PAGO
import com.financetracker.domain.Pocket.AHORRO
import com.financetracker.domain.Pocket.DISPONIBLE
import org.junit.Assert.assertEquals
import org.junit.Test

class MovementValidatorTest {
    private fun category(id: String, kind: CategoryKind) =
        Category(id, id, kind, "dots", "#B0BEC5", system = true)

    private val categories = listOf(
        category(SystemCategories.EXPENSE_OTHERS, CategoryKind.GASTO),
        category(SystemCategories.INCOME_OTHERS, CategoryKind.INGRESO),
        category(SystemCategories.INCOME_ADJUSTMENT, CategoryKind.INGRESO),
    )

    private fun validate(movement: Movement) = MovementValidator.validate(movement, categories, now = 2_000)

    private val move = transfer(100, EFECTIVO, DISPONIBLE, MERCADO_PAGO, DISPONIBLE)

    @Test
    fun `acepta un ingreso, un gasto y un movimiento propio validos`() {
        listOf(income(100), expense(100, MERCADO_PAGO, AHORRO), move).forEach {
            assertEquals(emptySet<MovementError>(), validate(it))
        }
    }

    @Test
    fun `monto fuera de limites y fecha futura`() {
        assertEquals(setOf(AMOUNT), validate(expense(0)))
        assertEquals(setOf(AMOUNT), validate(expense(Money.MAX_MINOR + 1)))
        assertEquals(setOf(FUTURE_DATE), validate(expense(100).copy(occurredAt = 2_001)))
    }

    @Test
    fun `cada tipo exige su origen y destino`() {
        assertEquals(setOf(ORIGIN), validate(expense(100).copy(fromPocket = null)))
        assertEquals(setOf(DESTINATION), validate(expense(100).copy(toPlace = EFECTIVO, toPocket = DISPONIBLE)))
        assertEquals(setOf(ORIGIN), validate(income(100).copy(fromPlace = EFECTIVO)))
        assertEquals(setOf(DESTINATION), validate(move.copy(toPlace = null)))
        assertEquals(
            setOf(SAME_ORIGIN_AND_DESTINATION),
            validate(transfer(100, EFECTIVO, DISPONIBLE, EFECTIVO, DISPONIBLE)),
        )
    }

    @Test
    fun `solo un ajuste puede ingresar directo al ahorro`() {
        val toSavings = income(100).copy(toPocket = AHORRO)

        assertEquals(setOf(DESTINATION), validate(toSavings))
        assertEquals(
            emptySet<MovementError>(),
            validate(toSavings.copy(categoryId = SystemCategories.INCOME_ADJUSTMENT)),
        )
    }

    @Test
    fun `el medio depende del lugar`() {
        assertEquals(setOf(METHOD), validate(expense(100).copy(method = Method.QR)))
        assertEquals(setOf(METHOD), validate(income(100, MERCADO_PAGO).copy(method = Method.EFECTIVO)))
        assertEquals(emptySet<MovementError>(), validate(expense(100, MERCADO_PAGO).copy(method = Method.QR)))
        assertEquals(setOf(METHOD), validate(move.copy(method = Method.TRANSFERENCIA)))
        val inMercadoPago = transfer(100, MERCADO_PAGO, DISPONIBLE, MERCADO_PAGO, AHORRO)
        assertEquals(emptySet<MovementError>(), validate(inMercadoPago))
    }

    @Test
    fun `categoria obligatoria, del mismo tipo, y ausente en movimientos propios`() {
        assertEquals(setOf(CATEGORY), validate(expense(100).copy(categoryId = null)))
        assertEquals(setOf(CATEGORY), validate(expense(100).copy(categoryId = SystemCategories.INCOME_OTHERS)))
        assertEquals(setOf(CATEGORY), validate(move.copy(categoryId = SystemCategories.EXPENSE_OTHERS)))
    }

    @Test
    fun `la contraparte solo va en ingresos y gastos`() {
        assertEquals(emptySet<MovementError>(), validate(expense(100).copy(counterparty = "Kiosco")))
        assertEquals(setOf(COUNTERPARTY), validate(move.copy(counterparty = "Kiosco")))
    }
}
