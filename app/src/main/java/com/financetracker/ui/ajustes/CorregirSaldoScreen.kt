package com.financetracker.ui.ajustes

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.financetracker.R
import com.financetracker.domain.Currency
import com.financetracker.domain.Method
import com.financetracker.domain.Money
import com.financetracker.domain.Movement
import com.financetracker.domain.MovementType
import com.financetracker.domain.Place
import com.financetracker.domain.Pocket
import com.financetracker.ui.componentes.BotonPrincipal
import com.financetracker.ui.componentes.CampoMonto
import com.financetracker.ui.componentes.DialogoConfirmar
import com.financetracker.ui.componentes.DialogoDescartar
import com.financetracker.ui.componentes.Encabezado
import com.financetracker.ui.componentes.ListaDesplegable
import com.financetracker.ui.componentes.Tarjeta
import com.financetracker.ui.componentes.nombreLugar
import com.financetracker.ui.componentes.nombreMoneda

@Composable
fun CorregirSaldoScreen(viewModel: CorregirSaldoViewModel, onClose: () -> Unit, onSaved: (Movement) -> Unit) {
    var discarding by rememberSaveable { mutableStateOf(false) }
    val balances by viewModel.balances.collectAsStateWithLifecycle()

    BackHandler(enabled = viewModel.dirty) { discarding = true }
    LaunchedEffect(viewModel.saved) { viewModel.saved?.let(onSaved) }

    Column(Modifier.fillMaxSize()) {
        Encabezado(R.string.corregir_saldos, onBack = { if (viewModel.dirty) discarding = true else onClose() })
        val current = balances ?: return@Column
        val account = viewModel.account
        val amount = { minor: Long -> Money.format(minor, account.currency) }
        val available = current.of(account.place, Pocket.DISPONIBLE, account.currency)
        val savings = current.of(account.place, Pocket.AHORRO, account.currency)
        val adjustment = viewModel.adjustment()

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.lugar))
            val places = Place.entries.associateWith { nombreLugar(it) }
            ListaDesplegable(
                options = Place.entries,
                selected = account.place,
                label = { places.getValue(it) },
                onSelect = { viewModel.account = account.copy(place = it) },
            )
            Text(stringResource(R.string.apartado))
            val pockets = mapOf(
                Pocket.DISPONIBLE to stringResource(R.string.disponible),
                Pocket.AHORRO to stringResource(R.string.ahorro),
            )
            ListaDesplegable(
                options = Pocket.entries,
                selected = account.pocket,
                label = { pockets.getValue(it) },
                onSelect = { viewModel.account = account.copy(pocket = it) },
            )
            Text(stringResource(R.string.moneda))
            val currencies = Currency.entries.associateWith { nombreMoneda(it) }
            ListaDesplegable(
                options = Currency.entries,
                selected = account.currency,
                label = { currencies.getValue(it) },
                onSelect = { viewModel.account = account.copy(currency = it) },
            )

            Tarjeta(Modifier.padding(vertical = 8.dp)) {
                Fila(R.string.disponible, amount(available))
                Fila(R.string.ahorro, amount(savings))
                Fila(R.string.suma_del_lugar, amount(available + savings))
            }

            Text(stringResource(R.string.saldo_real), style = MaterialTheme.typography.titleMedium)
            CampoMonto(
                value = viewModel.amount,
                onValueChange = { viewModel.amount = it },
                currency = account.currency,
            )
            when {
                adjustment != null -> Text(
                    stringResource(
                        if (adjustment.type == MovementType.GASTO) R.string.se_crea_gasto else R.string.se_crea_ingreso,
                        amount(adjustment.amountMinor),
                    ),
                )
                Money.parse(viewModel.amount) != null -> Text(stringResource(R.string.ya_coincide))
            }

            if (account.place == Place.MERCADO_PAGO) {
                Text(stringResource(R.string.medio))
                val methods = mapOf(
                    Method.TRANSFERENCIA to stringResource(R.string.transferencia),
                    Method.QR to stringResource(R.string.qr),
                )
                ListaDesplegable(
                    options = methods.keys.toList(),
                    selected = viewModel.method,
                    label = { methods[it].orEmpty() },
                    onSelect = { viewModel.method = it },
                )
            }
        }
        BotonPrincipal(
            stringResource(R.string.guardar),
            onClick = viewModel::request,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            enabled = adjustment != null,
        )
    }

    if (discarding) {
        DialogoDescartar(onDiscard = onClose, onKeep = { discarding = false })
    }
    viewModel.confirming?.let {
        DialogoConfirmar(
            title = stringResource(R.string.corregir_titulo),
            text = stringResource(
                if (it.type == MovementType.GASTO) R.string.se_crea_gasto else R.string.se_crea_ingreso,
                Money.format(it.amountMinor, it.currency),
            ),
            confirm = stringResource(R.string.corregir),
            cancel = stringResource(R.string.cancelar),
            onConfirm = viewModel::confirm,
            onCancel = viewModel::dismiss,
        )
    }
}

@Composable
private fun Fila(@StringRes label: Int, amount: String) {
    Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(label), Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(amount)
    }
}
