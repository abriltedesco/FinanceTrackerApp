package com.financetracker.domain

/** Ids fijos de las categorías que el código necesita reconocer. */
object SystemCategories {
    const val EXPENSE_OTHERS = "gasto-otros"
    const val EXPENSE_ADJUSTMENT = "gasto-ajuste"
    const val INCOME_OTHERS = "ingreso-otros"
    const val INCOME_SALARY = "ingreso-sueldo"
    const val INCOME_ADJUSTMENT = "ingreso-ajuste"

    /** Las que no se renombran ni eliminan. */
    val system = setOf(EXPENSE_OTHERS, EXPENSE_ADJUSTMENT, INCOME_OTHERS, INCOME_SALARY, INCOME_ADJUSTMENT)

    fun isAdjustment(categoryId: String?) =
        categoryId == EXPENSE_ADJUSTMENT || categoryId == INCOME_ADJUSTMENT
}
