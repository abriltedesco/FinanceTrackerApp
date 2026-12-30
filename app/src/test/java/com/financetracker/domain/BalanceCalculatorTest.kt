package com.financetracker.domain

import com.financetracker.domain.Currency.ARS
import com.financetracker.domain.Currency.USD
import com.financetracker.domain.Place.EFECTIVO
import com.financetracker.domain.Place.MERCADO_PAGO
import com.financetracker.domain.Pocket.AHORRO
import com.financetracker.domain.Pocket.DISPONIBLE
import org.junit.Assert.assertEquals
import org.junit.Test

class BalanceCalculatorTest {
    private val initial = listOf(
        InitialBalance(EFECTIVO, DISPONIBLE, ARS, 200_000_00),
        InitialBalance(MERCADO_PAGO, DISPONIBLE, ARS, 100_000_00),
        InitialBalance(EFECTIVO, DISPONIBLE, USD, 100_00),
    )

    @Test
    fun `saldo inicial mas entradas menos salidas`() {
        val balances = BalanceCalculator.calculate(
            initial,
            listOf(income(1_000_00), expense(300_00)),
        )

        assertEquals(200_700_00, balances.of(EFECTIVO, DISPONIBLE, ARS))
    }

    @Test
    fun `un movimiento propio cambia disponible y ahorro pero no el total`() {
        val balances = BalanceCalculator.calculate(
            initial,
            listOf(
                transfer(50_000_00, EFECTIVO, DISPONIBLE, MERCADO_PAGO, DISPONIBLE),
                transfer(100_000_00, MERCADO_PAGO, DISPONIBLE, MERCADO_PAGO, AHORRO),
            ),
        )

        assertEquals(150_000_00, balances.of(EFECTIVO, DISPONIBLE, ARS))
        assertEquals(50_000_00, balances.of(MERCADO_PAGO, DISPONIBLE, ARS))
        assertEquals(200_000_00, balances.available(ARS))
        assertEquals(100_000_00, balances.savings(ARS))
        assertEquals(300_000_00, balances.total(ARS))
    }

    @Test
    fun `mover ahorro de lugar no cambia el ahorro total`() {
        val balances = BalanceCalculator.calculate(
            listOf(InitialBalance(MERCADO_PAGO, AHORRO, ARS, 100_000_00)),
            listOf(transfer(100_000_00, MERCADO_PAGO, AHORRO, EFECTIVO, AHORRO)),
        )

        assertEquals(0, balances.of(MERCADO_PAGO, AHORRO, ARS))
        assertEquals(100_000_00, balances.of(EFECTIVO, AHORRO, ARS))
        assertEquals(100_000_00, balances.savings(ARS))
    }

    @Test
    fun `un gasto desde el ahorro no toca el disponible`() {
        val balances = BalanceCalculator.calculate(
            initial + InitialBalance(MERCADO_PAGO, AHORRO, ARS, 100_000_00),
            listOf(expense(20_000_00, MERCADO_PAGO, AHORRO)),
        )

        assertEquals(80_000_00, balances.savings(ARS))
        assertEquals(300_000_00, balances.available(ARS))
    }

    @Test
    fun `las monedas no se mezclan`() {
        val balances = BalanceCalculator.calculate(initial, listOf(expense(30_00, currency = USD)))

        assertEquals(70_00, balances.total(USD))
        assertEquals(300_000_00, balances.total(ARS))
    }

    @Test
    fun `suma 5000 movimientos sin error de redondeo`() {
        val movements = List(5_000) { index -> if (index % 2 == 0) income(10) else expense(3) }

        val balances = BalanceCalculator.calculate(emptyList(), movements)

        assertEquals(2_500L * 10 - 2_500L * 3, balances.total(ARS))
    }
}
