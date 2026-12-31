package com.financetracker.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.financetracker.domain.Category
import com.financetracker.domain.CategoryKind
import com.financetracker.domain.Currency
import com.financetracker.domain.DueResolution
import com.financetracker.domain.Frequency
import com.financetracker.domain.GoalType
import com.financetracker.domain.InitialBalance
import com.financetracker.domain.LoadMethod
import com.financetracker.domain.Method
import com.financetracker.domain.Movement
import com.financetracker.domain.MovementType
import com.financetracker.domain.Place
import com.financetracker.domain.Pocket
import com.financetracker.domain.Resolution
import com.financetracker.domain.SavingsGoal
import com.financetracker.domain.Subscription
import java.time.LocalDate
import java.time.YearMonth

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

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey val id: String,
    val name: String,
    val amountMinor: Long,
    val currency: Currency,
    val frequency: Frequency,
    val dueDay: Int,
    val dueMonth: Int?,
    val categoryId: String,
    val place: Place,
    val method: Method,
    val startDate: String,
    val updatedAt: Long,
) {
    fun toDomain() = Subscription(
        id, name, amountMinor, currency, frequency, dueDay, dueMonth, categoryId, place, method,
        LocalDate.parse(startDate), updatedAt,
    )
}

fun Subscription.toEntity() = SubscriptionEntity(
    id, name, amountMinor, currency, frequency, dueDay, dueMonth, categoryId, place, method,
    startDate.toString(), updatedAt,
)

@Entity(tableName = "due_resolutions", primaryKeys = ["subscriptionId", "period"])
data class DueResolutionEntity(
    val subscriptionId: String,
    val period: String,
    val status: Resolution,
    val movementId: String?,
    val updatedAt: Long,
) {
    fun toDomain() = DueResolution(subscriptionId, period, status, movementId, updatedAt)
}

fun DueResolution.toEntity() = DueResolutionEntity(subscriptionId, period, status, movementId, updatedAt)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey val month: String,
    val type: GoalType,
    val value: Long,
    val updatedAt: Long,
) {
    fun toDomain() = SavingsGoal(YearMonth.parse(month), type, value, updatedAt)
}

fun SavingsGoal.toEntity() = SavingsGoalEntity(month.toString(), type, value, updatedAt)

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
