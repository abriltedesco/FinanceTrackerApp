package com.financetracker.ui.ajustes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financetracker.data.FinanceRepository
import com.financetracker.domain.Account
import com.financetracker.domain.BalanceCalculator
import com.financetracker.domain.InitialBalance
import com.financetracker.domain.Money
import com.financetracker.domain.NegativeBalance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SaldosInicialesViewModel(private val repository: FinanceRepository) : ViewModel() {
    val amounts = mutableStateMapOf<Account, String>()

    /** `null` hasta leer los saldos guardados. */
    private var stored by mutableStateOf<Map<Account, Long>?>(null)
    var warning by mutableStateOf<List<NegativeBalance>?>(null)
        private set
    var saved by mutableStateOf(false)
        private set
    private var saving = false

    init {
        viewModelScope.launch {
            val current = repository.initialBalances.first().associate { it.account to it.amountMinor }
            current.forEach { (account, minor) -> if (minor != 0L) amounts[account] = Money.toInput(minor) }
            stored = current
        }
    }

    val loaded: Boolean get() = stored != null

    val dirty: Boolean get() = changes().isNotEmpty()

    /** Un campo vacío vale cero. */
    private fun changes(): Map<Account, Long> {
        val before = stored ?: return emptyMap()
        return Account.all
            .associateWith { Money.parse(amounts[it].orEmpty()) ?: 0 }
            .filter { (account, minor) -> minor != (before[account] ?: 0) }
    }

    fun save(confirmed: Boolean = false) {
        val changes = changes()
        if (saving || changes.isEmpty()) return
        saving = true
        warning = null
        viewModelScope.launch {
            val negatives = if (confirmed) emptyList() else negativesWith(changes)
            if (negatives.isNotEmpty()) {
                warning = negatives
                saving = false
            } else {
                repository.saveInitialBalances(changes)
                saved = true
            }
        }
    }

    fun dismissWarning() {
        warning = null
    }

    private suspend fun negativesWith(changes: Map<Account, Long>): List<NegativeBalance> {
        val initial = repository.initialBalances.first()
        val movements = repository.movements.first()
        val updated = initial.map {
            InitialBalance(it.place, it.pocket, it.currency, changes[it.account] ?: it.amountMinor)
        }
        return BalanceCalculator.newNegatives(
            BalanceCalculator.calculate(initial, movements),
            BalanceCalculator.calculate(updated, movements),
        )
    }
}
