package com.financetracker.domain

/** Cada combinación que tiene un saldo propio. */
data class Account(val place: Place, val pocket: Pocket, val currency: Currency) {
    companion object {
        val all: List<Account> = Place.entries.flatMap { place ->
            Pocket.entries.flatMap { pocket ->
                Currency.entries.map { currency -> Account(place, pocket, currency) }
            }
        }
    }
}

data class InitialBalance(
    val place: Place,
    val pocket: Pocket,
    val currency: Currency,
    val amountMinor: Long,
    val updatedAt: Long = 0,
) {
    val account: Account get() = Account(place, pocket, currency)
}
