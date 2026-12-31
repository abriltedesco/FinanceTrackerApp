package com.financetracker.ui.ajustes

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.financetracker.R
import com.financetracker.domain.CategoryKind
import com.financetracker.domain.Currency
import com.financetracker.domain.DueDates
import com.financetracker.domain.Frequency
import com.financetracker.domain.Method
import com.financetracker.domain.Money
import com.financetracker.domain.Place
import com.financetracker.domain.Subscription
import com.financetracker.domain.SubscriptionTotals
import com.financetracker.domain.SystemCategories
import com.financetracker.ui.LocalAvisos
import com.financetracker.ui.componentes.BotonPrincipal
import com.financetracker.ui.componentes.CampoMonto
import com.financetracker.ui.componentes.CirculoCategoria
import com.financetracker.ui.componentes.DialogoConfirmar
import com.financetracker.ui.componentes.DialogoDescartar
import com.financetracker.ui.componentes.Encabezado
import com.financetracker.ui.componentes.ListaDesplegable
import com.financetracker.ui.componentes.Tarjeta
import com.financetracker.ui.componentes.nombreLugar
import com.financetracker.ui.componentes.nombreMoneda
import com.financetracker.ui.componentes.textoFecha
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

private fun monthName(month: Int): String =
    Month.of(month).getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es-AR"))

@Composable
fun SuscripcionesScreen(viewModel: SuscripcionesViewModel, onBack: () -> Unit) {
    val state by viewModel.data.collectAsStateWithLifecycle()
    val data = state ?: return
    val form = viewModel.form
    if (form == null) {
        Lista(viewModel, data, onBack)
    } else {
        Formulario(viewModel, data, form)
    }
}

@Composable
private fun Lista(viewModel: SuscripcionesViewModel, data: SubscriptionsData, onBack: () -> Unit) {
    val avisos = LocalAvisos.current
    val reopened = stringResource(R.string.aviso_reabierto)
    val categories = data.categories.associateBy { it.id }

    Column(Modifier.fillMaxSize()) {
        Encabezado(R.string.suscripciones, onBack)
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (data.subscriptions.isEmpty()) {
                Text(
                    stringResource(R.string.sin_suscripciones),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Totales(data.subscriptions)
                Tarjeta {
                    data.subscriptions.forEach { subscription ->
                        val category = categories[subscription.categoryId]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    onClickLabel = stringResource(R.string.editar_suscripcion),
                                    role = Role.Button,
                                ) { viewModel.edit(subscription) }
                                .heightIn(min = 64.dp)
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CirculoCategoria(category?.icon.orEmpty(), category?.color ?: "#B0BEC5")
                            Column(Modifier.weight(1f)) {
                                Text(subscription.name)
                                Text(
                                    cuandoVence(subscription),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                Money.format(subscription.amountMinor, subscription.currency),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                }
            }

            val omitted = DueDates.omitted(data.subscriptions, data.resolutions)
            if (omitted.isNotEmpty()) {
                Tarjeta {
                    Text(stringResource(R.string.omitidos), style = MaterialTheme.typography.titleMedium)
                    omitted.forEach { due ->
                        Row(
                            modifier = Modifier.heightIn(min = 64.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(due.subscription.name)
                                Text(
                                    textoFecha(due.date),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TextButton(onClick = { viewModel.reopen(due) { avisos.cambio(reopened.format(it)) } }) {
                                Text(stringResource(R.string.volver_a_pendiente))
                            }
                        }
                    }
                }
            }
        }
        BotonPrincipal(
            stringResource(R.string.nueva_suscripcion),
            onClick = viewModel::create,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun Totales(subscriptions: List<Subscription>) {
    Tarjeta(principal = true) {
        val currencies = Currency.entries.filter { currency -> subscriptions.any { it.currency == currency } }
        currencies.forEach { currency ->
            val totals = SubscriptionTotals.of(subscriptions, currency)
            Text(nombreMoneda(currency), style = MaterialTheme.typography.titleMedium)
            listOf(R.string.total_mensual to totals.monthly, R.string.total_anual to totals.yearly)
                .forEach { (label, amount) ->
                    Row(Modifier.padding(vertical = 4.dp)) {
                        Text(
                            stringResource(label),
                            Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(Money.format(amount, currency))
                    }
                }
        }
    }
}

@Composable
private fun cuandoVence(subscription: Subscription): String {
    val month = subscription.dueMonth
    return if (month == null) {
        stringResource(R.string.cada_mes, subscription.dueDay)
    } else {
        stringResource(R.string.cada_anio, subscription.dueDay, monthName(month))
    }
}

@Composable
private fun Formulario(viewModel: SuscripcionesViewModel, data: SubscriptionsData, form: SubscriptionForm) {
    var discarding by rememberSaveable { mutableStateOf(false) }
    var deleting by rememberSaveable { mutableStateOf(false) }
    val avisos = LocalAvisos.current
    val created = stringResource(R.string.aviso_suscripcion_creada)
    val updated = stringResource(R.string.aviso_suscripcion_actualizada)
    val deleted = stringResource(R.string.aviso_suscripcion_eliminada)
    val editing = form.id.isNotEmpty()

    fun close() {
        if (viewModel.dirty) discarding = true else viewModel.close()
    }

    fun save(confirmed: Boolean) {
        viewModel.save(confirmed) { avisos.cambio((if (editing) updated else created).format(it.name)) }
    }

    BackHandler(onBack = ::close)

    Column(Modifier.fillMaxSize()) {
        Encabezado(if (editing) R.string.editar_suscripcion else R.string.nueva_suscripcion, ::close)
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = form.name,
                onValueChange = { viewModel.update { copy(name = it) } },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.nombre_categoria)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoMonto(
                    value = form.amount,
                    onValueChange = { viewModel.update { copy(amount = it) } },
                    currency = form.currency,
                    modifier = Modifier.weight(1f),
                )
                val names = Currency.entries.associateWith { nombreMoneda(it) }
                ListaDesplegable(
                    options = Currency.entries,
                    selected = form.currency,
                    label = { names.getValue(it) },
                    onSelect = { viewModel.update { copy(currency = it) } },
                )
            }
            if (form.amount.isNotEmpty()) {
                val error = when (Money.parse(form.amount)) {
                    null -> R.string.error_formato
                    0L -> R.string.error_cero
                    else -> null
                }
                if (error != null) {
                    Text(
                        stringResource(error),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            Titulo(R.string.frecuencia)
            val frequencies = mapOf(
                Frequency.MENSUAL to stringResource(R.string.mensual),
                Frequency.ANUAL to stringResource(R.string.anual),
            )
            ListaDesplegable(
                options = Frequency.entries,
                selected = form.frequency,
                label = { frequencies.getValue(it) },
                onSelect = { viewModel.update { copy(frequency = it) } },
            )

            Titulo(R.string.dia_de_cobro)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ListaDesplegable(
                    options = (1..31).toList(),
                    selected = form.dueDay,
                    label = { it.toString() },
                    onSelect = { viewModel.update { copy(dueDay = it) } },
                )
                if (form.frequency == Frequency.ANUAL) {
                    ListaDesplegable(
                        options = (1..12).toList(),
                        selected = form.dueMonth,
                        label = ::monthName,
                        onSelect = { viewModel.update { copy(dueMonth = it) } },
                    )
                }
            }

            Titulo(R.string.categoria)
            val categories = data.categories
                .filter { it.kind == CategoryKind.GASTO && !SystemCategories.isAdjustment(it.id) }
                .sortedBy { it.id == SystemCategories.EXPENSE_OTHERS }
            val categoryNames = categories.associate { it.id to it.name }
            ListaDesplegable(
                options = categories.map { it.id },
                selected = form.categoryId,
                label = { categoryNames[it].orEmpty() },
                onSelect = { viewModel.update { copy(categoryId = it) } },
            )

            Titulo(R.string.paga_con)
            val places = Place.entries.associateWith { nombreLugar(it) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ListaDesplegable(
                    options = Place.entries,
                    selected = form.place,
                    label = { places.getValue(it) },
                    onSelect = viewModel::selectPlace,
                )
                if (form.place == Place.MERCADO_PAGO) {
                    val methods = mapOf(
                        Method.TRANSFERENCIA to stringResource(R.string.transferencia),
                        Method.QR to stringResource(R.string.qr),
                    )
                    ListaDesplegable(
                        options = methods.keys.toList(),
                        selected = form.method,
                        label = { methods[it].orEmpty() },
                        onSelect = { viewModel.update { copy(method = it) } },
                    )
                }
            }

            if (editing) {
                TextButton(onClick = { deleting = true }) {
                    Text(stringResource(R.string.eliminar), color = MaterialTheme.colorScheme.error)
                }
            }
        }
        BotonPrincipal(
            stringResource(R.string.guardar),
            // Sin cambios no se reescribe la suscripción.
            onClick = { if (editing && !viewModel.dirty) viewModel.close() else save(false) },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            enabled = form.canSave,
        )
    }

    if (discarding) {
        DialogoDescartar(
            onDiscard = {
                discarding = false
                viewModel.close()
            },
            onKeep = { discarding = false },
        )
    }
    if (deleting) {
        DialogoConfirmar(
            title = stringResource(R.string.eliminar_suscripcion_titulo),
            text = stringResource(R.string.eliminar_suscripcion_texto),
            confirm = stringResource(R.string.eliminar),
            cancel = stringResource(R.string.cancelar),
            onConfirm = {
                deleting = false
                viewModel.delete { avisos.cambio(deleted.format(it)) }
            },
            onCancel = { deleting = false },
        )
    }
    if (viewModel.confirmingDiscard) {
        DialogoConfirmar(
            title = stringResource(R.string.cambiar_frecuencia_titulo),
            text = stringResource(R.string.cambiar_frecuencia_texto),
            confirm = stringResource(R.string.guardar),
            cancel = stringResource(R.string.cancelar),
            onConfirm = { save(true) },
            onCancel = viewModel::dismissDiscard,
        )
    }
}

@Composable
private fun Titulo(@StringRes text: Int) {
    Text(
        stringResource(text),
        modifier = Modifier.padding(top = 8.dp),
        style = MaterialTheme.typography.titleMedium,
    )
}
