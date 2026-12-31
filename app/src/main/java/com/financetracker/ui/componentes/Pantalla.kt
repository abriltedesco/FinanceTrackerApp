package com.financetracker.ui.componentes

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.financetracker.R
import com.financetracker.domain.Account
import com.financetracker.domain.Currency
import com.financetracker.domain.Money
import com.financetracker.domain.NegativeBalance
import com.financetracker.domain.Place
import com.financetracker.domain.Pocket
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun Encabezado(
    @StringRes title: Int,
    onBack: (() -> Unit)? = null,
    action: @Composable () -> Unit = {},
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_back), stringResource(R.string.volver))
            }
        }
        Text(
            stringResource(title),
            modifier = Modifier.weight(1f),
            style = if (onBack == null) {
                MaterialTheme.typography.headlineMedium
            } else {
                MaterialTheme.typography.titleLarge
            },
        )
        action()
    }
}

/** Una frase por cada saldo que un cambio dejaría en negativo. */
@Composable
fun textosNegativos(negatives: List<NegativeBalance>): List<String> = negatives.map {
    stringResource(R.string.queda_en, nombreCuenta(it.account), Money.format(it.balance, it.account.currency))
}

@Composable
fun DialogoConfirmar(
    title: String,
    text: String,
    confirm: String,
    cancel: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onCancel) { Text(cancel) } },
    )
}

@Composable
fun DialogoDescartar(onDiscard: () -> Unit, onKeep: () -> Unit) {
    DialogoConfirmar(
        title = stringResource(R.string.descartar_titulo),
        text = stringResource(R.string.descartar_texto),
        confirm = stringResource(R.string.descartar),
        cancel = stringResource(R.string.seguir_editando),
        onConfirm = onDiscard,
        onCancel = onKeep,
    )
}

private val dayFormat = DateTimeFormatter.ofPattern("d 'de' MMMM", Locale.forLanguageTag("es-AR"))
private val dayWithYearFormat = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-AR"))

/** El año se aclara solo si no es el actual. */
fun textoFecha(date: LocalDate): String =
    (if (date.year == LocalDate.now().year) dayFormat else dayWithYearFormat).format(date)

@Composable
fun nombreMoneda(currency: Currency): String = stringResource(
    when (currency) {
        Currency.ARS -> R.string.pesos
        Currency.USD -> R.string.dolares
    },
)

@Composable
fun nombreLugar(place: Place): String = stringResource(
    when (place) {
        Place.EFECTIVO -> R.string.efectivo
        Place.MERCADO_PAGO -> R.string.mercado_pago
    },
)

@Composable
fun nombreCuenta(account: Account): String = when (account.pocket) {
    Pocket.DISPONIBLE -> nombreLugar(account.place)
    Pocket.AHORRO -> stringResource(
        when (account.place) {
            Place.EFECTIVO -> R.string.ahorro_efectivo
            Place.MERCADO_PAGO -> R.string.ahorro_mp
        },
    )
}
