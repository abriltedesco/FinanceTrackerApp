package com.financetracker.ui.primeruso

import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financetracker.data.FinanceRepository
import com.financetracker.domain.Account
import com.financetracker.domain.Money
import kotlinx.coroutines.launch

class PrimerUsoViewModel(private val repository: FinanceRepository) : ViewModel() {
    val amounts = mutableStateMapOf<Account, String>()
    private var saving = false

    val dirty: Boolean get() = amounts.values.any { it.isNotEmpty() }

    fun start() {
        if (saving) return
        saving = true
        // Las cuentas vacías no se mandan: quedan en cero y sin fecha de carga.
        val loaded = amounts.mapNotNull { (account, text) -> Money.parse(text)?.let { account to it } }
        viewModelScope.launch { repository.saveInitialBalances(loaded.toMap()) }
    }
}
