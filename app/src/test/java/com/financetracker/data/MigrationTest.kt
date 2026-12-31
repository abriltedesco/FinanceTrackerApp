package com.financetracker.data

import androidx.room.testing.MigrationTestHelper
import androidx.test.platform.app.InstrumentationRegistry
import com.financetracker.data.db.AppDatabase
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MigrationTest {
    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AppDatabase::class.java)

    @Test
    fun `la migracion 1 a 2 conserva movimientos, categorias y saldos`() {
        // Ruta completa: con solo el nombre, Room falla en Windows al comparar rutas.
        val name = InstrumentationRegistry.getInstrumentation().targetContext.getDatabasePath("migration.db").path
        helper.createDatabase(name, 1).use { db ->
            db.execSQL(
                "INSERT INTO movements (id, type, amountMinor, currency, occurredAt, method, loadMethod, createdAt, updatedAt) " +
                    "VALUES ('m', 'GASTO', 100, 'ARS', 1, 'EFECTIVO', 'MANUAL', 1, 1)",
            )
            db.execSQL("INSERT INTO categories VALUES ('c', 'Comida', 'GASTO', 'food', '#FFFFFF', 0, 1)")
            db.execSQL("INSERT INTO initial_balances VALUES ('EFECTIVO', 'DISPONIBLE', 'ARS', 500, 1)")
        }

        helper.runMigrationsAndValidate(name, 2, true, AppDatabase.MIGRATION_1_2).use { db ->
            fun single(sql: String) = db.query(sql).use {
                it.moveToFirst()
                it.getString(0)
            }
            assertEquals("100", single("SELECT amountMinor FROM movements WHERE id = 'm'"))
            assertEquals("Comida", single("SELECT name FROM categories WHERE id = 'c'"))
            assertEquals("500", single("SELECT amountMinor FROM initial_balances"))
            assertEquals("0", single("SELECT COUNT(*) FROM subscriptions"))
        }
    }

    @Test
    fun `la migracion 2 a 3 conserva los datos`() {
        val name = InstrumentationRegistry.getInstrumentation().targetContext.getDatabasePath("migration.db").path
        helper.createDatabase(name, 2).use { db ->
            db.execSQL("INSERT INTO categories VALUES ('c', 'Comida', 'GASTO', 'food', '#FFFFFF', 0, 1)")
            db.execSQL("INSERT INTO initial_balances VALUES ('EFECTIVO', 'DISPONIBLE', 'ARS', 500, 1)")
            db.execSQL(
                "INSERT INTO subscriptions VALUES " +
                    "('s', 'Internet', 100, 'ARS', 'MENSUAL', 1, NULL, 'c', 'EFECTIVO', 'EFECTIVO', '2026-01-01', 1)",
            )
            db.execSQL("INSERT INTO due_resolutions VALUES ('s', '2026-01', 'OMITIDO', NULL, 1)")
        }

        helper.runMigrationsAndValidate(name, 3, true, AppDatabase.MIGRATION_2_3).use { db ->
            fun single(sql: String) = db.query(sql).use {
                it.moveToFirst()
                it.getString(0)
            }
            assertEquals("Comida", single("SELECT name FROM categories WHERE id = 'c'"))
            assertEquals("500", single("SELECT amountMinor FROM initial_balances"))
            assertEquals("Internet", single("SELECT name FROM subscriptions WHERE id = 's'"))
            assertEquals("OMITIDO", single("SELECT status FROM due_resolutions"))
            assertEquals("0", single("SELECT COUNT(*) FROM savings_goals"))
        }
    }
}

