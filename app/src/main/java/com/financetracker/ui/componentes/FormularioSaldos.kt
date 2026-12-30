package com.financetracker.ui.componentes

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.financetracker.R
import com.financetracker.domain.Account
import com.financetracker.domain.Currency
import com.financetracker.domain.Place
import com.financetracker.domain.Pocket

/** Un campo por cada saldo inicial, agrupados por moneda y lugar. */
@Composable
fun FormularioSaldos(amounts: Map<Account, String>, onChange: (Account, String) -> Unit) {
    Currency.entries.forEach { currency ->
        Text(nombreMoneda(currency), style = MaterialTheme.typography.titleLarge)
        Place.entries.forEach { place ->
            Tarjeta {
                Text(nombreLugar(place), style = MaterialTheme.typography.titleMedium)
                Pocket.entries.forEach { pocket ->
                    val account = Account(place, pocket, currency)
                    Text(
                        stringResource(if (pocket == Pocket.DISPONIBLE) R.string.disponible else R.string.ahorro),
                        modifier = Modifier.padding(top = 12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    CampoMonto(
                        value = amounts[account].orEmpty(),
                        onValueChange = { onChange(account, it) },
                        currency = currency,
                        textStyle = MaterialTheme.typography.titleLarge,
                    )
                }
            }
        }
    }
}
