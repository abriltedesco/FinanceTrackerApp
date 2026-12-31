package com.financetracker.ui.ajustes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.financetracker.R
import com.financetracker.domain.Currency
import com.financetracker.domain.GoalType
import com.financetracker.ui.LocalAvisos
import com.financetracker.ui.componentes.BotonPrincipal
import com.financetracker.ui.componentes.CampoMonto
import com.financetracker.ui.componentes.DialogoDescartar
import com.financetracker.ui.componentes.Encabezado
import com.financetracker.ui.componentes.ListaDesplegable

@Composable
fun MetaAhorroScreen(viewModel: MetaAhorroViewModel, onClose: () -> Unit) {
    var discarding by rememberSaveable { mutableStateOf(false) }
    val avisos = LocalAvisos.current
    val saved = stringResource(R.string.aviso_meta_guardada)
    val removed = stringResource(R.string.aviso_meta_quitada)
    val form = viewModel.form ?: return

    fun close() {
        if (viewModel.dirty) discarding = true else onClose()
    }

    fun done(message: String) {
        onClose()
        avisos.cambio(message)
    }

    BackHandler(onBack = ::close)

    Column(Modifier.fillMaxSize()) {
        Encabezado(R.string.meta_de_ahorro, ::close)
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.meta_explicacion), color = MaterialTheme.colorScheme.onSurfaceVariant)
            val types = mapOf(
                GoalType.MONTO to stringResource(R.string.monto_fijo),
                GoalType.PORCENTAJE to stringResource(R.string.porcentaje_sueldo),
            )
            ListaDesplegable(
                options = types.keys.toList(),
                selected = form.type,
                label = { types[it].orEmpty() },
                onSelect = { viewModel.update { copy(type = it) } },
            )
            if (form.type == GoalType.MONTO) {
                CampoMonto(
                    value = form.amount,
                    onValueChange = { viewModel.update { copy(amount = it) } },
                    currency = Currency.ARS,
                )
            } else {
                OutlinedTextField(
                    value = form.percent,
                    onValueChange = { text ->
                        viewModel.update { copy(percent = text.filter(Char::isDigit).take(3)) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.porcentaje)) },
                    suffix = { Text("%") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
            val entered = if (form.type == GoalType.MONTO) form.amount else form.percent
            if (entered.isNotEmpty() && !form.canSave) {
                Text(
                    stringResource(
                        when {
                            form.type == GoalType.PORCENTAJE -> R.string.error_porcentaje
                            form.value == null -> R.string.error_formato
                            else -> R.string.error_cero
                        },
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            if (viewModel.hasGoal) {
                TextButton(onClick = { viewModel.remove { done(removed) } }) {
                    Text(stringResource(R.string.quitar_meta), color = MaterialTheme.colorScheme.error)
                }
            }
        }
        BotonPrincipal(
            stringResource(R.string.guardar),
            // Sin cambios no se reescribe la meta.
            onClick = { if (viewModel.dirty) viewModel.save { done(saved) } else onClose() },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            enabled = form.canSave,
        )
    }

    if (discarding) {
        DialogoDescartar(
            onDiscard = {
                discarding = false
                onClose()
            },
            onKeep = { discarding = false },
        )
    }
}
