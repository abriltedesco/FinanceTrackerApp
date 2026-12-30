package com.financetracker.ui.historial

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financetracker.data.FinanceRepository
import com.financetracker.domain.Category
import com.financetracker.domain.HistoryFilter
import com.financetracker.domain.Movement
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HistorialData(val movements: List<Movement>, val categories: List<Category>)

class HistorialViewModel(repository: FinanceRepository) : ViewModel() {
    val data = combine(repository.movements, repository.categories, ::HistorialData)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    var filter by mutableStateOf(HistoryFilter())
}
