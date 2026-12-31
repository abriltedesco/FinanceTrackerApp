package com.financetracker.ui.inicio

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financetracker.data.FinanceRepository
import com.financetracker.data.PreferenciasInicio
import com.financetracker.domain.BalanceCalculator
import com.financetracker.domain.Balances
import com.financetracker.domain.Category
import com.financetracker.domain.Due
import com.financetracker.domain.DueResolution
import com.financetracker.domain.InitialBalance
import com.financetracker.domain.Money
import com.financetracker.domain.Movement
import com.financetracker.domain.NegativeBalance
import com.financetracker.domain.SavingsGoal
import com.financetracker.domain.Subscription
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class InicioData(
    val balances: Balances,
    val initial: List<InitialBalance>,
    val movements: List<Movement>,
    val categories: Map<String, Category>,
    val subscriptions: List<Subscription>,
    val resolutions: List<DueResolution>,
    val goals: List<SavingsGoal> = emptyList(),
)

/** El vencimiento que se está por confirmar, con el monto y la fecha que se pueden cambiar. */
data class Confirmation(
    val due: Due,
    val amount: String,
    val occurredAt: Long,
    private val initialAmount: String = amount,
    private val initialOccurredAt: Long = occurredAt,
) {
    val dirty get() = amount != initialAmount || occurredAt != initialOccurredAt
    val canConfirm get() = Money.parse(amount)?.let(Money::isValidMovementAmount) == true
}

class InicioViewModel(
    private val repository: FinanceRepository,
    private val preferences: PreferenciasInicio,
) : ViewModel() {
    val data = combine(
        repository.initialBalances,
        repository.movements,
        repository.categories,
        repository.subscriptions,
        repository.resolutions,
    ) { initial, movements, categories, subscriptions, resolutions ->
        val balances = BalanceCalculator.calculate(initial, movements)
        InicioData(balances, initial, movements, categories.associateBy { it.id }, subscriptions, resolutions)
    }.combine(repository.goals) { data, goals -> data.copy(goals = goals) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    var confirmation by mutableStateOf<Confirmation?>(null)
        private set

    /** Los saldos que quedarían en negativo al confirmar. */
    var negatives by mutableStateOf<List<NegativeBalance>?>(null)
        private set

    fun startConfirm(due: Due) {
        // La fecha sugerida es la del vencimiento; la hora, la actual.
        val moment = due.date.atTime(LocalTime.now()).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        confirmation = Confirmation(due, Money.toInput(due.subscription.amountMinor), moment)
        negatives = null
    }

    fun setAmount(amount: String) {
        confirmation = confirmation?.copy(amount = amount)
    }

    fun setDate(occurredAt: Long) {
        confirmation = confirmation?.copy(occurredAt = occurredAt)
    }

    fun cancelConfirm() {
        confirmation = null
        negatives = null
    }

    fun dismissNegatives() {
        negatives = null
    }

    fun confirm(confirmedNegative: Boolean, onDone: (Movement) -> Unit) {
        val pending = confirmation ?: return
        val data = data.value ?: return
        val amount = Money.parse(pending.amount)?.takeIf(Money::isValidMovementAmount) ?: return
        if (pending.occurredAt > System.currentTimeMillis()) return
        val (subscription, period) = pending.due
        if (!confirmedNegative) {
            val movement = subscription.expense(period, amount, pending.occurredAt)
            val after = BalanceCalculator.calculate(data.initial, data.movements + movement)
            val found = BalanceCalculator.newNegatives(data.balances, after)
            if (found.isNotEmpty()) {
                negatives = found
                return
            }
        }
        cancelConfirm()
        viewModelScope.launch {
            repository.confirmDue(subscription.id, period, amount, pending.occurredAt)?.let(onDone)
        }
    }

    fun skip(due: Due, onDone: (String) -> Unit) {
        viewModelScope.launch {
            if (repository.skipDue(due.subscription.id, due.period)) onDone(due.subscription.name)
        }
    }

    var hidden by mutableStateOf(preferences.saldosOcultos)
        private set

    var layout by mutableStateOf(preferences.widgets)
        private set

    /** El mes elegido para los widgets; `null` es el actual. */
    var selectedMonth by mutableStateOf<YearMonth?>(null)

    /** Relee lo que se cambia desde "Personalizar Inicio". */
    fun reloadLayout() {
        layout = preferences.widgets
    }

    fun toggleHidden() {
        hidden = !hidden
        preferences.saldosOcultos = hidden
    }
}
