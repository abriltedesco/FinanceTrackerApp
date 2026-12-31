package com.financetracker.data

import androidx.room.withTransaction
import com.financetracker.data.db.AppDatabase
import com.financetracker.data.db.CategoryEntity
import com.financetracker.data.db.InitialBalanceEntity
import com.financetracker.data.db.toEntity
import com.financetracker.domain.Account
import com.financetracker.domain.BackupData
import com.financetracker.domain.Category
import com.financetracker.domain.CategoryKind
import com.financetracker.domain.CategoryNameError
import com.financetracker.domain.CategoryNames
import com.financetracker.domain.DueResolution
import com.financetracker.domain.GoalType
import com.financetracker.domain.InitialBalance
import com.financetracker.domain.LoadMethod
import com.financetracker.domain.Money
import com.financetracker.domain.Movement
import com.financetracker.domain.MovementError
import com.financetracker.domain.MovementValidator
import com.financetracker.domain.Resolution
import com.financetracker.domain.SavingsGoal
import com.financetracker.domain.Subscription
import com.financetracker.domain.SystemCategories
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class InvalidMovementException(val errors: Set<MovementError>) :
    IllegalArgumentException("Movimiento inválido: $errors")

class InvalidCategoryException(val error: CategoryNameError) :
    IllegalArgumentException("Categoría inválida: $error")

class FinanceRepository(private val db: AppDatabase, private val clock: () -> Long) {
    val movements: Flow<List<Movement>> =
        db.movements().observeAll().map { rows -> rows.map { it.toDomain() } }

    val categories: Flow<List<Category>> =
        db.categories().observeAll().map { rows -> rows.map { it.toDomain() } }

    val initialBalances: Flow<List<InitialBalance>> =
        db.initialBalances().observeAll().map { rows -> rows.map { it.toDomain() } }

    val subscriptions: Flow<List<Subscription>> =
        db.subscriptions().observeAll().map { rows -> rows.map { it.toDomain() } }

    val resolutions: Flow<List<DueResolution>> =
        db.dueResolutions().observeAll().map { rows -> rows.map { it.toDomain() } }

    val goals: Flow<List<SavingsGoal>> =
        db.savingsGoals().observeAll().map { rows -> rows.map { it.toDomain() } }

    private val mutex = Mutex()

    // Restaura lo que tocó el último cambio. Vive solo en memoria.
    private var lastUndo: (suspend () -> Unit)? = null

    private suspend fun requireValid(movement: Movement, now: Long) {
        val categories = db.categories().getAll().map { it.toDomain() }
        val errors = MovementValidator.validate(movement, categories, now)
        if (errors.isNotEmpty()) throw InvalidMovementException(errors)
    }

    suspend fun addMovement(movement: Movement): Movement = change {
        val now = clock()
        requireValid(movement, now)

        val saved = movement.copy(
            id = UUID.randomUUID().toString(),
            loadMethod = LoadMethod.MANUAL,
            createdAt = now,
            updatedAt = now,
        )
        db.movements().insert(saved.toEntity())
        saved to { db.movements().delete(saved.id) }
    }

    suspend fun updateMovement(movement: Movement): Movement = change {
        val previous = requireNotNull(db.movements().get(movement.id)) { "No existe el movimiento" }
        val now = clock()
        requireValid(movement, now)

        val saved = movement.copy(
            loadMethod = previous.loadMethod,
            createdAt = previous.createdAt,
            updatedAt = now,
        )
        db.movements().update(saved.toEntity())
        saved to { db.movements().update(previous) }
    }

    suspend fun deleteMovement(id: String): Unit = change {
        val previous = requireNotNull(db.movements().get(id)) { "No existe el movimiento" }
        db.movements().delete(id)
        Unit to { db.movements().insert(previous) }
    }

    suspend fun addCategory(name: String, kind: CategoryKind, icon: String, color: String): Category = change {
        requireValidName(name, kind)
        val saved = Category(UUID.randomUUID().toString(), name.trim(), kind, icon, color, false, clock())
        db.categories().insert(saved.toEntity())
        saved to { db.categories().delete(saved.id) }
    }

    suspend fun updateCategory(id: String, name: String, icon: String, color: String): Category = change {
        val previous = requireOwnCategory(id)
        requireValidName(name, previous.kind, id)
        val saved = previous.toDomain().copy(name = name.trim(), icon = icon, color = color, updatedAt = clock())
        db.categories().update(saved.toEntity())
        saved to { db.categories().update(previous) }
    }

    /** Sus movimientos pasan a "Otros" del mismo tipo. */
    suspend fun deleteCategory(id: String): Unit = change {
        val previous = requireOwnCategory(id)
        val others = when (previous.kind) {
            CategoryKind.GASTO -> SystemCategories.EXPENSE_OTHERS
            CategoryKind.INGRESO -> SystemCategories.INCOME_OTHERS
        }
        val now = clock()
        val moved = db.movements().byCategory(id)
        moved.forEach { db.movements().update(it.copy(categoryId = others, updatedAt = now)) }
        val subscriptions = db.subscriptions().byCategory(id)
        subscriptions.forEach { db.subscriptions().update(it.copy(categoryId = others, updatedAt = now)) }
        val rowId = db.categories().rowId(id)
        db.categories().delete(id)
        Unit to {
            db.categories().insert(previous)
            db.categories().setRowId(id, rowId)
            moved.forEach { db.movements().update(it) }
            subscriptions.forEach { db.subscriptions().update(it) }
        }
    }

    /** Crea la suscripción si no tiene `id`; si no, la actualiza. `startDate` la decide el repositorio. */
    suspend fun saveSubscription(subscription: Subscription): Subscription = change {
        val previous = subscription.id.takeIf { it.isNotEmpty() }?.let {
            requireNotNull(db.subscriptions().get(it)) { "No existe la suscripción" }.toDomain()
        }
        val now = clock()
        val today = Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate()
        val saved = subscription.copy(
            id = previous?.id ?: UUID.randomUUID().toString(),
            name = subscription.name.trim(),
            startDate = if (previous?.frequency == subscription.frequency) previous.startDate else today,
            updatedAt = now,
        )
        require(saved.isValid(db.categories().getAll().map { it.toDomain() })) { "Suscripción inválida" }
        if (previous == null) {
            db.subscriptions().insert(saved.toEntity())
            saved to { db.subscriptions().delete(saved.id) }
        } else {
            db.subscriptions().update(saved.toEntity())
            saved to { db.subscriptions().update(previous.toEntity()) }
        }
    }

    /** Sus gastos ya confirmados se conservan. */
    suspend fun deleteSubscription(id: String): Unit = change {
        val previous = requireNotNull(db.subscriptions().get(id)) { "No existe la suscripción" }
        val resolved = db.dueResolutions().of(id)
        db.dueResolutions().deleteOf(id)
        db.subscriptions().delete(id)
        Unit to {
            db.subscriptions().insert(previous)
            resolved.forEach { db.dueResolutions().insert(it) }
        }
    }

    /** Registra el gasto del vencimiento. Devuelve `null` si ya no estaba pendiente. */
    suspend fun confirmDue(subscriptionId: String, period: String, amountMinor: Long, occurredAt: Long): Movement? =
        change {
            val subscription = db.subscriptions().get(subscriptionId)?.toDomain()
            if (subscription == null || db.dueResolutions().get(subscriptionId, period) != null) {
                return@change null to null
            }
            val now = clock()
            val movement = subscription.expense(period, amountMinor, occurredAt).copy(createdAt = now, updatedAt = now)
            requireValid(movement, now)
            db.movements().insert(movement.toEntity())
            db.dueResolutions().insert(
                DueResolution(subscriptionId, period, Resolution.CONFIRMADO, movement.id, now).toEntity(),
            )
            movement to {
                db.movements().delete(movement.id)
                db.dueResolutions().delete(subscriptionId, period)
            }
        }

    /** Omite el vencimiento. Devuelve `false` si ya no estaba pendiente. */
    suspend fun skipDue(subscriptionId: String, period: String): Boolean = change {
        if (db.subscriptions().get(subscriptionId) == null || db.dueResolutions().get(subscriptionId, period) != null) {
            return@change false to null
        }
        db.dueResolutions().insert(
            DueResolution(subscriptionId, period, Resolution.OMITIDO, updatedAt = clock()).toEntity(),
        )
        true to { db.dueResolutions().delete(subscriptionId, period) }
    }

    /** Vuelve a pendiente un vencimiento omitido. Devuelve `false` si no lo estaba. */
    suspend fun reopenDue(subscriptionId: String, period: String): Boolean = change {
        val previous = db.dueResolutions().get(subscriptionId, period)
        if (previous?.status != Resolution.OMITIDO) return@change false to null
        db.dueResolutions().delete(subscriptionId, period)
        true to { db.dueResolutions().insert(previous) }
    }

    /** Vale desde el mes actual; los anteriores conservan la suya. Quitarla es guardar `SIN_META`. */
    suspend fun saveGoal(type: GoalType, value: Long) {
        require(SavingsGoal.isValid(type, value)) { "Meta inválida" }
        change {
            val now = clock()
            val month = YearMonth.from(Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()))
            val dao = db.savingsGoals()
            val previous = dao.get(month.toString())
            dao.save(SavingsGoal(month, type, value, now).toEntity())
            Unit to {
                if (previous == null) dao.delete(month.toString()) else dao.save(previous)
            }
        }
    }

    /** Todos los datos, leídos a la vez. */
    suspend fun snapshot(): BackupData = db.withTransaction { readAll() }

    /**
     * Reemplaza los datos por los que devuelve [transform], en una sola transacción. Si [transform]
     * falla no cambia nada.
     */
    suspend fun <T> replaceData(transform: (BackupData) -> Pair<BackupData, T>): T = change {
        val previous = readAll()
        val (next, result) = transform(previous)
        if (next == previous) return@change result to null
        writeAll(next)
        result to { writeAll(previous) }
    }

    private suspend fun readAll() = BackupData(
        db.categories().getAll().map { it.toDomain() },
        db.initialBalances().getAll().map { it.toDomain() }.sortedBy { Account.all.indexOf(it.account) },
        db.movements().getAll().map { it.toDomain() },
        db.subscriptions().getAll().map { it.toDomain() },
        db.dueResolutions().getAll().map { it.toDomain() },
        db.savingsGoals().getAll().map { it.toDomain() },
    )

    private suspend fun writeAll(data: BackupData) {
        db.categories().deleteAll()
        db.categories().insertAll(data.categories.map { it.toEntity() })
        db.initialBalances().deleteAll()
        db.initialBalances().insertAll(
            data.initialBalances.map {
                InitialBalanceEntity(it.place, it.pocket, it.currency, it.amountMinor, it.updatedAt)
            },
        )
        db.movements().deleteAll()
        db.movements().insertAll(data.movements.map { it.toEntity() })
        db.subscriptions().deleteAll()
        db.subscriptions().insertAll(data.subscriptions.map { it.toEntity() })
        db.dueResolutions().deleteAll()
        db.dueResolutions().insertAll(data.resolutions.map { it.toEntity() })
        db.savingsGoals().deleteAll()
        db.savingsGoals().insertAll(data.goals.map { it.toEntity() })
    }

    private suspend fun requireOwnCategory(id: String): CategoryEntity {
        val category = requireNotNull(db.categories().getAll().find { it.id == id }) { "No existe la categoría" }
        require(!category.system) { "Las categorías del sistema no se cambian" }
        return category
    }

    private suspend fun requireValidName(name: String, kind: CategoryKind, ownId: String? = null) {
        val categories = db.categories().getAll().map { it.toDomain() }
        CategoryNames.error(name, kind, categories, ownId)?.let { throw InvalidCategoryException(it) }
    }

    /**
     * Escribe las ocho filas. Las cuentas que no vienen en [amounts] conservan su valor
     * o, la primera vez, quedan en cero sin fecha de carga.
     */
    suspend fun saveInitialBalances(amounts: Map<Account, Long>) {
        require(amounts.values.all { it in 0..Money.MAX_MINOR }) { "Saldo inicial fuera de rango" }
        change {
            val dao = db.initialBalances()
            val previous = dao.getAll()
            val existing = previous.associateBy { it.toDomain().account }
            val now = clock()
            val rows = Account.all.map { account ->
                val old = existing[account]
                val amount = amounts[account]
                when {
                    old != null && (amount == null || amount == old.amountMinor) -> old
                    else -> InitialBalanceEntity(
                        account.place,
                        account.pocket,
                        account.currency,
                        amountMinor = amount ?: 0,
                        updatedAt = if (amount == null) 0 else now,
                    )
                }
            }
            dao.deleteAll()
            dao.insertAll(rows)
            Unit to {
                dao.deleteAll()
                dao.insertAll(previous)
            }
        }
    }

    /** Deshace el último cambio. Devuelve `false` si no había nada para deshacer. */
    suspend fun undo(): Boolean = mutex.withLock {
        val restore = lastUndo ?: return false
        db.withTransaction { restore() }
        lastUndo = null
        true
    }

    // Sin `restore` no hubo cambio, y "Deshacer" sigue apuntando al anterior.
    private suspend fun <T> change(block: suspend () -> Pair<T, (suspend () -> Unit)?>): T = mutex.withLock {
        val (result, restore) = db.withTransaction { block() }
        if (restore != null) lastUndo = restore
        result
    }
}
