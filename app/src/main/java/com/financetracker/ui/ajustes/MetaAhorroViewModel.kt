package com.financetracker.ui.ajustes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financetracker.data.FinanceRepository
import com.financetracker.domain.GoalType
import com.financetracker.domain.Money
import com.financetracker.domain.SavingsGoal
import java.time.YearMonth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class GoalForm(
    val type: GoalType = GoalType.MONTO,
    val amount: String = "",
    val percent: String = "",
) {
    val value: Long?
        get() = if (type == GoalType.MONTO) Money.parse(amount) else percent.toLongOrNull()

    val canSave get() = value?.let { SavingsGoal.isValid(type, it) } == true
}

class MetaAhorroViewModel(private val repository: FinanceRepository) : ViewModel() {
    /** `null` mientras se lee la meta actual. */
    var form by mutableStateOf<GoalForm?>(null)
        private set
    private var initialForm: GoalForm? = null
    private var saving = false

    /** Hay una meta vigente que se puede quitar. */
    var hasGoal by mutableStateOf(false)
        private set

    val dirty: Boolean get() = form != initialForm

    init {
        viewModelScope.launch {
            val goal = SavingsGoal.of(repository.goals.first(), YearMonth.now())
            hasGoal = goal != null
            initialForm = when (goal?.type) {
                GoalType.MONTO -> GoalForm(amount = Money.toInput(goal.value))
                GoalType.PORCENTAJE -> GoalForm(GoalType.PORCENTAJE, percent = goal.value.toString())
                else -> GoalForm()
            }
            form = initialForm
        }
    }

    fun update(change: GoalForm.() -> GoalForm) {
        form = form?.change()
    }

    fun save(onDone: () -> Unit) {
        val form = form?.takeIf { it.canSave } ?: return
        write(form.type, form.value ?: return, onDone)
    }

    fun remove(onDone: () -> Unit) = write(GoalType.SIN_META, 0, onDone)

    private fun write(type: GoalType, value: Long, onDone: () -> Unit) {
        if (saving) return
        saving = true
        viewModelScope.launch {
            repository.saveGoal(type, value)
            onDone()
        }
    }
}
