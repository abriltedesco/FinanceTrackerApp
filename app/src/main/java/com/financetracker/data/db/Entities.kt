package com.financetracker.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.financetracker.domain.Category
import com.financetracker.domain.CategoryKind
import com.financetracker.domain.Currency
import com.financetracker.domain.InitialBalance
import com.financetracker.domain.LoadMethod
import com.financetracker.domain.Method
import com.financetracker.domain.Movement
import com.financetracker.domain.MovementType
import com.financetracker.domain.Place
import com.financetracker.domain.Pocket

@Entity(tableName = "movements")
data class MovementEntity(
    @PrimaryKey val id: String,
    val type: MovementType,
    val amountMinor: Long,
    val currency: Currency,
    val occurredAt: Long,
    val fromPlace: Place?,
    val fromPocket: Pocket?,
    val toPlace: Place?,
    val toPocket: Pocket?,
    val method: Method,
    val categoryId: String?,
    val counterparty: String?,
    val note: String?,
    val loadMethod: LoadMethod,
    val createdAt: Long,
    val updatedAt: Long,
) {
    fun toDomain() = Movement(
        id, type, amountMinor, currency, occurredAt, fromPlace, fromPocket, toPlace, toPocket,
        method, categoryId, counterparty, note, loadMethod, createdAt, updatedAt,
    )
}

fun Movement.toEntity() = MovementEntity(
    id, type, amountMinor, currency, occurredAt, fromPlace, fromPocket, toPlace, toPocket,
    method, categoryId, counterparty, note, loadMethod, createdAt, updatedAt,
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val kind: CategoryKind,
    val icon: String,
    val color: String,
    val system: Boolean,
    val updatedAt: Long,
) {
    fun toDomain() = Category(id, name, kind, icon, color, system, updatedAt)
}

fun Category.toEntity() = CategoryEntity(id, name, kind, icon, color, system, updatedAt)

@Entity(tableName = "initial_balances", primaryKeys = ["place", "pocket", "currency"])
data class InitialBalanceEntity(
    val place: Place,
    val pocket: Pocket,
    val currency: Currency,
    val amountMinor: Long,
    val updatedAt: Long,
) {
    fun toDomain() = InitialBalance(place, pocket, currency, amountMinor, updatedAt)
}
