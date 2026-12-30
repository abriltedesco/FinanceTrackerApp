package com.financetracker.ui.inicio

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.financetracker.R
import com.financetracker.domain.Currency
import com.financetracker.domain.Money
import com.financetracker.domain.MonthSummary
import com.financetracker.domain.Place
import com.financetracker.domain.Pocket
import com.financetracker.ui.componentes.ListaDesplegable
import com.financetracker.ui.componentes.Tarjeta
import com.financetracker.ui.componentes.nombreMoneda
import com.financetracker.ui.theme.FinanceColors
import java.time.YearMonth
import java.time.ZoneId

private val cashColor = Color(0xFF4FC3C7)
private val mercadoPagoColor = Color(0xFF9D8FF5)

@Composable
fun InicioScreen(viewModel: InicioViewModel, currency: Currency, onCurrencyChange: (Currency) -> Unit) {
    val state by viewModel.data.collectAsStateWithLifecycle()
    var month by remember { mutableStateOf(YearMonth.now()) }
    LifecycleResumeEffect(Unit) {
        month = YearMonth.now()
        onPauseOrDispose {}
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Saludo(currency, onCurrencyChange)

        val data = state ?: return@Column
        // Todos los montos de Inicio pasan por acá para que el ojo los oculte.
        val amount = { minor: Long ->
            if (viewModel.hidden) "${Money.symbol(currency)} ••••" else Money.format(minor, currency)
        }
        val balances = data.balances
        val summary = remember(data.movements, month, currency) {
            MonthSummary.of(data.movements, month, currency, ZoneId.systemDefault())
        }

        Tarjeta(principal = true) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.disponible), Modifier.weight(1f))
                IconButton(onClick = viewModel::toggleHidden) {
                    Icon(
                        painterResource(if (viewModel.hidden) R.drawable.ic_eye_off else R.drawable.ic_eye),
                        stringResource(if (viewModel.hidden) R.string.mostrar_saldos else R.string.ocultar_saldos),
                    )
                }
            }
            Text(amount(balances.available(currency)), style = MaterialTheme.typography.displaySmall)
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SubTarjeta(
                    R.drawable.ic_cash, R.string.efectivo, cashColor,
                    amount(balances.of(Place.EFECTIVO, Pocket.DISPONIBLE, currency)), Modifier.weight(1f),
                )
                SubTarjeta(
                    R.drawable.ic_phone, R.string.mercado_pago_corto, mercadoPagoColor,
                    amount(balances.of(Place.MERCADO_PAGO, Pocket.DISPONIBLE, currency)), Modifier.weight(1f),
                )
            }
        }

        TarjetaAhorro(
            total = amount(balances.savings(currency)),
            cash = amount(balances.of(Place.EFECTIVO, Pocket.AHORRO, currency)),
            mercadoPago = amount(balances.of(Place.MERCADO_PAGO, Pocket.AHORRO, currency)),
            grandTotal = amount(balances.total(currency)),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Estadistica(
                R.drawable.ic_up, R.string.ingresos, FinanceColors.income,
                "+ ${amount(summary.incomes)}", Modifier.weight(1f),
            )
            Estadistica(
                R.drawable.ic_down, R.string.gastos, FinanceColors.expense,
                "− ${amount(summary.expenses)}", Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun Saludo(currency: Currency, onCurrencyChange: (Currency) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.bienvenido), color = MaterialTheme.colorScheme.onSurfaceVariant)
            val name = stringResource(R.string.nombre)
            Text(
                buildAnnotatedString {
                    append(name)
                    withStyle(SpanStyle(color = FinanceColors.primary)) { append(" ✦") }
                },
                style = MaterialTheme.typography.headlineMedium,
            )
        }
        val names = Currency.entries.associateWith { nombreMoneda(it) }
        ListaDesplegable(
            options = Currency.entries,
            selected = currency,
            label = { names.getValue(it) },
            onSelect = onCurrencyChange,
        )
    }
}

@Composable
private fun SubTarjeta(
    @DrawableRes icon: Int,
    @StringRes label: Int,
    color: Color,
    amount: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(FinanceColors.surface, MaterialTheme.shapes.small)
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(painterResource(icon), contentDescription = null, tint = color)
            Text(stringResource(label), style = MaterialTheme.typography.bodySmall)
        }
        Text(amount, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun TarjetaAhorro(total: String, cash: String, mercadoPago: String, grandTotal: String) {
    var expanded by rememberSaveable { mutableStateOf(true) }
    Tarjeta {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(painterResource(R.drawable.ic_piggy), contentDescription = null, tint = FinanceColors.saving)
            Text(stringResource(R.string.ahorro), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Text(total, style = MaterialTheme.typography.titleMedium, color = FinanceColors.saving)
            IconButton(onClick = { expanded = !expanded }) {
                Icon(
                    painterResource(if (expanded) R.drawable.ic_chevron else R.drawable.ic_right),
                    stringResource(if (expanded) R.string.ocultar_detalle else R.string.ver_detalle),
                )
            }
        }
        if (expanded) {
            Fila(stringResource(R.string.efectivo), cash)
            Fila(stringResource(R.string.mercado_pago), mercadoPago)
        }
        HorizontalDivider(Modifier.padding(vertical = 8.dp), color = FinanceColors.line)
        Fila(stringResource(R.string.total), grandTotal)
    }
}

@Composable
private fun Fila(label: String, amount: String) {
    Row(Modifier.padding(vertical = 4.dp)) {
        Text(label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(amount)
    }
}

@Composable
private fun Estadistica(
    @DrawableRes icon: Int,
    @StringRes label: Int,
    color: Color,
    amount: String,
    modifier: Modifier = Modifier,
) {
    Tarjeta(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                Modifier.size(32.dp).background(color.copy(alpha = 0.18f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(icon), contentDescription = null, tint = color)
            }
            Text(stringResource(label), style = MaterialTheme.typography.bodySmall)
        }
        Text(
            amount,
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.titleMedium,
            color = color,
        )
    }
}
