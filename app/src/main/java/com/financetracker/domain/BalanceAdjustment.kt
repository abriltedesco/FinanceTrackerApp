package com.financetracker.domain

/** "Corrección de saldo" de data-model.md. */
object BalanceAdjustment {
    /** El ingreso o gasto que lleva [calculated] a [real], o `null` si ya coinciden. */
    fun movement(
        account: Account,
        real: Long,
        calculated: Long,
        mercadoPagoMethod: Method,
        now: Long,
    ): Movement? {
        require(real >= 0)
        val difference = real - calculated
        if (difference == 0L) return null
        val income = difference > 0
        return Movement(
            type = if (income) MovementType.INGRESO else MovementType.GASTO,
            amountMinor = if (income) difference else -difference,
            currency = account.currency,
            occurredAt = now,
            fromPlace = account.place.takeUnless { income },
            fromPocket = account.pocket.takeUnless { income },
            toPlace = account.place.takeIf { income },
            toPocket = account.pocket.takeIf { income },
            method = if (account.place == Place.EFECTIVO) Method.EFECTIVO else mercadoPagoMethod,
            categoryId = if (income) SystemCategories.INCOME_ADJUSTMENT else SystemCategories.EXPENSE_ADJUSTMENT,
        )
    }
}
