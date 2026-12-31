package com.financetracker.ui

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Aviso común que aparece después de cada cambio, con "Deshacer" durante 10 segundos. */
class Avisos(
    private val host: SnackbarHostState,
    private val scope: CoroutineScope,
    private val actionLabel: String,
    private val undo: suspend () -> Unit,
) {
    fun cambio(message: String) {
        scope.launch {
            host.currentSnackbarData?.dismiss()
            val result = host.showSnackbar(message, actionLabel, duration = SnackbarDuration.Long)
            if (result == SnackbarResult.ActionPerformed) undo()
        }
    }

    /** Un aviso que no tiene nada para deshacer. */
    fun informar(message: String) {
        scope.launch {
            host.currentSnackbarData?.dismiss()
            host.showSnackbar(message, duration = SnackbarDuration.Long)
        }
    }
}

val LocalAvisos = staticCompositionLocalOf<Avisos> { error("Falta AppNavigation") }
