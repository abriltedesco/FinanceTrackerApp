package com.financetracker.data.backup

import com.financetracker.domain.Account
import com.financetracker.domain.BackupData
import com.financetracker.domain.Category
import com.financetracker.domain.CategoryKind
import com.financetracker.domain.CategoryNames
import com.financetracker.domain.Currency
import com.financetracker.domain.DueResolution
import com.financetracker.domain.Frequency
import com.financetracker.domain.GoalType
import com.financetracker.domain.InitialBalance
import com.financetracker.domain.LoadMethod
import com.financetracker.domain.Method
import com.financetracker.domain.Money
import com.financetracker.domain.Movement
import com.financetracker.domain.MovementType
import com.financetracker.domain.MovementValidator
import com.financetracker.domain.Place
import com.financetracker.domain.Pocket
import com.financetracker.domain.Resolution
import com.financetracker.domain.SavingsGoal
import com.financetracker.domain.Subscription
import com.financetracker.domain.SystemCategories
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.intOrNull

enum class BackupError { NOT_A_BACKUP, UNKNOWN_VERSION, INVALID }

class InvalidBackupException(val error: BackupError, cause: Throwable? = null) :
    IllegalArgumentException("Archivo rechazado: $error", cause)

/** El archivo de `contracts/backup-format.md`. */
object BackupFormat {
    private const val APP = "financetracker"
    private const val VERSION = 1

    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
    }
    private val color = Regex("#[0-9A-Fa-f]{6}")
    private val month = Regex("\\d{4}-(0[1-9]|1[0-2])")
    private val year = Regex("\\d{4}")

    fun write(data: BackupData, exportedAt: Long): String = json.encodeToString(
        BackupFile.serializer(),
        BackupFile(
            APP,
            VERSION,
            exportedAt,
            data.categories.map { CategoryDto(it.id, it.name, it.kind, it.icon, it.color, it.system, it.updatedAt) },
            data.initialBalances.map {
                BalanceDto(it.place, it.pocket, it.currency, it.amountMinor, it.updatedAt)
            },
            data.movements.map {
                MovementDto(
                    it.id, it.type, it.amountMinor, it.currency, it.occurredAt, it.fromPlace, it.fromPocket,
                    it.toPlace, it.toPocket, it.method, it.categoryId, it.counterparty, it.note, it.loadMethod,
                    it.createdAt, it.updatedAt,
                )
            },
            data.subscriptions.map {
                SubscriptionDto(
                    it.id, it.name, it.amountMinor, it.currency, it.frequency, it.dueDay, it.dueMonth,
                    it.categoryId, it.place, it.method, it.startDate.toString(), it.updatedAt,
                )
            },
            data.resolutions.map {
                ResolutionDto(it.subscriptionId, it.period, it.status, it.movementId, it.updatedAt)
            },
            data.goals.map { GoalDto(it.month.toString(), it.type, it.value, it.updatedAt) },
        ),
    )

    /** [categories] son las de la app, a las que el archivo puede apuntar sin traerlas. */
    fun read(text: String, categories: List<Category>): BackupData {
        val root = runCatching { json.parseToJsonElement(text) as JsonObject }
            .getOrElse { throw InvalidBackupException(BackupError.NOT_A_BACKUP, it) }
        if ((root["app"] as? JsonPrimitive)?.content != APP) throw InvalidBackupException(BackupError.NOT_A_BACKUP)
        val version = (root["formatVersion"] as? JsonPrimitive)?.intOrNull
            ?: throw InvalidBackupException(BackupError.INVALID)
        if (version != VERSION) throw InvalidBackupException(BackupError.UNKNOWN_VERSION)

        return try {
            json.decodeFromJsonElement<BackupFile>(root).toData().also { validate(it, categories) }
        } catch (e: Exception) {
            throw InvalidBackupException(BackupError.INVALID, e)
        }
    }

    private fun BackupFile.toData() = BackupData(
        categories.map { Category(it.id, it.name, it.kind, it.icon, it.color, it.system, it.updatedAt) },
        initialBalances.map { InitialBalance(it.place, it.pocket, it.currency, it.amountMinor, it.updatedAt) },
        movements.map {
            Movement(
                it.id, it.type, it.amountMinor, it.currency, it.occurredAt, it.fromPlace, it.fromPocket,
                it.toPlace, it.toPocket, it.method, it.categoryId, it.counterparty, it.note, it.loadMethod,
                it.createdAt, it.updatedAt,
            )
        },
        subscriptions.map {
            Subscription(
                it.id, it.name, it.amountMinor, it.currency, it.frequency, it.dueDay, it.dueMonth,
                it.categoryId, it.place, it.method, LocalDate.parse(it.startDate), it.updatedAt,
            )
        },
        resolutions.map { DueResolution(it.subscriptionId, it.period, it.status, it.movementId, it.updatedAt) },
        savingsGoals.map {
            require(month.matches(it.month))
            SavingsGoal(YearMonth.parse(it.month), it.type, it.value, it.updatedAt)
        },
    )

    private fun validate(data: BackupData, local: List<Category>) {
        fun <T> unique(items: List<T>, key: (T) -> Any) = require(items.distinctBy(key).size == items.size)

        unique(data.categories) { it.id }
        unique(data.initialBalances) { Account(it.place, it.pocket, it.currency) }
        unique(data.movements) { it.id }
        unique(data.subscriptions) { it.id }
        unique(data.resolutions) { it.subscriptionId to it.period }
        unique(data.goals) { it.month }

        val localById = local.associateBy { it.id }
        data.categories.forEachIndexed { index, category ->
            require(category.id.isNotBlank() && color.matches(category.color))
            require(category.system == (category.id in SystemCategories.system))
            require(localById[category.id]?.kind?.let { it == category.kind } != false)
            require(CategoryNames.error(category.name, category.kind, data.categories.take(index)) == null)
        }

        val known = data.categories + local.filterNot { old -> data.categories.any { it.id == old.id } }
        data.initialBalances.forEach { require(it.amountMinor in 0..Money.MAX_MINOR) }
        // La fecha futura no se controla al importar.
        data.movements.forEach {
            require(it.id.isNotBlank() && MovementValidator.validate(it, known, Long.MAX_VALUE).isEmpty())
        }
        data.subscriptions.forEach { require(it.id.isNotBlank() && it.isValid(known)) }
        val subscriptions = data.subscriptions.mapTo(HashSet()) { it.id }
        data.resolutions.forEach {
            require(it.subscriptionId in subscriptions)
            require(month.matches(it.period) || year.matches(it.period))
            require(it.status == Resolution.CONFIRMADO || it.movementId == null)
        }
        data.goals.forEach { require(SavingsGoal.isValid(it.type, it.value)) }
    }
}

// Sin valor por defecto, el campo es obligatorio.

@Serializable
private data class BackupFile(
    val app: String,
    val formatVersion: Int,
    val exportedAt: Long,
    val categories: List<CategoryDto>,
    val initialBalances: List<BalanceDto>,
    val movements: List<MovementDto>,
    val subscriptions: List<SubscriptionDto>,
    val resolutions: List<ResolutionDto>,
    val savingsGoals: List<GoalDto>,
)

@Serializable
private data class CategoryDto(
    val id: String,
    val name: String,
    val kind: CategoryKind,
    val icon: String,
    val color: String,
    val system: Boolean,
    val updatedAt: Long,
)

@Serializable
private data class BalanceDto(
    val place: Place,
    val pocket: Pocket,
    val currency: Currency,
    val amountMinor: Long,
    val updatedAt: Long,
)

@Serializable
private data class MovementDto(
    val id: String,
    val type: MovementType,
    val amountMinor: Long,
    val currency: Currency,
    val occurredAt: Long,
    val fromPlace: Place? = null,
    val fromPocket: Pocket? = null,
    val toPlace: Place? = null,
    val toPocket: Pocket? = null,
    val method: Method,
    val categoryId: String? = null,
    val counterparty: String? = null,
    val note: String? = null,
    val loadMethod: LoadMethod,
    val createdAt: Long,
    val updatedAt: Long,
)

@Serializable
private data class SubscriptionDto(
    val id: String,
    val name: String,
    val amountMinor: Long,
    val currency: Currency,
    val frequency: Frequency,
    val dueDay: Int,
    val dueMonth: Int? = null,
    val categoryId: String,
    val place: Place,
    val method: Method,
    val startDate: String,
    val updatedAt: Long,
)

@Serializable
private data class ResolutionDto(
    val subscriptionId: String,
    val period: String,
    val status: Resolution,
    val movementId: String? = null,
    val updatedAt: Long,
)

@Serializable
private data class GoalDto(
    val month: String,
    val type: GoalType,
    val value: Long,
    val updatedAt: Long,
)
