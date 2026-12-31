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
import com.financetracker.domain.InitialBalance
import com.financetracker.domain.Movement
import java.time.YearMonth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class InicioData(
    val balances: Balances,
    val initial: List<InitialBalance>,
    val movements: List<Movement>,
    val categories: Map<String, Category>,
)

class InicioViewModel(
    repository: FinanceRepository,
    private val preferences: PreferenciasInicio,
) : ViewModel() {
    val data = combine(
        repository.initialBalances,
        repository.movements,
        repository.categories,
    ) { initial, movements, categories ->
        val balances = BalanceCalculator.calculate(initial, movements)
        InicioData(balances, initial, movements, categories.associateBy { it.id })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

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
