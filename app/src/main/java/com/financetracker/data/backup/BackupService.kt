package com.financetracker.data.backup

import com.financetracker.data.FinanceRepository
import com.financetracker.data.db.SeedCategories
import com.financetracker.domain.BackupData
import com.financetracker.domain.BackupMerge
import com.financetracker.domain.BalanceCalculator
import com.financetracker.domain.NegativeBalance

/** Los contadores son de movimientos; con [changed] falso no hay nada que deshacer. */
data class ImportResult(
    val added: Int,
    val updated: Int,
    val unchanged: Int,
    val negatives: List<NegativeBalance>,
    val changed: Boolean,
)

class BackupService(private val repository: FinanceRepository, private val clock: () -> Long) {
    private val predefined = SeedCategories.all.filterNot { it.system }.mapTo(HashSet()) { it.id }

    suspend fun export(): String = BackupFormat.write(repository.snapshot(), clock())

    /** Lanza [InvalidBackupException] sin modificar nada si el archivo no sirve. */
    suspend fun import(text: String): ImportResult = repository.replaceData { local ->
        val merged = BackupMerge.merge(local, BackupFormat.read(text, local.categories), predefined)
        fun balances(data: BackupData) = BalanceCalculator.calculate(data.initialBalances, data.movements)
        merged.data to ImportResult(
            merged.added,
            merged.updated,
            merged.unchanged,
            BalanceCalculator.newNegatives(balances(local), balances(merged.data)),
            changed = merged.data != local,
        )
    }
}
