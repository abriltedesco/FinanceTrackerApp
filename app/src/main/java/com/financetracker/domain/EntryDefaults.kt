package com.financetracker.domain

data class EntrySuggestion(val place: Place, val categoryId: String, val method: Method)

data class TransferSuggestion(
    val fromPlace: Place,
    val fromPocket: Pocket,
    val toPlace: Place,
    val toPocket: Pocket,
)

/** "Valores sugeridos al cargar" de data-model.md. */
object EntryDefaults {
    /** Para un ingreso o un gasto. */
    fun forType(type: MovementType, movements: List<Movement>): EntrySuggestion {
        require(type != MovementType.PROPIO)
        val last = movements
            .filter { it.type == type && !SystemCategories.isAdjustment(it.categoryId) }
            .maxByOrNull { it.createdAt }
        val place = (if (type == MovementType.GASTO) last?.fromPlace else last?.toPlace) ?: Place.EFECTIVO
        val others = if (type == MovementType.GASTO) {
            SystemCategories.EXPENSE_OTHERS
        } else {
            SystemCategories.INCOME_OTHERS
        }
        return EntrySuggestion(place, last?.categoryId ?: others, method(place, movements))
    }

    fun method(place: Place, movements: List<Movement>): Method = when (place) {
        Place.EFECTIVO -> Method.EFECTIVO
        // En un movimiento propio el medio es automático, así que no dice qué prefiere la persona.
        Place.MERCADO_PAGO -> movements
            .filter { it.type != MovementType.PROPIO && (it.fromPlace ?: it.toPlace) == place }
            .maxByOrNull { it.createdAt }
            ?.method
            ?: Method.TRANSFERENCIA
    }

    fun transfer(movements: List<Movement>): TransferSuggestion {
        val last = movements.filter { it.type == MovementType.PROPIO }.maxByOrNull { it.createdAt }
        return TransferSuggestion(
            last?.fromPlace ?: Place.EFECTIVO,
            last?.fromPocket ?: Pocket.DISPONIBLE,
            last?.toPlace ?: Place.MERCADO_PAGO,
            last?.toPocket ?: Pocket.DISPONIBLE,
        )
    }
}
