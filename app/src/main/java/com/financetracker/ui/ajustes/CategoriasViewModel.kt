package com.financetracker.ui.ajustes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financetracker.data.FinanceRepository
import com.financetracker.domain.Category
import com.financetracker.domain.CategoryKind
import com.financetracker.domain.SystemCategories
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CategoriasViewModel(private val repository: FinanceRepository) : ViewModel() {
    /** "Ajuste" no se administra: solo la usa la corrección de saldos. */
    val categories = repository.categories
        .map { list -> list.filterNot { SystemCategories.isAdjustment(it.id) }.sortedBy { it.system } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun create(name: String, kind: CategoryKind, icon: String, color: String, onDone: (Category) -> Unit) {
        viewModelScope.launch { onDone(repository.addCategory(name, kind, icon, color)) }
    }

    fun update(id: String, name: String, icon: String, color: String, onDone: (Category) -> Unit) {
        viewModelScope.launch { onDone(repository.updateCategory(id, name, icon, color)) }
    }

    fun delete(category: Category, onDone: (Category) -> Unit) {
        viewModelScope.launch {
            repository.deleteCategory(category.id)
            onDone(category)
        }
    }
}
