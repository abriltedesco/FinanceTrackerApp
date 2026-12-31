package com.financetracker.data

import com.financetracker.data.backup.BackupFormat
import com.financetracker.data.db.SeedCategories
import com.financetracker.domain.Account
import com.financetracker.domain.BackupData
import com.financetracker.domain.CategoryKind
import com.financetracker.domain.Currency
import com.financetracker.domain.InitialBalance
import com.financetracker.domain.Method
import com.financetracker.domain.Movement
import com.financetracker.domain.MovementType
import com.financetracker.domain.Place
import com.financetracker.domain.Pocket
import java.io.File
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Test

/** Deja en `app/build/sample-backup.json` los datos para medir el rendimiento (SC-004). */
class SampleBackupGenerator {
    @Test
    fun `genera un archivo con 5000 movimientos`() {
        val now = System.currentTimeMillis()
        val random = Random(1)
        val expenses = SeedCategories.all.filter { it.kind == CategoryKind.GASTO }
        val incomes = SeedCategories.all.filter { it.kind == CategoryKind.INGRESO }
        // Uno cada 3 horas hacia atrás: algo más de un año y medio, con el mes actual cargado.
        val movements = List(5_000) { index ->
            val date = now - index * 3 * 3_600_000L
            val place = if (random.nextBoolean()) Place.EFECTIVO else Place.MERCADO_PAGO
            val method = if (place == Place.EFECTIVO) Method.EFECTIVO else Method.TRANSFERENCIA
            val movement = Movement(
                id = "muestra-$index", type = MovementType.GASTO, currency = Currency.ARS,
                amountMinor = random.nextLong(10_000, 2_000_000), occurredAt = date, method = method,
                createdAt = date, updatedAt = date,
            )
            if (index % 10 == 0) {
                movement.copy(
                    type = MovementType.INGRESO, amountMinor = movement.amountMinor * 12,
                    toPlace = place, toPocket = Pocket.DISPONIBLE, categoryId = incomes.random(random).id,
                )
            } else {
                movement.copy(fromPlace = place, fromPocket = Pocket.DISPONIBLE, categoryId = expenses.random(random).id)
            }
        }
        val data = BackupData(
            categories = SeedCategories.all,
            initialBalances = Account.all.map { InitialBalance(it.place, it.pocket, it.currency, 0, now) },
            movements = movements,
        )

        val text = BackupFormat.write(data, now)
        File("build/sample-backup.json").apply { parentFile?.mkdirs() }.writeText(text)

        assertEquals(data, BackupFormat.read(text, emptyList()))
    }
}
