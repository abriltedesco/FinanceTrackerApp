package com.financetracker.domain

enum class MovementError {
    AMOUNT,
    FUTURE_DATE,
    ORIGIN,
    DESTINATION,
    SAME_ORIGIN_AND_DESTINATION,
    METHOD,
    CATEGORY,
    COUNTERPARTY,
}

object MovementValidator {
    fun validate(movement: Movement, categories: List<Category>, now: Long): Set<MovementError> = buildSet {
        if (!Money.isValidMovementAmount(movement.amountMinor)) add(MovementError.AMOUNT)
        if (movement.occurredAt > now) add(MovementError.FUTURE_DATE)

        val originOk = if (movement.type == MovementType.INGRESO) {
            movement.fromPlace == null && movement.fromPocket == null
        } else {
            movement.origin != null
        }
        if (!originOk) add(MovementError.ORIGIN)

        val destinationOk = when (movement.type) {
            MovementType.GASTO -> movement.toPlace == null && movement.toPocket == null
            MovementType.INGRESO -> movement.destination != null &&
                (movement.toPocket == Pocket.DISPONIBLE || SystemCategories.isAdjustment(movement.categoryId))
            MovementType.PROPIO -> movement.destination != null
        }
        if (!destinationOk) add(MovementError.DESTINATION)

        if (movement.type == MovementType.PROPIO && movement.origin != null && movement.origin == movement.destination) {
            add(MovementError.SAME_ORIGIN_AND_DESTINATION)
        }

        if (!isMethodValid(movement)) add(MovementError.METHOD)

        val categoryOk = if (movement.type == MovementType.PROPIO) {
            movement.categoryId == null
        } else {
            categories.any { it.id == movement.categoryId && it.kind.name == movement.type.name }
        }
        if (!categoryOk) add(MovementError.CATEGORY)

        if (movement.type == MovementType.PROPIO && movement.counterparty != null) add(MovementError.COUNTERPARTY)
    }

    // Si falta un lugar obligatorio ya se informa el origen o el destino, no el medio.
    private fun isMethodValid(movement: Movement): Boolean {
        val places = when (movement.type) {
            MovementType.INGRESO -> listOf(movement.toPlace)
            MovementType.GASTO -> listOf(movement.fromPlace)
            MovementType.PROPIO -> listOf(movement.fromPlace, movement.toPlace)
        }
        return when {
            null in places -> true
            Place.EFECTIVO in places -> movement.method == Method.EFECTIVO
            movement.type == MovementType.PROPIO -> movement.method == Method.TRANSFERENCIA
            else -> movement.method != Method.EFECTIVO
        }
    }
}
