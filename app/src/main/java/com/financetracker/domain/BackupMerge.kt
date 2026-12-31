package com.financetracker.domain

/** Todo lo que se exporta. */
data class BackupData(
    val categories: List<Category> = emptyList(),
    val initialBalances: List<InitialBalance> = emptyList(),
    val movements: List<Movement> = emptyList(),
    val subscriptions: List<Subscription> = emptyList(),
    val resolutions: List<DueResolution> = emptyList(),
    val goals: List<SavingsGoal> = emptyList(),
)

/** [data] es cómo quedan los datos; los contadores son de movimientos. */
data class MergeResult(val data: BackupData, val added: Int, val updated: Int, val unchanged: Int)

object BackupMerge {
    /**
     * Combina [incoming] con [local] sin duplicar. [predefined] son las categorías que vienen con la
     * app y se pueden eliminar.
     */
    fun merge(local: BackupData, incoming: BackupData, predefined: Set<String>): MergeResult {
        val (categories, replaced) = categories(local, incoming, predefined)
        val movements = incoming.movements.map { movement ->
            replaced[movement.categoryId]?.let { movement.copy(categoryId = it) } ?: movement
        }
        val subscriptions = incoming.subscriptions.map { subscription ->
            replaced[subscription.categoryId]?.let { subscription.copy(categoryId = it) } ?: subscription
        }

        val existing = local.movements.associateBy { it.id }
        val added = movements.count { it.id !in existing }
        val updated = movements.count { movement -> existing[movement.id]?.let { movement.updatedAt > it.updatedAt } == true }

        val balances = newest(local.initialBalances, incoming.initialBalances, { it.account }) { it.updatedAt }
            .associateBy { it.account }
        val data = BackupData(
            categories = categories,
            // Las ocho filas marcan que el primer uso ya se completó.
            initialBalances = Account.all.map {
                balances[it] ?: InitialBalance(it.place, it.pocket, it.currency, 0)
            },
            movements = newest(local.movements, movements, { it.id }) { it.updatedAt },
            subscriptions = newest(local.subscriptions, subscriptions, { it.id }) { it.updatedAt },
            resolutions = newest(local.resolutions, incoming.resolutions, { it.subscriptionId to it.period }) {
                it.updatedAt
            },
            goals = newest(local.goals, incoming.goals, { it.month }) { it.updatedAt },
        )
        return MergeResult(data, added, updated, movements.size - added - updated)
    }

    /** Las categorías resultantes y, para las del archivo que se unieron a otra, por cuál se reemplazan. */
    private fun categories(
        local: BackupData,
        incoming: BackupData,
        predefined: Set<String>,
    ): Pair<List<Category>, Map<String?, String>> {
        val inFile = incoming.categories.associateBy { it.id }
        val removable = if (local.movements.isEmpty()) {
            val used = (local.subscriptions + incoming.subscriptions).map { it.categoryId } +
                incoming.movements.map { it.categoryId }
            predefined - inFile.keys - used.filterNotNull().toSet()
        } else {
            emptySet()
        }

        val kept = local.categories.filterNot { it.id in removable }
        val localNames = kept.associate { it.id to it.name }
        val result = kept.map { old ->
            inFile[old.id]?.takeIf { it.updatedAt > old.updatedAt } ?: old
        }.toMutableList()
        // Los nombres repetidos se revisan con todos los renombres ya aplicados.
        while (true) {
            val index = result.indexOfFirst {
                it.name != localNames[it.id] && CategoryNames.error(it.name, it.kind, result, it.id) != null
            }
            if (index < 0) break
            result[index] = result[index].copy(name = localNames.getValue(result[index].id))
        }

        val replaced = mutableMapOf<String?, String>()
        val ids = result.mapTo(HashSet()) { it.id }
        incoming.categories.filterNot { it.id in ids }.forEach { category ->
            val sameName = result.firstOrNull {
                it.kind == category.kind && CategoryNames.error(category.name, category.kind, listOf(it)) != null
            }
            if (sameName == null) result.add(category) else replaced[category.id] = sameName.id
        }
        return result to replaced
    }

    /** Lo local, reemplazado por lo del archivo solo si es más reciente, más lo que no estaba. */
    private fun <T, K> newest(local: List<T>, incoming: List<T>, key: (T) -> K, updatedAt: (T) -> Long): List<T> {
        val result = local.associateByTo(LinkedHashMap(), key)
        incoming.forEach {
            val old = result[key(it)]
            if (old == null || updatedAt(it) > updatedAt(old)) result[key(it)] = it
        }
        return result.values.toList()
    }
}
