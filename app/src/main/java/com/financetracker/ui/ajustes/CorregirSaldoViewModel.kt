package com.financetracker.ui.ajustes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financetracker.data.FinanceRepository
import com.financetracker.domain.Account
import com.financetracker.domain.BalanceAdjustment
import com.financetracker.domain.BalanceCalculator
import com.financetracker.domain.Currency
import com.financetracker.domain.Method
import com.financetracker.domain.Money
import com.financetracker.domain.Movement
import com.financetracker.domain.Place
import com.financetracker.domain.Pocket
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CorregirSaldoViewModel(
    private val repository: FinanceRepository,
    currency: Currency,
    private val clock: () -> Long = System::currentTimeMillis,
) : ViewModel() {
    val balances = combine(repository.initialBalances, repository.movements, BalanceCalculator::calculate)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    var account by mutableStateOf(Account(Place.EFECTIVO, Pocket.DISPONIBLE, currency))
    var amount by mutableStateOf("")
    var method by mutableStateOf(Method.TRANSFERENCIA)

    /** La corrección que espera confirmación. */
    var confirming by mutableStateOf<Movement?>(null)
        private set
    var saved by mutableStateOf<Movement?>(null)
        private set
    private var saving = false

    val dirty: Boolean get() = amount.isNotEmpty()

    /** `null` sin un saldo real válido o si no hay diferencia. */
    fun adjustment(): Movement? {
        val calculated = balances.value?.of(account.place, account.pocket, account.currency) ?: return null
        val real = Money.parse(amount) ?: return null
        return BalanceAdjustment.movement(account, real, calculated, method, clock())
    }

    fun request() {
        confirming = adjustment()
    }

    fun dismiss() {
        confirming = null
    }

    fun confirm() {
        val movement = confirming ?: return
        if (saving) return
        saving = true
        confirming = null
        viewModelScope.launch { saved = repository.addMovement(movement) }
    }
}
