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

    private suspend fun category(id: String) = repository.categories.first().singleOrNull { it.id == id }

    private suspend fun addPets() = repository.addCategory("Mascotas", CategoryKind.GASTO, "paw", "#4DB6AC")

    @Test
    fun `crea una categoria propia y se puede deshacer`() = runBlocking {
        val before = repository.categories.first()

        val pets = repository.addCategory("  Mascotas ", CategoryKind.GASTO, "paw", "#4DB6AC")

        assertEquals("Mascotas", pets.name)
        assertFalse(pets.system)
        assertEquals(5_000L, pets.updatedAt)
        assertEquals(pets, category(pets.id))

        repository.undo()

        assertEquals(before, repository.categories.first())
    }

    @Test
    fun `renombra una categoria y se puede deshacer`() = runBlocking {
        val pets = addPets()
        now = 9_000L

        repository.updateCategory(pets.id, "Animales", "star", "#FFB74D")

        assertEquals(
            pets.copy(name = "Animales", icon = "star", color = "#FFB74D", updatedAt = 9_000L),
            category(pets.id),
        )

        repository.undo()

        assertEquals(pets, category(pets.id))
    }

    @Test
    fun `no admite nombres repetidos ni vacios dentro del mismo tipo`() = runBlocking {
        val pets = addPets()
        val invalid = listOf("comida", " COMÍDA ", "mascotas", "Ajuste", "   ")

        invalid.forEach { name ->
            assertThrows(InvalidCategoryException::class.java) {
                runBlocking { repository.addCategory(name, CategoryKind.GASTO, "paw", "#4DB6AC") }
            }
        }
        assertThrows(InvalidCategoryException::class.java) {
            runBlocking { repository.updateCategory(pets.id, "Hogar", "paw", "#4DB6AC") }
        }
        // El mismo nombre sí vale en el otro tipo, y una categoría puede conservar el suyo.
        repository.addCategory("Comida", CategoryKind.INGRESO, "food", "#FFB74D")
        repository.updateCategory(pets.id, "MASCOTAS", "paw", "#4DB6AC")
        Unit
    }

    @Test
    fun `las categorias del sistema no se renombran ni se eliminan`() = runBlocking {
        val before = repository.categories.first()
        val system = before.filter { it.system }
        assertTrue(system.any { it.id == SystemCategories.INCOME_SALARY })

        system.forEach {
            assertThrows(IllegalArgumentException::class.java) {
                runBlocking { repository.updateCategory(it.id, "Otra cosa", it.icon, it.color) }
            }
            assertThrows(IllegalArgumentException::class.java) {
                runBlocking { repository.deleteCategory(it.id) }
            }
        }

        assertEquals(before, repository.categories.first())
    }

    @Test
    fun `al deshacer la eliminacion la categoria vuelve a su lugar en la lista`() = runBlocking {
        addPets()
        val before = repository.categories.first()

        repository.deleteCategory("gasto-salud")
        repository.undo()

        assertEquals(before, repository.categories.first())
    }

    @Test
    fun `eliminar una categoria pasa sus movimientos a Otros y se puede deshacer`() = runBlocking {
        val pets = addPets()
        val saved = repository.addMovement(expense(100).copy(categoryId = pets.id))
        val other = repository.addMovement(expense(50).copy(categoryId = "gasto-comida"))
        now = 9_000L

        repository.deleteCategory(pets.id)

        val moved = repository.movements.first().associateBy { it.id }
        assertEquals(null, category(pets.id))
        assertEquals(SystemCategories.EXPENSE_OTHERS, moved.getValue(saved.id).categoryId)
        assertEquals(9_000L, moved.getValue(saved.id).updatedAt)
        assertEquals(other, moved.getValue(other.id))

        repository.undo()

        assertEquals(pets, category(pets.id))
        assertEquals(setOf(saved, other), repository.movements.first().toSet())
    }
}
