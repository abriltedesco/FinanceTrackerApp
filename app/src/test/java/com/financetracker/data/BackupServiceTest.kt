package com.financetracker.data

import androidx.test.core.app.ApplicationProvider
import com.financetracker.data.backup.BackupError
import com.financetracker.data.backup.BackupService
import com.financetracker.data.backup.InvalidBackupException
import com.financetracker.data.db.AppDatabase
import com.financetracker.domain.Account
import com.financetracker.domain.BackupData
import com.financetracker.domain.CategoryKind
import com.financetracker.domain.Currency
import com.financetracker.domain.Frequency
import com.financetracker.domain.GoalType
import com.financetracker.domain.Method
import com.financetracker.domain.Place
import com.financetracker.domain.Pocket
import com.financetracker.domain.Subscription
import com.financetracker.domain.expense
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BackupServiceTest {
    private val databases = mutableListOf<AppDatabase>()
    private var now = 1_800_000_000_000L
    private val cash = Account(Place.EFECTIVO, Pocket.DISPONIBLE, Currency.ARS)

    private fun app(): Pair<FinanceRepository, BackupService> {
        val db = AppDatabase.inMemory(ApplicationProvider.getApplicationContext()).also(databases::add)
        val repository = FinanceRepository(db) { now }
        return repository to BackupService(repository) { now }
    }

    private lateinit var repository: FinanceRepository
    private lateinit var service: BackupService

    @Before
    fun setUp() {
        val (repository, service) = app()
        this.repository = repository
        this.service = service
    }

    @After
    fun tearDown() = databases.forEach { it.close() }

    /** Un poco de todo: categoría propia, una predefinida borrada, movimientos, suscripción y meta. */
    private suspend fun load() {
        repository.saveInitialBalances(mapOf(cash to 10_000L))
        val own = repository.addCategory("Kiosco", CategoryKind.GASTO, "cup", "#4DD0E1")
        repository.deleteCategory("gasto-ocio")
        repository.addMovement(expense(500).copy(categoryId = own.id, note = "alfajor"))
        val subscription = repository.saveSubscription(
            Subscription(
                name = "Internet", amountMinor = 900, currency = Currency.ARS, frequency = Frequency.MENSUAL,
                dueDay = 1, categoryId = "gasto-servicios", place = Place.EFECTIVO, method = Method.EFECTIVO,
                startDate = LocalDate.of(2026, 1, 1),
            ),
        )
        repository.skipDue(subscription.id, "2027-01")
        repository.saveGoal(GoalType.PORCENTAJE, 10)
    }

    private fun BackupData.sorted() = copy(
        categories = categories.sortedBy { it.id },
        movements = movements.sortedBy { it.id },
    )

    @Test
    fun `exportar e importar en una app vacia deja todo igual`() = runBlocking {
        load()
        val text = service.export()
        val (other, otherService) = app()

        val result = otherService.import(text)

        assertEquals(repository.snapshot().sorted(), other.snapshot().sorted())
        assertEquals(1, result.added)
        assertEquals(0, result.updated)
        assertTrue(result.changed)
        assertTrue(result.negatives.isEmpty())
    }

    @Test
    fun `reimportar el mismo archivo no cambia nada`() = runBlocking {
        load()
        val text = service.export()
        val before = repository.snapshot()

        val result = service.import(text)

        assertEquals(before, repository.snapshot())
        assertEquals(0, result.added)
        assertEquals(0, result.updated)
        assertEquals(1, result.unchanged)
        assertFalse(result.changed)
    }

    @Test
    fun `deshacer una importacion restaura los datos anteriores`() = runBlocking {
        load()
        val text = service.export()
        val (other, otherService) = app()
        val empty = other.snapshot()
        otherService.import(text)

        assertTrue(other.undo())

        assertEquals(empty, other.snapshot())
    }

    @Test
    fun `informa los saldos que quedan en negativo`() = runBlocking {
        load()
        repository.addMovement(expense(50_000))
        val (_, otherService) = app()
        val text = service.export()

        val result = otherService.import(text)

        assertEquals(listOf(cash), result.negatives.map { it.account })
    }

    @Test
    fun `rechaza cada archivo invalido sin modificar datos`() = runBlocking {
        load()
        val valid = service.export()
        val before = repository.snapshot()
        val movement = before.movements.single()
        val subscriptionId = before.subscriptions.single().id
        fun edit(old: String, new: String): String {
            assertTrue("no está: $old", old in valid)
            return valid.replaceFirst(old, new)
        }
        val cases = mapOf(
            "no es JSON" to ("hola" to BackupError.NOT_A_BACKUP),
            "otra app" to (edit("\"financetracker\"", "\"otra\"") to BackupError.NOT_A_BACKUP),
            "versión desconocida" to
                (edit("\"formatVersion\":1", "\"formatVersion\":2") to BackupError.UNKNOWN_VERSION),
            "falta un campo" to (edit("\"amountMinor\":500,", "") to BackupError.INVALID),
            "monto fuera de rango" to (edit("\"amountMinor\":500,", "\"amountMinor\":0,") to BackupError.INVALID),
            "valor desconocido" to (edit("\"GASTO\"", "\"REGALO\"") to BackupError.INVALID),
            "color inválido" to (edit("#4DD0E1", "azul") to BackupError.INVALID),
            "categoría inexistente" to
                (edit("\"categoryId\":\"${movement.categoryId}\"", "\"categoryId\":\"x\"") to BackupError.INVALID),
            "resolución sin suscripción" to
                (edit("\"subscriptionId\":\"$subscriptionId\"", "\"subscriptionId\":\"x\"") to BackupError.INVALID),
            "identificador repetido" to
                (valid.replace(Regex("\"movements\":\\[(\\{[^}]*})]"), "\"movements\":[$1,$1]") to
                    BackupError.INVALID),
            "meta inválida" to (edit("\"value\":10", "\"value\":101") to BackupError.INVALID),
            "fecha inválida" to (edit("\"2027-01\"", "\"2027-13\"") to BackupError.INVALID),
        )

        cases.forEach { (name, case) ->
            val (text, expected) = case
            val error = runCatching { service.import(text) }.exceptionOrNull()
            assertEquals(name, expected, (error as? InvalidBackupException)?.error)
            assertEquals(name, before, repository.snapshot())
        }
    }

    @Test
    fun `acepta una fecha futura`() = runBlocking {
        load()
        val text = service.export()
        val (other, otherService) = app()
        now -= 1_000_000

        otherService.import(text)

        assertEquals(1, other.snapshot().movements.size)
    }
}
