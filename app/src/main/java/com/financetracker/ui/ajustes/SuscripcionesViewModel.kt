package com.financetracker.ui.ajustes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financetracker.data.FinanceRepository
import com.financetracker.domain.Category
import com.financetracker.domain.Currency
import com.financetracker.domain.Due
import com.financetracker.domain.DueDates
import com.financetracker.domain.DueResolution
import com.financetracker.domain.Frequency
import com.financetracker.domain.Method
import com.financetracker.domain.Money
import com.financetracker.domain.Place
import com.financetracker.domain.Subscription
import com.financetracker.domain.SystemCategories
import java.time.LocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SubscriptionsData(
    val subscriptions: List<Subscription>,
    val resolutions: List<DueResolution>,
    val categories: List<Category>,
)

data class SubscriptionForm(
    val id: String = "",
    val name: String = "",
    val amount: String = "",
    val currency: Currency = Currency.ARS,
    val frequency: Frequency = Frequency.MENSUAL,
    val dueDay: Int,
    val dueMonth: Int,
    val categoryId: String = SystemCategories.EXPENSE_OTHERS,
    val place: Place = Place.EFECTIVO,
    val method: Method = Method.EFECTIVO,
) {
    val canSave get() = name.isNotBlank() && Money.parse(amount)?.let(Money::isValidMovementAmount) == true
}

class SuscripcionesViewModel(private val repository: FinanceRepository) : ViewModel() {
    val data = combine(
        repository.subscriptions,
        repository.resolutions,
        repository.categories,
        ::SubscriptionsData,
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** La suscripción que se está creando o editando; `null` muestra la lista. */
    var form by mutableStateOf<SubscriptionForm?>(null)
        private set
    private var initialForm: SubscriptionForm? = null
    private var saving = false

    /** Cambiar la frecuencia descartaría pendientes atrasados. */
    var confirmingDiscard by mutableStateOf(false)
        private set

    val dirty: Boolean get() = form != initialForm

    fun create() {
        val today = LocalDate.now()
        open(SubscriptionForm(dueDay = today.dayOfMonth, dueMonth = today.monthValue))
    }

    fun edit(subscription: Subscription) = with(subscription) {
        open(
            SubscriptionForm(
                id, name, Money.toInput(amountMinor), currency, frequency, dueDay,
                dueMonth ?: LocalDate.now().monthValue, categoryId, place, method,
            ),
        )
    }

    private fun open(start: SubscriptionForm) {
        initialForm = start
        form = start
        saving = false
    }

    fun update(change: SubscriptionForm.() -> SubscriptionForm) {
        form = form?.change()
    }

    fun selectPlace(place: Place) {
        if (place == form?.place) return
        update { copy(place = place, method = if (place == Place.EFECTIVO) Method.EFECTIVO else Method.TRANSFERENCIA) }
    }

    fun close() {
        form = null
        confirmingDiscard = false
    }

    fun dismissDiscard() {
        confirmingDiscard = false
    }

    fun save(confirmed: Boolean = false, onDone: (Subscription) -> Unit) {
        val form = form ?: return
        val data = data.value ?: return
        val amount = Money.parse(form.amount) ?: return
        if (saving || !form.canSave) return
        val previous = data.subscriptions.find { it.id == form.id }
        if (!confirmed && previous != null && previous.frequency != form.frequency && overdue(previous)) {
            confirmingDiscard = true
            return
        }
        saving = true
        confirmingDiscard = false
        val subscription = Subscription(
            id = form.id,
            name = form.name,
            amountMinor = amount,
            currency = form.currency,
            frequency = form.frequency,
            dueDay = form.dueDay,
            dueMonth = form.dueMonth.takeIf { form.frequency == Frequency.ANUAL },
            categoryId = form.categoryId,
            place = form.place,
            method = form.method,
            startDate = previous?.startDate ?: LocalDate.now(),
        )
        viewModelScope.launch {
            val saved = repository.saveSubscription(subscription)
            close()
            onDone(saved)
        }
    }

    private fun overdue(subscription: Subscription): Boolean {
        val today = LocalDate.now()
        return DueDates.pending(listOf(subscription), data.value?.resolutions.orEmpty(), today)
            .any { it.date < today }
    }

    fun delete(onDone: (String) -> Unit) {
        val previous = data.value?.subscriptions?.find { it.id == form?.id } ?: return
        if (saving) return
        saving = true
        viewModelScope.launch {
            repository.deleteSubscription(previous.id)
            close()
            onDone(previous.name)
        }
    }

    fun reopen(due: Due, onDone: (String) -> Unit) {
        viewModelScope.launch {
            if (repository.reopenDue(due.subscription.id, due.period)) onDone(due.subscription.name)
        }
    }
}
