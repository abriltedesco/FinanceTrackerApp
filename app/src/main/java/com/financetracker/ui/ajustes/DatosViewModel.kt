package com.financetracker.ui.ajustes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financetracker.data.backup.BackupError
import com.financetracker.data.backup.BackupService
import com.financetracker.data.backup.ImportResult
import com.financetracker.data.backup.InvalidBackupException
import java.io.InputStream
import java.io.OutputStream
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface AvisoDatos {
    data object Exportado : AvisoDatos
    data class Importado(val result: ImportResult) : AvisoDatos
}

enum class ErrorDatos { EXPORTAR, LEER, NO_ES_COPIA, VERSION, INVALIDO }

/** Exportación e importación, compartidas por Ajustes y el primer uso. */
class DatosViewModel(private val service: BackupService) : ViewModel() {
    var notice by mutableStateOf<AvisoDatos?>(null)
        private set
    var error by mutableStateOf<ErrorDatos?>(null)
        private set
    private var busy = false

    fun export(open: () -> OutputStream?) = run(ErrorDatos.EXPORTAR) {
        val text = service.export()
        withContext(Dispatchers.IO) { checkNotNull(open()).use { it.write(text.toByteArray()) } }
        AvisoDatos.Exportado
    }

    fun import(open: () -> InputStream?) = run(ErrorDatos.LEER) {
        val text = withContext(Dispatchers.IO) { checkNotNull(open()).bufferedReader().use { it.readText() } }
        AvisoDatos.Importado(service.import(text))
    }

    fun noticeShown() {
        notice = null
    }

    fun errorShown() {
        error = null
    }

    private fun run(failure: ErrorDatos, block: suspend () -> AvisoDatos) {
        if (busy) return
        busy = true
        viewModelScope.launch {
            try {
                notice = block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: InvalidBackupException) {
                error = when (e.error) {
                    BackupError.NOT_A_BACKUP -> ErrorDatos.NO_ES_COPIA
                    BackupError.UNKNOWN_VERSION -> ErrorDatos.VERSION
                    BackupError.INVALID -> ErrorDatos.INVALIDO
                }
            } catch (e: Exception) {
                error = failure
            } catch (e: OutOfMemoryError) {
                // Se eligió un archivo enorme, que no puede ser una exportación.
                error = ErrorDatos.NO_ES_COPIA
            } finally {
                busy = false
            }
        }
    }
}
