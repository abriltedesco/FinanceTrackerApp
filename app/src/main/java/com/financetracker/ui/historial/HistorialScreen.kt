package com.financetracker.ui.historial

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.financetracker.R
import com.financetracker.domain.Account
import com.financetracker.domain.Category
import com.financetracker.domain.CategoryKind
import com.financetracker.domain.Currency
import com.financetracker.domain.HistoryFilter
import com.financetracker.domain.LoadMethod
import com.financetracker.domain.Money
import com.financetracker.domain.Movement
import com.financetracker.domain.MovementType
import com.financetracker.domain.PlaceFilter
import com.financetracker.ui.componentes.Chips
import com.financetracker.ui.componentes.CirculoCategoria
import com.financetracker.ui.componentes.Encabezado
import com.financetracker.ui.componentes.ListaDesplegable
import com.financetracker.ui.componentes.nombreCuenta
import com.financetracker.ui.componentes.textoAmpliado
import com.financetracker.ui.componentes.nombreMoneda
import com.financetracker.ui.theme.FinanceColors
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val spanish = Locale.forLanguageTag("es-AR")
private val shortDate = DateTimeFormatter.ofPattern("d MMM", spanish)
private val longDate = DateTimeFormatter.ofPattern("d 'de' MMMM", spanish)
private val oldDate = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", spanish)
private val time = DateTimeFormatter.ofPattern("HH:mm")
private val monthName = DateTimeFormatter.ofPattern("MMMM yyyy", spanish)

private fun label(month: YearMonth) = monthName.format(month).replaceFirstChar { it.uppercase(spanish) }

@Composable
fun HistorialScreen(viewModel: HistorialViewModel, onOpen: (Movement) -> Unit) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    var choosing by rememberSaveable { mutableStateOf(false) }
    val filter = viewModel.filter
    // El tipo se ve en los chips; estos son los filtros que quedan detrás del icono.
    val hasExtras = filter != HistoryFilter(type = filter.type)

    Column(Modifier.fillMaxSize()) {
        Encabezado(R.string.historial) {
            IconButton(onClick = { choosing = true }) {
                Icon(
                    painterResource(R.drawable.ic_filter),
                    stringResource(R.string.filtros),
                    tint = if (hasExtras) FinanceColors.primary else FinanceColors.text,
                )
            }
        }

        val all = stringResource(R.string.todos)
        val incomes = stringResource(R.string.ingresos)
        val expenses = stringResource(R.string.gastos)
        Chips(
            options = listOf(null, MovementType.INGRESO, MovementType.GASTO),
            selected = filter.type,
            label = {
                when (it) {
                    MovementType.INGRESO -> incomes
                    MovementType.GASTO -> expenses
                    else -> all
                }
            },
            onSelect = { viewModel.filter = filter.copy(type = it) },
            modifier = Modifier.padding(horizontal = 16.dp),
            icon = {
                when (it) {
                    MovementType.INGRESO -> R.drawable.ic_up to FinanceColors.income
                    MovementType.GASTO -> R.drawable.ic_down to FinanceColors.expense
                    else -> R.drawable.ic_all to FinanceColors.text
                }
            },
        )

        val loaded = data ?: return@Column
        val categories = loaded.categories.associateBy { it.id }
        if (hasExtras) {
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                val active = listOfNotNull(
                    filter.month?.let(::label),
                    filter.place?.let { placeName(it) },
                    filter.currency?.let { nombreMoneda(it) },
                    filter.categoryId?.let { categories[it] }?.let { categoryName(it, loaded.categories) },
                )
                Text(
                    active.joinToString(" · "),
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = { viewModel.filter = HistoryFilter(type = filter.type) }) {
                    Text(stringResource(R.string.quitar_filtros))
                }
            }
        }

        val days = remember(loaded.movements, filter) { filter.apply(loaded.movements, ZoneId.systemDefault()) }
        if (days.isEmpty()) {
            Text(
                stringResource(
                    if (loaded.movements.isEmpty()) R.string.sin_movimientos else R.string.sin_resultados,
                ),
                Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        val today = LocalDate.now()
        LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
            days.forEach { day ->
                item(key = day.date.toEpochDay()) {
                    val title = when {
                        day.date == today -> stringResource(R.string.hoy, shortDate.format(day.date))
                        day.date.year == today.year -> longDate.format(day.date)
                        else -> oldDate.format(day.date)
                    }
                    Text(
                        title,
                        Modifier.padding(top = 16.dp, bottom = 4.dp),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                items(day.movements, key = { it.id }) { movement ->
                    Fila(movement, categories[movement.categoryId], day.date == today) { onOpen(movement) }
                    HorizontalDivider(color = FinanceColors.line)
                }
            }
        }
    }

    if (choosing) {
        data?.let { loaded ->
            DialogoFiltros(
                initial = filter,
                data = loaded,
                onApply = {
                    viewModel.filter = it
                    choosing = false
                },
                onCancel = { choosing = false },
            )
        }
    }
}

/** Se distingue por icono, signo y texto, además del color. */
@Composable
private fun Fila(movement: Movement, category: Category?, isToday: Boolean, onClick: () -> Unit) {
    val transfer = movement.type == MovementType.PROPIO
    val color: Color
    val sign: String
    val type: Int
    when (movement.type) {
        MovementType.INGRESO -> {
            color = FinanceColors.income
            sign = "+ "
            type = R.string.ingreso
        }
        MovementType.GASTO -> {
            color = FinanceColors.expense
            sign = "− "
            type = R.string.gasto
        }
        MovementType.PROPIO -> {
            color = FinanceColors.saving
            sign = ""
            type = R.string.mover
        }
    }
    val origin = movement.origin?.let { nombreCuenta(it) }
    val destination = movement.destination?.let { nombreCuenta(it) }
    val title = if (transfer) "$origin → $destination" else category?.name.orEmpty()
    val moment = Instant.ofEpochMilli(movement.occurredAt).atZone(ZoneId.systemDefault())
    val account: Account? = if (transfer) null else movement.origin ?: movement.destination
    val detail = listOfNotNull(
        stringResource(type),
        account?.let { nombreCuenta(it) },
        if (isToday) time.format(moment) else shortDate.format(moment),
    ).joinToString(" · ")

    val largeText = textoAmpliado()
    val amount: @Composable () -> Unit = {
        Text(
            sign + Money.format(movement.amountMinor, movement.currency),
            style = MaterialTheme.typography.titleMedium,
            color = color,
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 64.dp)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (transfer) {
            CirculoCategoria("swap", "#78AEFB")
        } else {
            CirculoCategoria(category?.icon.orEmpty(), category?.color ?: "#B0BEC5")
        }
        Column(Modifier.weight(1f)) {
            Text(title)
            Text(
                detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (movement.loadMethod == LoadMethod.SUSCRIPCION) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painterResource(R.drawable.ic_calendar),
                        contentDescription = null,
                        Modifier.padding(end = 4.dp).size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        stringResource(R.string.suscripcion),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (largeText) amount()
        }
        if (!largeText) amount()
        Icon(
            painterResource(R.drawable.ic_right),
            contentDescription = null,
            Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun placeName(place: PlaceFilter): String = stringResource(
    when (place) {
        PlaceFilter.EFECTIVO -> R.string.efectivo
        PlaceFilter.MERCADO_PAGO -> R.string.mercado_pago
        PlaceFilter.AHORRO -> R.string.ahorro
    },
)

/** "Otros" y "Ajuste" existen como gasto y como ingreso: ahí se aclara cuál es. */
@Composable
private fun categoryName(category: Category, all: List<Category>): String {
    if (all.count { it.name == category.name } == 1) return category.name
    val format = if (category.kind == CategoryKind.GASTO) {
        R.string.categoria_de_gasto
    } else {
        R.string.categoria_de_ingreso
    }
    return stringResource(format, category.name)
}

@Composable
private fun DialogoFiltros(
    initial: HistoryFilter,
    data: HistorialData,
    onApply: (HistoryFilter) -> Unit,
    onCancel: () -> Unit,
) {
    var draft by remember { mutableStateOf(initial) }
    val zone = ZoneId.systemDefault()
    val months = remember(data.movements) {
        data.movements
            .map { YearMonth.from(Instant.ofEpochMilli(it.occurredAt).atZone(zone)) }
            .distinct()
            .sortedDescending()
    }
    val all = stringResource(R.string.todos)
    val allFeminine = stringResource(R.string.todas)

    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.filtros), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.mes))
                ListaDesplegable(
                    options = listOf(null) + months,
                    selected = draft.month,
                    label = { it?.let(::label) ?: all },
                    onSelect = { draft = draft.copy(month = it) },
                )

                Text(stringResource(R.string.lugar))
                val places = PlaceFilter.entries.associateWith { placeName(it) }
                ListaDesplegable(
                    options = listOf(null) + PlaceFilter.entries,
                    selected = draft.place,
                    label = { places[it] ?: all },
                    onSelect = { draft = draft.copy(place = it) },
                )

                Text(stringResource(R.string.moneda))
                val currencies = Currency.entries.associateWith { nombreMoneda(it) }
                ListaDesplegable(
                    options = listOf(null) + Currency.entries,
                    selected = draft.currency,
                    label = { currencies[it] ?: allFeminine },
                    onSelect = { draft = draft.copy(currency = it) },
                )

                Text(stringResource(R.string.categoria))
                val categories = data.categories.sortedBy { it.kind }
                val names = categories.associate { it.id to categoryName(it, categories) }
                ListaDesplegable(
                    options = listOf(null) + categories.map { it.id },
                    selected = draft.categoryId,
                    label = { names[it] ?: allFeminine },
                    onSelect = { draft = draft.copy(categoryId = it) },
                )

                TextButton(onClick = { draft = HistoryFilter(type = draft.type) }) {
                    Text(stringResource(R.string.quitar_filtros))
                }
            }
        },
        confirmButton = { TextButton(onClick = { onApply(draft) }) { Text(stringResource(R.string.aplicar)) } },
        dismissButton = { TextButton(onClick = onCancel) { Text(stringResource(R.string.cancelar)) } },
    )
}
