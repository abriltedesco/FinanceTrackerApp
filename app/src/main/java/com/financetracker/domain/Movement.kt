package com.financetracker.domain

data class Movement(
    val id: String = "",
    val type: MovementType,
    val amountMinor: Long,
    val currency: Currency,
    val occurredAt: Long,
    val fromPlace: Place? = null,
    val fromPocket: Pocket? = null,
    val toPlace: Place? = null,
    val toPocket: Pocket? = null,
    val method: Method,
    val categoryId: String? = null,
    val counterparty: String? = null,
    val note: String? = null,
    val loadMethod: LoadMethod = LoadMethod.MANUAL,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
) {
    val origin: Account?
        get() = if (fromPlace != null && fromPocket != null) Account(fromPlace, fromPocket, currency) else null

    val destination: Account?
        get() = if (toPlace != null && toPocket != null) Account(toPlace, toPocket, currency) else null
}
