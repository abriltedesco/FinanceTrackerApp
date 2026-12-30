package com.financetracker.ui.carga

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financetracker.data.FinanceRepository
import com.financetracker.domain.Account
import com.financetracker.domain.BalanceCalculator
import com.financetracker.domain.Category
import com.financetracker.domain.Currency
import com.financetracker.domain.EntryDefaults
import com.financetracker.domain.Method
import com.financetracker.domain.Money
import com.financetracker.domain.Movement
import com.financetracker.domain.MovementType
import com.financetracker.domain.MovementValidator
import com.financetracker.domain.Place
import com.financetracker.domain.Pocket
import com.financetracker.domain.SystemCategories
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class CargaForm(
    val type: MovementType,
    val amount: String,
    val currency: Currency,
    val place: Place,
    val method: Method,
    val categoryId: String,
    val occurredAt: Long,
    val counterparty: String = "",
    val note: String = "",
    val pocket: Pocket = Pocket.DISPONIBLE,
    val from: Pair<Place, Pocket>,
    val to: Pair<Place, Pocket>,
) {
    val sameOriginAndDestination get() = type == MovementType.PROPIO && from == to
}

data class NegativeBalance(val account: Account, val balance: Long)

/** Lo que hay que confirmar antes de guardar. */
data class SaveWarning(val fromSavings: Boolean, val negative: NegativeBalance?)

class CargaViewModel(
    private val repository: FinanceRepository,
    private val clock: () -> Long = System::currentTimeMillis,
) : ViewModel() {
    /** `null` hasta que se leen los datos con los que se sugieren los valores. */
    var form by mutableStateOf<CargaForm?>(null)
        private set
    var categories by mutableStateOf(emptyList<Category>())
        private set
    var warning by mutableStateOf<SaveWarning?>(null)
        private set
    var saved by mutableStateOf<Movement?>(null)
        private set

    private var initialForm: CargaForm? = null
    private var movements = emptyList<Movement>()
    private var saving = false

    init {
        viewModelScope.launch {
            movements = repository.movements.first()
            categories = repository.categories.first()
            val type = MovementType.GASTO
            val suggestion = EntryDefaults.forType(type, movements)
            val transfer = EntryDefaults.transfer(movements)
            val start = CargaForm(
                type = type,
                amount = "",
                currency = Currency.ARS,
                place = suggestion.place,
                method = suggestion.method,
                categoryId = suggestion.categoryId,
                occurredAt = clock(),
                from = transfer.fromPlace to transfer.fromPocket,
                to = transfer.toPlace to transfer.toPocket,
            )
            initialForm = start
            form = start
        }
    }

    val dirty: Boolean get() = form != initialForm

    val futureDate: Boolean get() = (form?.occurredAt ?: 0) > clock()

    val canSave: Boolean
        get() = movement()?.let { MovementValidator.validate(it, categories, clock()).isEmpty() } == true

    fun update(change: CargaForm.() -> CargaForm) {
        form = form?.change()
    }

    fun selectType(type: MovementType) {
        if (type == form?.type) return
        if (type == MovementType.PROPIO) {
            update { copy(type = type) }
            return
        }
        val suggestion = EntryDefaults.forType(type, movements)
        update {
            copy(
                type = type,
                place = suggestion.place,
                pocket = Pocket.DISPONIBLE,
                method = suggestion.method,
                categoryId = suggestion.categoryId,
            )
        }
    }

    fun selectPlace(place: Place) {
        if (place == form?.place) return
        update { copy(place = place, method = EntryDefaults.method(place, movements)) }
    }

    /** Las que se pueden elegir al cargar: sin "Ajuste" y con "Otros" al final. */
    fun categoriesFor(type: MovementType): List<Category> = categories
        .filter { it.kind.name == type.name && !SystemCategories.isAdjustment(it.id) }
        .sortedBy { it.id == SystemCategories.EXPENSE_OTHERS || it.id == SystemCategories.INCOME_OTHERS }

    fun save(confirmed: Boolean = false) {
        val movement = movement() ?: return
        if (saving || !canSave) return
        saving = true
        warning = null
        viewModelScope.launch {
            val pending = if (confirmed) null else warningFor(movement)
            if (pending != null) {
                warning = pending
                saving = false
            } else {
                saved = repository.addMovement(movement)
            }
        }
    }

    fun dismissWarning() {
        warning = null
    }

    private suspend fun warningFor(movement: Movement): SaveWarning? {
        val fromSavings = movement.type == MovementType.GASTO && movement.fromPocket == Pocket.AHORRO
        val negative = negativeBalanceAfter(movement)
        return if (fromSavings || negative != null) SaveWarning(fromSavings, negative) else null
    }

    private suspend fun negativeBalanceAfter(movement: Movement): NegativeBalance? {
        val account = movement.origin ?: return null
        val balances = BalanceCalculator.calculate(
            repository.initialBalances.first(),
            repository.movements.first() + movement,
        )
        val balance = balances.of(account.place, account.pocket, account.currency)
        return if (balance < 0) NegativeBalance(account, balance) else null
    }

    private fun movement(): Movement? {
        val form = form ?: return null
        val amount = Money.parse(form.amount) ?: return null
        val expense = form.type == MovementType.GASTO
        val movement = Movement(
            type = form.type,
            amountMinor = amount,
            currency = form.currency,
            occurredAt = form.occurredAt,
            fromPlace = form.place.takeIf { expense },
            fromPocket = form.pocket.takeIf { expense },
            toPlace = form.place.takeUnless { expense },
            toPocket = Pocket.DISPONIBLE.takeUnless { expense },
            method = form.method,
            categoryId = form.categoryId,
            counterparty = form.counterparty.trim().ifEmpty { null },
            note = form.note.trim().ifEmpty { null },
        )
        if (form.type != MovementType.PROPIO) return movement
        val cash = Place.EFECTIVO == form.from.first || Place.EFECTIVO == form.to.first
        return movement.copy(
            fromPlace = form.from.first,
            fromPocket = form.from.second,
            toPlace = form.to.first,
            toPocket = form.to.second,
            method = if (cash) Method.EFECTIVO else Method.TRANSFERENCIA,
            categoryId = null,
            counterparty = null,
        )
    }
}
