package com.financetracker.ui.inicio

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.financetracker.domain.DueDates
import com.financetracker.domain.Money
import com.financetracker.domain.MonthSummary
import com.financetracker.domain.Movement
import com.financetracker.domain.Place
import com.financetracker.domain.Pocket
import com.financetracker.domain.SavingsGoal
import com.financetracker.domain.Widget
import com.financetracker.ui.componentes.ListaDesplegable
import com.financetracker.ui.componentes.Tarjeta
import com.financetracker.ui.componentes.nombreMoneda
import com.financetracker.ui.componentes.textoAmpliado
import com.financetracker.ui.theme.FinanceColors
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val monthName = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("es-AR"))
private val cashColor = Color(0xFF4FC3C7)
private val mercadoPagoColor = Color(0xFF9D8FF5)

@Composable
fun InicioScreen(
    viewModel: InicioViewModel,
    currency: Currency,
    onCurrencyChange: (Currency) -> Unit,
    onSettings: () -> Unit,
    onHistory: () -> Unit,
    onSavingsGoal: () -> Unit,
) {
    val state by viewModel.data.collectAsStateWithLifecycle()
    var today by remember { mutableStateOf(LocalDate.now()) }
    LifecycleResumeEffect(Unit) {
        today = LocalDate.now()
        viewModel.reloadLayout()
        onPauseOrDispose {}
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Saludo(currency, onCurrencyChange, onSettings)

        val data = state ?: return@Column
        // Todos los montos de Inicio pasan por acá para que el ojo los oculte.
        val amount = { minor: Long ->
            if (viewModel.hidden) "${Money.symbol(currency)} ••••" else Money.format(minor, currency)
        }
        val compact = { minor: Long ->
            if (viewModel.hidden) "••••" else Money.compact(minor, currency)
        }
        val balances = data.balances
        val currentMonth = YearMonth.from(today)
        val month = viewModel.selectedMonth ?: currentMonth
        val zone = ZoneId.systemDefault()
        val summary = remember(data.movements, month, currency) {
            MonthSummary.of(data.movements, month, currency, zone)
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
            val cuentas: @Composable (Modifier) -> Unit = { modifier ->
                SubTarjeta(
                    R.drawable.ic_cash, R.string.efectivo, cashColor,
                    amount(balances.of(Place.EFECTIVO, Pocket.DISPONIBLE, currency)), modifier,
                )
                SubTarjeta(
                    R.drawable.ic_phone, R.string.mercado_pago_corto, mercadoPagoColor,
                    amount(balances.of(Place.MERCADO_PAGO, Pocket.DISPONIBLE, currency)), modifier,
                )
            }
            if (textoAmpliado()) {
                Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    cuentas(Modifier.fillMaxWidth())
                }
            } else {
                Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    cuentas(Modifier.weight(1f))
                }
            }
        }

        TarjetaAhorro(
            total = amount(balances.savings(currency)),
            cash = amount(balances.of(Place.EFECTIVO, Pocket.AHORRO, currency)),
            mercadoPago = amount(balances.of(Place.MERCADO_PAGO, Pocket.AHORRO, currency)),
            grandTotal = amount(balances.total(currency)),
        ) {
            if (currency == Currency.ARS) {
                MetaDelMes(
                    goal = remember(data.goals, data.movements, month) {
                        SavingsGoal.evaluate(data.goals, data.movements, month, zone)
                    },
                    month = monthName.format(month),
                    current = month == currentMonth,
                    amount = amount,
                    onDefine = onSavingsGoal,
                )
            }
        }

        Pendientes(
            viewModel,
            remember(data.subscriptions, data.resolutions, today) {
                DueDates.pending(data.subscriptions, data.resolutions, today)
            },
        )

        SelectorMes(data.movements, month, currentMonth) {
            viewModel.selectedMonth = it.takeUnless { chosen -> chosen == currentMonth }
        }

        viewModel.layout.visible.forEach { widget ->
            when (widget) {
                Widget.DONDE -> WidgetDonde(summary.distribution, amount, onHistory)
                Widget.GASTOS -> WidgetGastos(
                    remember(data.movements, month, currency) {
                        MonthSummary.expensesByCategory(data.movements, month, currency, zone)
                    },
                    data.categories,
                    amount,
                    compact,
                )
                Widget.RESUMEN -> Resumen(summary, amount)
                Widget.POR_DIA -> WidgetPorDia(
                    remember(data.movements, month, currency, today) {
                        MonthSummary.expensesByDay(data.movements, month, currency, zone, today)
                    },
                    amount,
                )
                Widget.SEIS_MESES -> WidgetSeisMeses(
                    remember(data.movements, month, currency) {
                        MonthSummary.series(data.movements, month, currency, zone)
                    },
                    amount,
                )
                Widget.AHORRO -> WidgetAhorro(
                    remember(data.initial, data.movements, month, currency) {
                        MonthSummary.savingsSeries(data.initial, data.movements, month, currency, zone)
                    },
                    amount,
                )
            }
        }
    }
}

/** Del mes actual hacia atrás, hasta el primer movimiento y como mínimo 6 meses. */
@Composable
private fun SelectorMes(
    movements: List<Movement>,
    selected: YearMonth,
    current: YearMonth,
    onSelect: (YearMonth) -> Unit,
) {
    val months = remember(movements, current) {
        val zone = ZoneId.systemDefault()
        val first = movements.minOfOrNull { it.occurredAt }
            ?.let { YearMonth.from(Instant.ofEpochMilli(it).atZone(zone)) }
        val oldest = minOf(first ?: current, current.minusMonths(5))
        generateSequence(current) { it.minusMonths(1) }.takeWhile { it >= oldest }.toList()
    }
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        ListaDesplegable(months, selected, { monthName.format(it) }, onSelect)
    }
}

@Composable
private fun Resumen(summary: MonthSummary, amount: (Long) -> String) {
    Tarjeta {
        Estadistica(R.drawable.ic_up, R.string.ingresos, FinanceColors.income, "+ ${amount(summary.incomes)}")
        Estadistica(R.drawable.ic_down, R.string.gastos, FinanceColors.expense, "− ${amount(summary.expenses)}")
        Estadistica(R.drawable.ic_lock, R.string.ahorrado, FinanceColors.saving, amount(summary.netSavings))
    }
}

@Composable
private fun Saludo(currency: Currency, onCurrencyChange: (Currency) -> Unit, onSettings: () -> Unit) {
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
        IconButton(onClick = onSettings) {
            Icon(painterResource(R.drawable.ic_settings), stringResource(R.string.ajustes))
        }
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
private fun TarjetaAhorro(
    total: String,
    cash: String,
    mercadoPago: String,
    grandTotal: String,
    goal: @Composable () -> Unit,
) {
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
        goal()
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
private fun Estadistica(@DrawableRes icon: Int, @StringRes label: Int, color: Color, amount: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(32.dp).background(color.copy(alpha = 0.18f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = color)
        }
        if (textoAmpliado()) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(label))
                Text(amount, style = MaterialTheme.typography.titleMedium, color = color)
            }
        } else {
            Text(stringResource(label), Modifier.weight(1f))
            Text(amount, style = MaterialTheme.typography.titleMedium, color = color)
        }
    }
}
