package com.financetracker.ui.carga

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financetracker.data.FinanceRepository
import com.financetracker.domain.BalanceCalculator
import com.financetracker.domain.Category
import com.financetracker.domain.CategoryKind
import com.financetracker.domain.Currency
import com.financetracker.domain.EntryDefaults
import com.financetracker.domain.Method
import com.financetracker.domain.Money
import com.financetracker.domain.Movement
import com.financetracker.domain.MovementType
import com.financetracker.domain.MovementValidator
import com.financetracker.domain.NegativeBalance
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

/** Lo que hay que confirmar antes de guardar. */
data class SaveWarning(val fromSavings: Boolean, val negatives: List<NegativeBalance>)

/** La confirmación de "Eliminar", con los saldos que quedarían en negativo. */
data class DeleteRequest(val negatives: List<NegativeBalance>)

/** Con [movementId] se edita ese movimiento; sin él se carga uno nuevo. */
class CargaViewModel(
    private val repository: FinanceRepository,
    private val movementId: String? = null,
    private val clock: () -> Long = System::currentTimeMillis,
) : ViewModel() {
    val editing = movementId != null
    /** `null` hasta que se leen los datos con los que se sugieren los valores. */
    var form by mutableStateOf<CargaForm?>(null)
        private set
    var categories by mutableStateOf(emptyList<Category>())
        private set
    var warning by mutableStateOf<SaveWarning?>(null)
        private set
    var saved by mutableStateOf<Movement?>(null)
        private set
    var deleteRequest by mutableStateOf<DeleteRequest?>(null)
        private set
    var deleted by mutableStateOf<Movement?>(null)
        private set

    /** El movimiento a editar ya no existe. */
    var missing by mutableStateOf(false)
        private set

    private var initialForm: CargaForm? = null
    private var original: Movement? = null
    private var movements = emptyList<Movement>()
    private var saving = false

    init {
        viewModelScope.launch {
            movements = repository.movements.first()
            categories = repository.categories.first()
            original = movements.firstOrNull { it.id == movementId }
            if (editing && original == null) {
                missing = true
                return@launch
            }
            val start = original?.let(::formFor) ?: newForm()
            initialForm = start
            form = start
            // Las categorías pueden cambiar mientras se carga ("Nueva categoría" y "Deshacer").
            repository.categories.collect { list ->
                categories = list
                form?.let { current ->
                    if (list.none { it.id == current.categoryId }) {
                        val others = if (current.type == MovementType.INGRESO) {
                            SystemCategories.INCOME_OTHERS
                        } else {
                            SystemCategories.EXPENSE_OTHERS
                        }
                        form = current.copy(categoryId = others)
                    }
                }
            }
        }
    }

    fun createCategory(name: String, icon: String, color: String, onDone: (Category) -> Unit) {
        val kind = if (form?.type == MovementType.INGRESO) CategoryKind.INGRESO else CategoryKind.GASTO
        viewModelScope.launch {
            val created = repository.addCategory(name, kind, icon, color)
            categories = repository.categories.first()
            update { copy(categoryId = created.id) }
            onDone(created)
        }
    }

    private fun newForm(): CargaForm {
        val type = MovementType.GASTO
        val suggestion = EntryDefaults.forType(type, movements)
        val transfer = EntryDefaults.transfer(movements)
        return CargaForm(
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
    }

    private fun formFor(movement: Movement): CargaForm {
        val base = newForm().copy(
            type = movement.type,
            amount = Money.toInput(movement.amountMinor),
            currency = movement.currency,
            occurredAt = movement.occurredAt,
            counterparty = movement.counterparty.orEmpty(),
            note = movement.note.orEmpty(),
        )
        if (movement.type == MovementType.PROPIO) {
            return base.copy(
                from = movement.fromPlace!! to movement.fromPocket!!,
                to = movement.toPlace!! to movement.toPocket!!,
            )
        }
        val account = (movement.origin ?: movement.destination)!!
        return base.copy(
            place = account.place,
            pocket = account.pocket,
            method = movement.method,
            categoryId = movement.categoryId!!,
        )
    }

    private val editingAdjustment get() = SystemCategories.isAdjustment(original?.categoryId)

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
        val initial = initialForm
        if (editing && initial?.type == type) {
            // Volver al tipo original recupera lo que tenía el movimiento.
            update {
                copy(
                    type = type,
                    place = initial.place,
                    pocket = initial.pocket,
                    method = initial.method,
                    categoryId = initial.categoryId,
                )
            }
            return
        }
        if (editingAdjustment) {
            val adjustment = if (type == MovementType.INGRESO) {
                SystemCategories.INCOME_ADJUSTMENT
            } else {
                SystemCategories.EXPENSE_ADJUSTMENT
            }
            update { copy(type = type, categoryId = adjustment) }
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

    /** "Ajuste" solo se ofrece al editar un ajuste; "Otros" va al final. */
    fun categoriesFor(type: MovementType): List<Category> = categories
        .filter { it.kind.name == type.name && (editingAdjustment || !SystemCategories.isAdjustment(it.id)) }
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
                val previous = original
                saved = if (previous == null) {
                    repository.addMovement(movement)
                } else {
                    repository.updateMovement(movement.copy(id = previous.id))
                }
            }
        }
    }

    fun dismissWarning() {
        warning = null
    }

    fun requestDelete() {
        val previous = original ?: return
        viewModelScope.launch {
            deleteRequest = DeleteRequest(negativesAfter { list -> list.filterNot { it.id == previous.id } })
        }
    }

    fun dismissDelete() {
        deleteRequest = null
    }

    fun delete() {
        val previous = original ?: return
        if (saving) return
        saving = true
        deleteRequest = null
        viewModelScope.launch {
            repository.deleteMovement(previous.id)
            deleted = previous
        }
    }

    private suspend fun warningFor(movement: Movement): SaveWarning? {
        val fromSavings = movement.type == MovementType.GASTO && movement.fromPocket == Pocket.AHORRO
        // Al editar, el movimiento anterior se reemplaza: su efecto no cuenta.
        val negatives = negativesAfter { list -> list.filterNot { it.id == original?.id } + movement }
        return if (fromSavings || negatives.isNotEmpty()) SaveWarning(fromSavings, negatives) else null
    }

    private suspend fun negativesAfter(change: (List<Movement>) -> List<Movement>): List<NegativeBalance> {
        val initial = repository.initialBalances.first()
        val current = repository.movements.first()
        return BalanceCalculator.newNegatives(
            BalanceCalculator.calculate(initial, current),
            BalanceCalculator.calculate(initial, change(current)),
        )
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
            // Solo un ajuste puede entrar al ahorro.
            toPocket = if (expense) {
                null
            } else if (SystemCategories.isAdjustment(form.categoryId)) {
                form.pocket
            } else {
                Pocket.DISPONIBLE
            },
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
