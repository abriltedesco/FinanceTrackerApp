package com.financetracker.domain

fun income(
    amount: Long,
    place: Place = Place.EFECTIVO,
    currency: Currency = Currency.ARS,
    categoryId: String = SystemCategories.INCOME_OTHERS,
) = Movement(
    type = MovementType.INGRESO,
    amountMinor = amount,
    currency = currency,
    occurredAt = 1_000,
    toPlace = place,
    toPocket = Pocket.DISPONIBLE,
    method = if (place == Place.EFECTIVO) Method.EFECTIVO else Method.TRANSFERENCIA,
    categoryId = categoryId,
)

fun expense(
    amount: Long,
    place: Place = Place.EFECTIVO,
    pocket: Pocket = Pocket.DISPONIBLE,
    currency: Currency = Currency.ARS,
) = Movement(
    type = MovementType.GASTO,
    amountMinor = amount,
    currency = currency,
    occurredAt = 1_000,
    fromPlace = place,
    fromPocket = pocket,
    method = if (place == Place.EFECTIVO) Method.EFECTIVO else Method.TRANSFERENCIA,
    categoryId = SystemCategories.EXPENSE_OTHERS,
)

fun transfer(
    amount: Long,
    fromPlace: Place,
    fromPocket: Pocket,
    toPlace: Place,
    toPocket: Pocket,
    currency: Currency = Currency.ARS,
) = Movement(
    type = MovementType.PROPIO,
    amountMinor = amount,
    currency = currency,
    occurredAt = 1_000,
    fromPlace = fromPlace,
    fromPocket = fromPocket,
    toPlace = toPlace,
    toPocket = toPocket,
    method = if (fromPlace == Place.EFECTIVO || toPlace == Place.EFECTIVO) Method.EFECTIVO else Method.TRANSFERENCIA,
)
