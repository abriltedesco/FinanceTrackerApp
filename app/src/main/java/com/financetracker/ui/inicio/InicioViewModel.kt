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
import com.financetracker.domain.Movement
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class InicioData(val balances: Balances, val movements: List<Movement>)

class InicioViewModel(
    repository: FinanceRepository,
    private val preferences: PreferenciasInicio,
) : ViewModel() {
    val data = combine(repository.initialBalances, repository.movements) { initial, movements ->
        InicioData(BalanceCalculator.calculate(initial, movements), movements)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    var hidden by mutableStateOf(preferences.saldosOcultos)
        private set

    fun toggleHidden() {
        hidden = !hidden
        preferences.saldosOcultos = hidden
    }
}
