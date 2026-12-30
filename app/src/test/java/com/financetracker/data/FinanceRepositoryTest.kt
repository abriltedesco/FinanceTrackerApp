package com.financetracker.data

import androidx.test.core.app.ApplicationProvider
import com.financetracker.data.db.AppDatabase
import com.financetracker.domain.Account
import com.financetracker.domain.BalanceCalculator
import com.financetracker.domain.CategoryKind
import com.financetracker.domain.Currency
import com.financetracker.domain.LoadMethod
import com.financetracker.domain.Money
import com.financetracker.domain.MovementError
import com.financetracker.domain.Place
import com.financetracker.domain.Pocket
import com.financetracker.domain.SystemCategories
import com.financetracker.domain.expense
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FinanceRepositoryTest {
    private lateinit var db: AppDatabase
    private lateinit var repository: FinanceRepository
    private var now = 5_000L

    private val cash = Account(Place.EFECTIVO, Pocket.DISPONIBLE, Currency.ARS)
    private val mercadoPago = Account(Place.MERCADO_PAGO, Pocket.DISPONIBLE, Currency.ARS)

    @Before
    fun setUp() {
        db = AppDatabase.inMemory(ApplicationProvider.getApplicationContext())
        repository = FinanceRepository(db) { now }
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun `al crear la base quedan las categorias predefinidas`() = runBlocking {
        val categories = repository.categories.first()
        val names = categories.groupBy({ it.kind }, { it.name })

        assertEquals(
            setOf("Comida", "Transporte", "Hogar", "Servicios", "Salud", "Ocio", "Otros", "Ajuste"),
            names.getValue(CategoryKind.GASTO).toSet(),
        )
        assertEquals(
            setOf("Sueldo", "Ventas", "Regalos", "Otros", "Ajuste"),
            names.getValue(CategoryKind.INGRESO).toSet(),
        )
        assertEquals(
            setOf("Otros", "Sueldo", "Ajuste"),
            categories.filter { it.system }.map { it.name }.toSet(),
        )
        assertTrue(categories.any { it.id == SystemCategories.INCOME_SALARY && it.name == "Sueldo" })
    }

    @Test
    fun `guarda y lee un movimiento con sus datos automaticos`() = runBlocking {
        val saved = repository.addMovement(expense(100).copy(note = "pan"))

        assertEquals(listOf(saved), repository.movements.first())
        assertTrue(saved.id.isNotEmpty())
        assertEquals(LoadMethod.MANUAL, saved.loadMethod)
        assertEquals(5_000L, saved.createdAt)
        assertEquals(5_000L, saved.updatedAt)
        assertEquals("pan", saved.note)
    }

    @Test
    fun `rechaza un movimiento invalido sin guardarlo`() = runBlocking {
        val error = assertThrows(InvalidMovementException::class.java) {
            runBlocking { repository.addMovement(expense(0)) }
        }

        assertEquals(setOf(MovementError.AMOUNT), error.errors)
        assertTrue(repository.movements.first().isEmpty())
    }

    @Test
    fun `guardar saldos iniciales escribe las ocho filas`() = runBlocking {
        repository.saveInitialBalances(mapOf(cash to 200_00L))

        val rows = repository.initialBalances.first()
        assertEquals(8, rows.size)
        assertEquals(200_00L, rows.single { it.account == cash }.amountMinor)
        assertEquals(5_000L, rows.single { it.account == cash }.updatedAt)
        assertEquals(0L, rows.single { it.account == mercadoPago }.updatedAt)
    }

    @Test
    fun `al editar saldos solo cambia la fecha de los que cambian`() = runBlocking {
        repository.saveInitialBalances(mapOf(cash to 200_00L, mercadoPago to 100_00L))
        now = 9_000L

        repository.saveInitialBalances(mapOf(mercadoPago to 150_00L))

        val rows = repository.initialBalances.first().associateBy { it.account }
        assertEquals(200_00L, rows.getValue(cash).amountMinor)
        assertEquals(5_000L, rows.getValue(cash).updatedAt)
        assertEquals(150_00L, rows.getValue(mercadoPago).amountMinor)
        assertEquals(9_000L, rows.getValue(mercadoPago).updatedAt)
    }

    @Test
    fun `rechaza saldos iniciales negativos o fuera del maximo`() {
        listOf(-1L, Money.MAX_MINOR + 1).forEach { amount ->
            assertThrows(IllegalArgumentException::class.java) {
                runBlocking { repository.saveInitialBalances(mapOf(cash to amount)) }
            }
        }
    }

    @Test
    fun `deshacer un alta la quita y solo una vez`() = runBlocking {
        repository.addMovement(expense(100))
        val second = repository.addMovement(expense(200))

        assertTrue(repository.undo())
        assertFalse(repository.undo())

        val remaining = repository.movements.first()
        assertEquals(1, remaining.size)
        assertFalse(remaining.any { it.id == second.id })
    }

    private suspend fun cashBalance() = BalanceCalculator
        .calculate(repository.initialBalances.first(), repository.movements.first())
        .of(Place.EFECTIVO, Pocket.DISPONIBLE, Currency.ARS)

    @Test
    fun `editar recalcula el saldo, conserva el alta y se puede deshacer`() = runBlocking {
        repository.saveInitialBalances(mapOf(cash to 100_000L))
        val saved = repository.addMovement(expense(15_000))
        now = 9_000L

        repository.updateMovement(saved.copy(amountMinor = 12_000, createdAt = 1))

        val edited = repository.movements.first().single()
        assertEquals(88_000L, cashBalance())
        assertEquals(5_000L, edited.createdAt)
        assertEquals(9_000L, edited.updatedAt)

        repository.undo()

        assertEquals(listOf(saved), repository.movements.first())
        assertEquals(85_000L, cashBalance())
    }

    @Test
    fun `una edicion invalida no cambia nada`() = runBlocking {
        val saved = repository.addMovement(expense(100))

        assertThrows(InvalidMovementException::class.java) {
            runBlocking { repository.updateMovement(saved.copy(amountMinor = 0)) }
        }

        assertEquals(listOf(saved), repository.movements.first())
    }

    @Test
    fun `eliminar recalcula el saldo y se puede deshacer`() = runBlocking {
        repository.saveInitialBalances(mapOf(cash to 100_000L))
        val saved = repository.addMovement(expense(15_000))

        repository.deleteMovement(saved.id)

        assertTrue(repository.movements.first().isEmpty())
        assertEquals(100_000L, cashBalance())

        repository.undo()

        assertEquals(listOf(saved), repository.movements.first())
        assertEquals(85_000L, cashBalance())
    }

    @Test
    fun `deshacer los saldos iniciales restaura el estado anterior`() = runBlocking {
        repository.saveInitialBalances(mapOf(cash to 200_00L))
        val before = repository.initialBalances.first()
        repository.saveInitialBalances(mapOf(cash to 1L))

        repository.undo()

        assertEquals(before.toSet(), repository.initialBalances.first().toSet())
    }
}
