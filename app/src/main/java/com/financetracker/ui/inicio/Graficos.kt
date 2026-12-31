package com.financetracker.ui.inicio

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.financetracker.R
import com.financetracker.domain.Category
import com.financetracker.domain.CategoryTotal
import com.financetracker.domain.MoneyDistribution
import com.financetracker.domain.MonthSummary
import com.financetracker.domain.Widget
import com.financetracker.ui.componentes.CirculoCategoria
import com.financetracker.ui.componentes.Tarjeta
import com.financetracker.ui.componentes.textoAmpliado
import com.financetracker.ui.theme.FinanceColors
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val shortMonth = DateTimeFormatter.ofPattern("MMM", Locale.forLanguageTag("es-AR"))

private fun monthLabel(month: YearMonth) = shortMonth.format(month).removeSuffix(".")

@StringRes
fun nombreWidget(widget: Widget): Int = when (widget) {
    Widget.DONDE -> R.string.donde_esta_tu_dinero
    Widget.GASTOS -> R.string.gastos
    Widget.RESUMEN -> R.string.resumen_del_mes
    Widget.POR_DIA -> R.string.por_dia
    Widget.SEIS_MESES -> R.string.seis_meses
    Widget.AHORRO -> R.string.ahorro
}

@Composable
fun WidgetDonde(distribution: MoneyDistribution, amount: (Long) -> String, onHistory: () -> Unit) {
    TarjetaWidget(
        R.drawable.ic_pie,
        Widget.DONDE,
        action = {
            IconButton(onClick = onHistory) {
                Icon(painterResource(R.drawable.ic_right), stringResource(R.string.historial))
            }
        },
    ) {
        val parts = listOfNotNull(
            R.string.gastado to distribution.spent,
            R.string.ahorrado to distribution.saved,
            (R.string.libre to distribution.free).takeIf { distribution.excess == 0L },
        )
        if (distribution.incomes == 0L && distribution.spent == 0L && distribution.saved == 0L) {
            SinDatos(R.string.sin_datos)
            return@TarjetaWidget
        }
        DonaConLeyenda(parts.map { it.second }) {
            parts.forEachIndexed { index, (label, value) ->
                Leyenda(
                    stringResource(label),
                    distribution.percent(value),
                    amount(value),
                ) {
                    Box(Modifier.size(12.dp).background(serie(index), CircleShape))
                }
            }
        }
        if (distribution.excess > 0) {
            Text(
                stringResource(R.string.excedido, amount(distribution.excess)),
                Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
fun WidgetGastos(
    totals: List<CategoryTotal>,
    categories: Map<String, Category>,
    amount: (Long) -> String,
    compact: (Long) -> String,
) {
    TarjetaWidget(R.drawable.ic_pie, Widget.GASTOS) {
        if (totals.isEmpty()) {
            SinDatos(R.string.sin_gastos)
            return@TarjetaWidget
        }
        val total = totals.sumOf { it.amount }
        DonaConLeyenda(
            totals.map { it.amount },
            center = { Text(compact(total), style = MaterialTheme.typography.titleMedium) },
        ) {
            totals.forEachIndexed { index, each ->
                val category = categories[each.categoryId]
                Leyenda(
                    category?.name.orEmpty(),
                    ((each.amount * 100 + total / 2) / total).toInt(),
                    amount(each.amount),
                ) {
                    // El punto identifica la porción y el círculo, la categoría.
                    Box(Modifier.size(12.dp).background(serie(index), CircleShape))
                    category?.let { CirculoCategoria(it.icon, it.color, size = 24.dp) }
                }
            }
        }
    }
}

@Composable
fun WidgetPorDia(days: List<Long>, amount: (Long) -> String) {
    TarjetaWidget(R.drawable.ic_calendar, Widget.POR_DIA) {
        val max = days.maxOrNull() ?: 0
        if (max == 0L) {
            SinDatos(R.string.sin_gastos)
            return@TarjetaWidget
        }
        Canvas(Modifier.fillMaxWidth().height(96.dp)) {
            val slot = size.width / days.size
            days.forEachIndexed { index, value ->
                val height = if (value == 0L) 2.dp.toPx() else size.height * value / max
                drawRoundRect(
                    color = if (value == 0L) FinanceColors.line else serie(0),
                    topLeft = Offset(index * slot + slot * 0.15f, size.height - height),
                    size = Size(slot * 0.7f, height),
                    cornerRadius = CornerRadius(2.dp.toPx()),
                )
            }
        }
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Nota("1")
            Nota(days.size.toString())
        }
        Row(Modifier.padding(top = 8.dp)) {
            Text(stringResource(R.string.mayor_dia, days.indexOf(max) + 1), Modifier.weight(1f))
            Text(amount(max), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun WidgetSeisMeses(series: List<Pair<YearMonth, MonthSummary>>, amount: (Long) -> String) {
    TarjetaWidget(R.drawable.ic_bars, Widget.SEIS_MESES) {
        val max = series.maxOf { maxOf(it.second.incomes, it.second.expenses) }
        if (max == 0L) {
            SinDatos(R.string.sin_datos)
            return@TarjetaWidget
        }
        Canvas(Modifier.fillMaxWidth().height(96.dp)) {
            val slot = size.width / series.size
            series.forEachIndexed { index, (_, summary) ->
                listOf(
                    summary.incomes to FinanceColors.income,
                    summary.expenses to FinanceColors.expense,
                ).forEachIndexed { column, (value, color) ->
                    val height = size.height * value / max
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(index * slot + slot * (0.18f + column * 0.34f), size.height - height),
                        size = Size(slot * 0.3f, height),
                        cornerRadius = CornerRadius(2.dp.toPx()),
                    )
                }
            }
        }
        val largeText = textoAmpliado()
        Row(Modifier.padding(top = 8.dp)) {
            if (!largeText) {
                Text(stringResource(R.string.mes), Modifier.weight(0.6f), style = MaterialTheme.typography.bodySmall)
            }
            TituloColumna(R.drawable.ic_up, R.string.ingresos, FinanceColors.income)
            TituloColumna(R.drawable.ic_down, R.string.gastos, FinanceColors.expense)
        }
        series.forEach { (month, summary) ->
            val incomes = "+ ${amount(summary.incomes)}"
            val expenses = "− ${amount(summary.expenses)}"
            if (largeText) {
                Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Text(monthLabel(month), style = MaterialTheme.typography.bodySmall)
                    Text(incomes, style = MaterialTheme.typography.bodySmall, color = FinanceColors.income)
                    Text(expenses, style = MaterialTheme.typography.bodySmall, color = FinanceColors.expense)
                }
            } else {
                Row {
                    Text(monthLabel(month), Modifier.weight(0.6f), style = MaterialTheme.typography.bodySmall)
                    Cifra(incomes, FinanceColors.income)
                    Cifra(expenses, FinanceColors.expense)
                }
            }
        }
    }
}

@Composable
fun WidgetAhorro(series: List<Pair<YearMonth, Long>>, amount: (Long) -> String) {
    TarjetaWidget(R.drawable.ic_trend, Widget.AHORRO) {
        val values = series.map { it.second }
        if (values.all { it == 0L }) {
            SinDatos(R.string.sin_datos)
            return@TarjetaWidget
        }
        val bottom = minOf(values.min(), 0)
        val range = (maxOf(values.max(), 0) - bottom).coerceAtLeast(1)
        Canvas(Modifier.fillMaxWidth().height(96.dp).padding(vertical = 4.dp)) {
            val slot = size.width / values.size
            val points = values.mapIndexed { index, value ->
                Offset(slot * index + slot / 2, size.height - size.height * (value - bottom) / range)
            }
            val line = Path().apply {
                moveTo(points.first().x, points.first().y)
                points.drop(1).forEach { lineTo(it.x, it.y) }
            }
            val area = Path().apply {
                addPath(line)
                lineTo(points.last().x, size.height)
                lineTo(points.first().x, size.height)
                close()
            }
            drawPath(area, serie(0).copy(alpha = 0.2f))
            drawPath(line, serie(0), style = Stroke(2.dp.toPx()))
            points.forEach { drawCircle(serie(0), 4.dp.toPx(), it) }
        }
        Row(Modifier.fillMaxWidth()) {
            series.forEach { (month, _) ->
                Text(
                    monthLabel(month),
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                )
            }
        }
        val difference = values.last() - values.first()
        val sign = if (difference < 0) "−" else "+"
        Text("${amount(values.first())} → ${amount(values.last())}", Modifier.padding(top = 8.dp))
        Text(
            "$sign ${amount(kotlin.math.abs(difference))}",
            style = MaterialTheme.typography.titleMedium,
            color = FinanceColors.saving,
        )
    }
}

private fun serie(index: Int): Color = FinanceColors.series[index % FinanceColors.series.size]

@Composable
private fun TarjetaWidget(
    @DrawableRes icon: Int,
    widget: Widget,
    action: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    Tarjeta {
        Row(
            modifier = Modifier.padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = FinanceColors.primary)
            Text(
                stringResource(nombreWidget(widget)),
                Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
            )
            action()
        }
        content()
    }
}

@Composable
private fun DonaConLeyenda(
    values: List<Long>,
    center: @Composable () -> Unit = {},
    legend: @Composable ColumnScope.() -> Unit,
) {
    if (textoAmpliado()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Dona(values, 200.dp, center)
            Column(Modifier.fillMaxWidth().padding(top = 16.dp), Arrangement.spacedBy(8.dp), content = legend)
        }
    } else {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Dona(values, 112.dp, center)
            Column(Modifier.weight(1f), Arrangement.spacedBy(8.dp), content = legend)
        }
    }
}

@Composable
private fun Dona(values: List<Long>, diameter: Dp, center: @Composable () -> Unit) {
    val total = values.sum()
    Box(Modifier.size(diameter), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(diameter)) {
            val width = 16.dp.toPx()
            val topLeft = Offset(width / 2, width / 2)
            val arc = Size(size.width - width, size.height - width)
            if (total == 0L) {
                drawArc(FinanceColors.line, 0f, 360f, false, topLeft, arc, style = Stroke(width))
                return@Canvas
            }
            var start = -90f
            values.forEachIndexed { index, value ->
                val sweep = 360f * value / total
                drawArc(serie(index), start, sweep, false, topLeft, arc, style = Stroke(width))
                start += sweep
            }
        }
        center()
    }
}

@Composable
private fun Leyenda(label: String, percent: Int?, amount: String, marker: @Composable () -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            marker()
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
            percent?.let { Text("$it %", style = MaterialTheme.typography.bodySmall) }
        }
        Text(amount)
    }
}

@Composable
private fun RowScope.TituloColumna(
    @DrawableRes icon: Int,
    @StringRes label: Int,
    color: Color,
) {
    Row(
        Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), contentDescription = null, Modifier.size(16.dp), tint = color)
        Text(stringResource(label), style = MaterialTheme.typography.bodySmall, color = color)
    }
}

@Composable
private fun RowScope.Cifra(text: String, color: Color) {
    Text(
        text,
        Modifier.weight(1f),
        style = MaterialTheme.typography.bodySmall,
        color = color,
        textAlign = TextAlign.End,
    )
}

@Composable
private fun Nota(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun SinDatos(@StringRes text: Int) {
    Text(stringResource(text), color = MaterialTheme.colorScheme.onSurfaceVariant)
}
