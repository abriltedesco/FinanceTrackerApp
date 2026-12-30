package com.financetracker.domain

import com.financetracker.domain.Currency.ARS
import com.financetracker.domain.Place.EFECTIVO
import com.financetracker.domain.Place.MERCADO_PAGO
import com.financetracker.domain.Pocket.AHORRO
import com.financetracker.domain.Pocket.DISPONIBLE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class BalanceAdjustmentTest {
    private val cash = Account(EFECTIVO, DISPONIBLE, ARS)

    @Test
    fun `si falta plata se crea un gasto de ajuste`() {
        val adjustment = BalanceAdjustment.movement(cash, real = 83_000, calculated = 85_000, Method.QR, now = 7)!!

        assertEquals(MovementType.GASTO, adjustment.type)
        assertEquals(2_000L, adjustment.amountMinor)
        assertEquals(cash, adjustment.origin)
        assertNull(adjustment.destination)
        assertEquals(SystemCategories.EXPENSE_ADJUSTMENT, adjustment.categoryId)
        assertEquals(Method.EFECTIVO, adjustment.method)
        assertEquals(7L, adjustment.occurredAt)
    }

    @Test
    fun `si sobra plata en el ahorro el ingreso entra al ahorro`() {
        val savings = Account(MERCADO_PAGO, AHORRO, ARS)

        val adjustment = BalanceAdjustment.movement(savings, 500, -100, Method.TRANSFERENCIA, 7)!!

        assertEquals(MovementType.INGRESO, adjustment.type)
        assertEquals(600L, adjustment.amountMinor)
        assertEquals(savings, adjustment.destination)
        assertEquals(SystemCategories.INCOME_ADJUSTMENT, adjustment.categoryId)
        assertEquals(Method.TRANSFERENCIA, adjustment.method)
    }

    @Test
    fun `en mercado pago respeta el medio elegido`() {
        val account = Account(MERCADO_PAGO, DISPONIBLE, ARS)

        assertEquals(Method.QR, BalanceAdjustment.movement(account, 0, 1, Method.QR, 7)!!.method)
    }

    @Test
    fun `sin diferencia no se crea nada`() {
        assertNull(BalanceAdjustment.movement(cash, 100, 100, Method.TRANSFERENCIA, 7))
    }

    @Test
    fun `el saldo real no puede ser negativo`() {
        assertThrows(IllegalArgumentException::class.java) {
            BalanceAdjustment.movement(cash, -1, 0, Method.TRANSFERENCIA, 7)
        }
    }
}
