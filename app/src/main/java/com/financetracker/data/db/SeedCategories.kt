package com.financetracker.data.db

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.financetracker.domain.Category
import com.financetracker.domain.CategoryKind
import com.financetracker.domain.CategoryKind.GASTO
import com.financetracker.domain.CategoryKind.INGRESO
import com.financetracker.domain.SystemCategories

/** Categorías predefinidas, con los iconos y colores de la maqueta. */
object SeedCategories : RoomDatabase.Callback() {
    val all = listOf(
        category("gasto-comida", "Comida", GASTO, "food", "#FFB74D"),
        category("gasto-transporte", "Transporte", GASTO, "bus", "#4DD0E1"),
        category("gasto-hogar", "Hogar", GASTO, "house", "#D7A98C"),
        category("gasto-servicios", "Servicios", GASTO, "bolt", "#FFD54F"),
        category("gasto-salud", "Salud", GASTO, "health", "#F48FB1"),
        category("gasto-ocio", "Ocio", GASTO, "game", "#CE93D8"),
        category(SystemCategories.EXPENSE_OTHERS, "Otros", GASTO, "dots", "#B0BEC5", system = true),
        category(SystemCategories.EXPENSE_ADJUSTMENT, "Ajuste", GASTO, "note", "#B0BEC5", system = true),
        category(SystemCategories.INCOME_SALARY, "Sueldo", INGRESO, "work", "#AED581", system = true),
        category("ingreso-ventas", "Ventas", INGRESO, "tag", "#4DB6AC"),
        category("ingreso-regalos", "Regalos", INGRESO, "gift", "#FF8A65"),
        category(SystemCategories.INCOME_OTHERS, "Otros", INGRESO, "dots", "#B0BEC5", system = true),
        category(SystemCategories.INCOME_ADJUSTMENT, "Ajuste", INGRESO, "note", "#B0BEC5", system = true),
    )

    override fun onCreate(db: SupportSQLiteDatabase) {
        all.forEach {
            db.execSQL(
                "INSERT INTO categories (id, name, kind, icon, color, system, updatedAt) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)",
                arrayOf<Any>(it.id, it.name, it.kind.name, it.icon, it.color, if (it.system) 1 else 0, it.updatedAt),
            )
        }
    }

    private fun category(
        id: String,
        name: String,
        kind: CategoryKind,
        icon: String,
        color: String,
        system: Boolean = false,
    ) = Category(id, name, kind, icon, color, system)
}
