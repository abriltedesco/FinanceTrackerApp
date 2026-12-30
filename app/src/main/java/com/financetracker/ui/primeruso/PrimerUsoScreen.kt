package com.financetracker.ui.primeruso

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.financetracker.R
import com.financetracker.domain.Account
import com.financetracker.domain.Currency
import com.financetracker.domain.Place
import com.financetracker.domain.Pocket
import com.financetracker.ui.componentes.BotonPrincipal
import com.financetracker.ui.componentes.CampoMonto
import com.financetracker.ui.componentes.DialogoDescartar
import com.financetracker.ui.componentes.Tarjeta
import com.financetracker.ui.componentes.nombreLugar
import com.financetracker.ui.componentes.nombreMoneda

@Composable
fun PrimerUsoScreen(viewModel: PrimerUsoViewModel) {
    var discarding by rememberSaveable { mutableStateOf(false) }
    val activity = LocalActivity.current

    BackHandler(enabled = viewModel.dirty) { discarding = true }

    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.safeDrawingPadding().imePadding().padding(horizontal = 16.dp)) {
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(stringResource(R.string.primer_uso_titulo), style = MaterialTheme.typography.headlineMedium)
                Text(
                    stringResource(R.string.primer_uso_ayuda),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Currency.entries.forEach { currency ->
                    Text(nombreMoneda(currency), style = MaterialTheme.typography.titleLarge)
                    Place.entries.forEach { place ->
                        Tarjeta {
                            Text(nombreLugar(place), style = MaterialTheme.typography.titleMedium)
                            Pocket.entries.forEach { pocket ->
                                val account = Account(place, pocket, currency)
                                Text(
                                    stringResource(
                                        if (pocket == Pocket.DISPONIBLE) R.string.disponible else R.string.ahorro,
                                    ),
                                    modifier = Modifier.padding(top = 12.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                CampoMonto(
                                    value = viewModel.amounts[account].orEmpty(),
                                    onValueChange = { viewModel.amounts[account] = it },
                                    currency = currency,
                                    textStyle = MaterialTheme.typography.titleLarge,
                                )
                            }
                        }
                    }
                }
            }
            BotonPrincipal(
                stringResource(R.string.empezar),
                onClick = viewModel::start,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        }
    }

    if (discarding) {
        DialogoDescartar(onDiscard = { activity?.finish() }, onKeep = { discarding = false })
    }
}
