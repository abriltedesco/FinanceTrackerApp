package com.financetracker.domain

data class Balances(private val byAccount: Map<Account, Long>) {
    fun of(place: Place, pocket: Pocket, currency: Currency): Long =
        byAccount[Account(place, pocket, currency)] ?: 0

    fun available(currency: Currency) = sum(Pocket.DISPONIBLE, currency)

    fun savings(currency: Currency) = sum(Pocket.AHORRO, currency)

    fun total(currency: Currency) = available(currency) + savings(currency)

    private fun sum(pocket: Pocket, currency: Currency) = Place.entries.sumOf { of(it, pocket, currency) }
}

data class NegativeBalance(val account: Account, val balance: Long)

object BalanceCalculator {
    /** Los saldos que un cambio deja en negativo o hunde todavía más. */
    fun newNegatives(before: Balances, after: Balances): List<NegativeBalance> = Account.all.mapNotNull {
        val balance = after.of(it.place, it.pocket, it.currency)
        NegativeBalance(it, balance).takeIf { _ ->
            balance < 0 && balance < before.of(it.place, it.pocket, it.currency)
        }
    }

    fun calculate(initial: List<InitialBalance>, movements: List<Movement>): Balances {
        val totals = mutableMapOf<Account, Long>()
        fun add(account: Account?, amount: Long) {
            if (account != null) totals[account] = (totals[account] ?: 0) + amount
        }

        initial.forEach { add(it.account, it.amountMinor) }
        movements.forEach {
            add(it.destination, it.amountMinor)
            add(it.origin, -it.amountMinor)
        }
        return Balances(totals)
    }
}
