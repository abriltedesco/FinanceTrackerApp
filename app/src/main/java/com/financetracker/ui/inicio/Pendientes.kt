package com.financetracker.ui.inicio

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.financetracker.R
import com.financetracker.domain.Due
import com.financetracker.domain.Money
import com.financetracker.ui.LocalAvisos
import com.financetracker.ui.carga.SelectorFecha
import com.financetracker.ui.componentes.CampoMonto
import com.financetracker.ui.componentes.DialogoConfirmar
import com.financetracker.ui.componentes.DialogoDescartar
import com.financetracker.ui.componentes.Tarjeta
import com.financetracker.ui.componentes.textoFecha
import com.financetracker.ui.componentes.textosNegativos
import java.time.Instant
import java.time.ZoneId

/** Los vencimientos sin resolver, de las dos monedas. */
@Composable
fun Pendientes(viewModel: InicioViewModel, pending: List<Due>) {
    val avisos = LocalAvisos.current
    val confirmed = stringResource(R.string.aviso_confirmado)
    val skipped = stringResource(R.string.aviso_omitido)

    if (pending.isNotEmpty()) {
        Tarjeta {
            Text(stringResource(R.string.pendientes), style = MaterialTheme.typography.titleMedium)
            pending.forEach { due ->
                val subscription = due.subscription
                Column(Modifier.padding(top = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(subscription.name)
                            Text(
                                textoFecha(due.date),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            if (viewModel.hidden) {
                                "${Money.symbol(subscription.currency)} ••••"
                            } else {
                                Money.format(subscription.amountMinor, subscription.currency)
                            },
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp, Alignment.End)) {
                        TextButton(onClick = { viewModel.skip(due) { avisos.cambio(skipped.format(it)) } }) {
                            Text(stringResource(R.string.omitir))
                        }
                        Button(onClick = { viewModel.startConfirm(due) }) {
                            Text(stringResource(R.string.confirmar))
                        }
                    }
                }
            }
        }
    }

    viewModel.confirmation?.let { confirmation ->
        DialogoVencimiento(viewModel, confirmation) { confirmedNegative ->
            viewModel.confirm(confirmedNegative) {
                avisos.cambio(confirmed.format(it.counterparty, Money.format(it.amountMinor, it.currency)))
            }
        }
    }
}

@Composable
private fun DialogoVencimiento(
    viewModel: InicioViewModel,
    confirmation: Confirmation,
    onConfirm: (Boolean) -> Unit,
) {
    var pickingDate by rememberSaveable { mutableStateOf(false) }
    var discarding by rememberSaveable { mutableStateOf(false) }
    val future = confirmation.occurredAt > System.currentTimeMillis()

    val cancel = { if (confirmation.dirty) discarding = true else viewModel.cancelConfirm() }

    AlertDialog(
        onDismissRequest = cancel,
        title = { Text(confirmation.due.subscription.name, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoMonto(
                    value = confirmation.amount,
                    onValueChange = viewModel::setAmount,
                    currency = confirmation.due.subscription.currency,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { pickingDate = true }
                        .heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(painterResource(R.drawable.ic_calendar), stringResource(R.string.fecha))
                    Text(
                        textoFecha(
                            Instant.ofEpochMilli(confirmation.occurredAt).atZone(ZoneId.systemDefault()).toLocalDate(),
                        ),
                    )
                }
                if (future) {
                    Text(
                        stringResource(R.string.error_fecha),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(false) }, enabled = confirmation.canConfirm && !future) {
                Text(stringResource(R.string.confirmar))
            }
        },
        dismissButton = {
            TextButton(onClick = cancel) { Text(stringResource(R.string.cancelar)) }
        },
    )

    if (pickingDate) {
        SelectorFecha(
            value = confirmation.occurredAt,
            onSelect = {
                pickingDate = false
                viewModel.setDate(it)
            },
            onDismiss = { pickingDate = false },
        )
    }
    if (discarding) {
        DialogoDescartar(
            onDiscard = {
                discarding = false
                viewModel.cancelConfirm()
            },
            onKeep = { discarding = false },
        )
    }
    viewModel.negatives?.let { negatives ->
        DialogoConfirmar(
            title = stringResource(R.string.guardar_igual),
            text = textosNegativos(negatives).joinToString("\n"),
            confirm = stringResource(R.string.guardar),
            cancel = stringResource(R.string.cancelar),
            onConfirm = { onConfirm(true) },
            onCancel = viewModel::dismissNegatives,
        )
    }
}
