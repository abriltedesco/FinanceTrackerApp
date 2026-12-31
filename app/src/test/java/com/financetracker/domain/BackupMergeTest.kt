package com.financetracker.domain

import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class BackupMergeTest {
    private val food = category("gasto-comida", "Comida")
    private val others = category(SystemCategories.EXPENSE_OTHERS, "Otros", system = true)
    private val predefined = setOf(food.id)

    private fun category(
        id: String,
        name: String,
        kind: CategoryKind = CategoryKind.GASTO,
        system: Boolean = false,
        updatedAt: Long = 0,
    ) = Category(id, name, kind, "food", "#FFB74D", system, updatedAt)

    private fun movement(id: String, updatedAt: Long = 1, amount: Long = 100, categoryId: String = food.id) =
        expense(amount).copy(id = id, categoryId = categoryId, updatedAt = updatedAt)

    private fun subscription(id: String = "s", categoryId: String = food.id, updatedAt: Long = 1) = Subscription(
        id, "Música", 500, Currency.ARS, Frequency.MENSUAL, 10, null, categoryId, Place.EFECTIVO,
        Method.EFECTIVO, LocalDate.of(2026, 1, 1), updatedAt,
    )

    private fun merge(local: BackupData, incoming: BackupData) = BackupMerge.merge(local, incoming, predefined)

    @Test
    fun `agrega lo nuevo y entre iguales gana el mas reciente`() {
        val local = BackupData(listOf(food), movements = listOf(movement("a", 5), movement("b", 5), movement("c", 5)))
        val incoming = BackupData(
            listOf(food),
            movements = listOf(
                movement("a", 6, amount = 900),
                movement("b", 5, amount = 900),
                movement("c", 4, amount = 900),
                movement("d"),
            ),
        )

        val result = merge(local, incoming)

        assertEquals(listOf(900L, 100L, 100L, 100L), result.data.movements.map { it.amountMinor })
        assertEquals(listOf("a", "b", "c", "d"), result.data.movements.map { it.id })
        assertEquals(1, result.added)
        assertEquals(1, result.updated)
        assertEquals(2, result.unchanged)
    }

    @Test
    fun `reimportar lo mismo no agrega ni actualiza`() {
        val data = BackupData(listOf(food), movements = listOf(movement("a")), subscriptions = listOf(subscription()))
        val incoming = data.copy(categories = listOf(food.copy(id = "otro-id")))
        val first = merge(data, incoming)

        assertEquals(data.copy(initialBalances = first.data.initialBalances), first.data)
        assertEquals(0, first.added)
        assertEquals(0, first.updated)
    }

    @Test
    fun `una categoria nueva con nombre ya usado se une a la local`() {
        val local = BackupData(listOf(food), movements = listOf(movement("local")))
        val incoming = BackupData(
            listOf(category("nueva", "COMÍDA"), category("ingreso", "Comida", CategoryKind.INGRESO)),
            movements = listOf(movement("a", categoryId = "nueva")),
            subscriptions = listOf(subscription(categoryId = "nueva")),
        )

        val result = merge(local, incoming).data

        assertEquals(listOf(food.id, "ingreso"), result.categories.map { it.id })
        assertEquals(food.id, result.movements.last().categoryId)
        assertEquals(food.id, result.subscriptions.single().categoryId)
    }

    @Test
    fun `una categoria renombrada a un nombre usado conserva el nombre local`() {
        val other = category("propia", "Súper")
        val incoming = BackupData(listOf(food.copy(name = "Súper", color = "#4DD0E1", updatedAt = 9)))

        val result = merge(BackupData(listOf(food, other)), incoming).data

        assertEquals("Comida", result.categories.first().name)
        assertEquals("#4DD0E1", result.categories.first().color)
    }

    @Test
    fun `dos renombres encadenados se aplican aunque el orden los cruce`() {
        val transport = category("gasto-transporte", "Transporte")
        val incoming = BackupData(
            listOf(food.copy(name = "Transporte", updatedAt = 9), transport.copy(name = "Bondi", updatedAt = 9)),
        )

        val result = merge(BackupData(listOf(food, transport)), incoming).data

        assertEquals(listOf("Transporte", "Bondi"), result.categories.map { it.name })
    }

    @Test
    fun `saldo inicial, suscripcion, resolucion y meta ganan por fecha`() {
        fun data(value: Long, updatedAt: Long) = BackupData(
            listOf(food),
            initialBalances = listOf(
                InitialBalance(Place.EFECTIVO, Pocket.DISPONIBLE, Currency.ARS, value, updatedAt),
            ),
            subscriptions = listOf(subscription(updatedAt = updatedAt).copy(amountMinor = value)),
            resolutions = listOf(
                DueResolution("s", "2026-01", Resolution.OMITIDO, updatedAt = updatedAt),
            ),
            goals = listOf(SavingsGoal(YearMonth.of(2026, 1), GoalType.MONTO, value, updatedAt)),
        )

        val newer = merge(data(1, 5), data(2, 6)).data
        val older = merge(data(1, 5), data(2, 4)).data

        assertEquals(2L, newer.initialBalances.first().amountMinor)
        assertEquals(2L, newer.subscriptions.single().amountMinor)
        assertEquals(6L, newer.resolutions.single().updatedAt)
        assertEquals(2L, newer.goals.single().value)
        assertEquals(1L, older.initialBalances.first().amountMinor)
        assertEquals(1L, older.subscriptions.single().amountMinor)
        assertEquals(5L, older.resolutions.single().updatedAt)
        assertEquals(1L, older.goals.single().value)
        // Siempre quedan las ocho cuentas, que es lo que marca el primer uso completo.
        assertEquals(Account.all, newer.initialBalances.map { it.account })
    }

    @Test
    fun `sin movimientos se quita la predefinida que el archivo no tiene`() {
        val incoming = BackupData(listOf(others, category("uuid", "Comida")))

        val result = merge(BackupData(listOf(food, others)), incoming).data

        assertEquals(listOf(others.id, "uuid"), result.categories.map { it.id })
    }

    @Test
    fun `la predefinida ausente se conserva si hay movimientos o la usa una suscripcion`() {
        val incoming = BackupData(listOf(others))
        val withMovements = BackupData(listOf(food, others), movements = listOf(movement("a")))
        val withSubscription = BackupData(listOf(food, others), subscriptions = listOf(subscription()))
        val usedByFile = incoming.copy(subscriptions = listOf(subscription()))

        assertEquals(listOf(food, others), merge(withMovements, incoming).data.categories)
        assertEquals(listOf(food, others), merge(withSubscription, incoming).data.categories)
        assertEquals(listOf(food, others), merge(BackupData(listOf(food, others)), usedByFile).data.categories)
    }

    @Test
    fun `lo eliminado despues de exportar vuelve a aparecer`() {
        val incoming = BackupData(listOf(food, category("propia", "Kiosco")), movements = listOf(movement("a")))

        val result = merge(BackupData(listOf(food)), incoming)

        assertEquals(listOf(food.id, "propia"), result.data.categories.map { it.id })
        assertEquals(1, result.added)
    }
}
