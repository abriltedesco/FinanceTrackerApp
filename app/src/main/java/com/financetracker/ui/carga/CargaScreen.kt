package com.financetracker.ui.carga

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.financetracker.R
import com.financetracker.domain.Account
import com.financetracker.domain.Category
import com.financetracker.domain.CategoryKind
import com.financetracker.domain.Currency
import com.financetracker.domain.Method
import com.financetracker.domain.Money
import com.financetracker.domain.Movement
import com.financetracker.domain.MovementType
import com.financetracker.domain.Place
import com.financetracker.domain.Pocket
import com.financetracker.domain.SystemCategories
import com.financetracker.ui.LocalAvisos
import com.financetracker.ui.componentes.CampoMonto
import com.financetracker.ui.componentes.DialogoCategoria
import com.financetracker.ui.componentes.DialogoConfirmar
import com.financetracker.ui.componentes.DialogoDescartar
import com.financetracker.ui.componentes.Encabezado
import com.financetracker.ui.componentes.ListaDesplegable
import com.financetracker.ui.componentes.iconoDe
import com.financetracker.ui.componentes.nombreCuenta
import com.financetracker.ui.componentes.nombreLugar
import com.financetracker.ui.componentes.nombreMoneda
import com.financetracker.ui.componentes.textoAmpliado
import com.financetracker.ui.componentes.textosNegativos
import com.financetracker.ui.theme.FinanceColors
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy • HH:mm")

@Composable
fun CargaScreen(
    viewModel: CargaViewModel,
    onClose: () -> Unit,
    onSaved: (Movement) -> Unit,
    onDeleted: (Movement) -> Unit,
) {
    var discarding by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = viewModel.dirty) { discarding = true }
    LaunchedEffect(viewModel.saved) { viewModel.saved?.let(onSaved) }
    LaunchedEffect(viewModel.deleted) { viewModel.deleted?.let(onDeleted) }
    LaunchedEffect(viewModel.missing) { if (viewModel.missing) onClose() }

    Column(Modifier.fillMaxSize()) {
        Encabezado(
            if (viewModel.editing) R.string.editar_movimiento else R.string.nueva_transaccion,
            onBack = { if (viewModel.dirty) discarding = true else onClose() },
        ) {
            if (viewModel.editing) {
                TextButton(onClick = viewModel::requestDelete) {
                    Text(stringResource(R.string.eliminar), color = MaterialTheme.colorScheme.error)
                }
            }
        }
        viewModel.form?.let { Formulario(viewModel, it, onClose) }
    }

    if (discarding) {
        DialogoDescartar(onDiscard = onClose, onKeep = { discarding = false })
    }
    viewModel.warning?.let { warning ->
        val savings = if (warning.fromSavings) stringResource(R.string.sale_de_ahorro) else null
        val negatives = textosNegativos(warning.negatives)
        DialogoConfirmar(
            title = stringResource(R.string.guardar_igual),
            text = (listOfNotNull(savings) + negatives).joinToString(" "),
            confirm = stringResource(R.string.guardar),
            cancel = stringResource(R.string.cancelar),
            onConfirm = { viewModel.save(confirmed = true) },
            onCancel = viewModel::dismissWarning,
        )
    }
    viewModel.deleteRequest?.let { request ->
        val detail = stringResource(R.string.eliminar_texto)
        val negatives = textosNegativos(request.negatives)
        DialogoConfirmar(
            title = stringResource(R.string.eliminar_titulo),
            text = (listOf(detail) + negatives).joinToString(" "),
            confirm = stringResource(R.string.eliminar),
            cancel = stringResource(R.string.cancelar),
            onConfirm = viewModel::delete,
            onCancel = viewModel::dismissDelete,
        )
    }
}

@Composable
private fun ColumnScope.Formulario(viewModel: CargaViewModel, form: CargaForm, onClose: () -> Unit) {
    // Al editar, lo que no está en su valor habitual se muestra desplegado.
    var expanded by rememberSaveable {
        mutableStateOf(viewModel.editing && (form.pocket == Pocket.AHORRO || form.method == Method.QR))
    }
    var pickingDate by rememberSaveable { mutableStateOf(false) }
    var creatingCategory by rememberSaveable { mutableStateOf(false) }
    val avisos = LocalAvisos.current
    val categoryCreated = stringResource(R.string.aviso_categoria_creada)
    var focused by rememberSaveable { mutableStateOf(viewModel.editing) }
    val amountFocus = remember { FocusRequester() }
    val expense = form.type == MovementType.GASTO

    LaunchedEffect(Unit) {
        if (!focused) {
            amountFocus.requestFocus()
            focused = true
        }
    }

    Column(
        modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CampoMonto(
                value = form.amount,
                onValueChange = { viewModel.update { copy(amount = it) } },
                currency = form.currency,
                modifier = Modifier.weight(1f).focusRequester(amountFocus),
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
            when (Money.parse(form.amount)) {
                null -> MensajeError(R.string.error_formato)
                0L -> MensajeError(R.string.error_cero)
            }
        }

        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonTipo(
                R.drawable.ic_down, R.string.gasto, FinanceColors.expense, expense,
                { viewModel.selectType(MovementType.GASTO) }, Modifier.weight(1f),
            )
            BotonTipo(
                R.drawable.ic_up, R.string.ingreso, FinanceColors.income, form.type == MovementType.INGRESO,
                { viewModel.selectType(MovementType.INGRESO) }, Modifier.weight(1f),
            )
            BotonTipo(
                R.drawable.ic_swap, R.string.mover, FinanceColors.saving, form.type == MovementType.PROPIO,
                { viewModel.selectType(MovementType.PROPIO) }, Modifier.weight(1f),
            )
        }

        if (form.type == MovementType.PROPIO) {
            Titulo(R.string.desde, Modifier.padding(top = 8.dp))
            ListaDeCuentas(form.from, form.currency) { viewModel.update { copy(from = it) } }
            Titulo(R.string.hacia)
            ListaDeCuentas(form.to, form.currency) { viewModel.update { copy(to = it) } }
            if (form.sameOriginAndDestination) MensajeError(R.string.error_mismo_destino)
        } else {
            // En un ingreso en efectivo no hay nada más para elegir: el medio es automático.
            // Un ajuste además puede entrar al ahorro.
            val choosesPocket = expense || SystemCategories.isAdjustment(form.categoryId)
            val extras = choosesPocket || form.place == Place.MERCADO_PAGO
            Row(Modifier.heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                Titulo(if (expense) R.string.paga_con else R.string.entro_en, Modifier.weight(1f))
                if (extras) {
                    TextButton(onClick = { expanded = !expanded }) {
                        Text(stringResource(if (expanded) R.string.ver_menos else R.string.ver_mas))
                    }
                }
            }
            val places = Place.entries.associateWith { nombreLugar(it) }
            ListaDesplegable(
                options = Place.entries,
                selected = form.place,
                label = { places.getValue(it) },
                onSelect = viewModel::selectPlace,
            )
            if (expanded && choosesPocket) {
                Titulo(if (expense) R.string.sale_de else R.string.apartado)
                val pockets = mapOf(
                    Pocket.DISPONIBLE to stringResource(R.string.disponible),
                    Pocket.AHORRO to stringResource(R.string.ahorro),
                )
                ListaDesplegable(
                    options = Pocket.entries,
                    selected = form.pocket,
                    label = { pockets.getValue(it) },
                    onSelect = { viewModel.update { copy(pocket = it) } },
                )
            }
            if (expanded && form.place == Place.MERCADO_PAGO) {
                Titulo(R.string.medio)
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

            Titulo(R.string.categoria, Modifier.padding(top = 8.dp))
            Categorias(viewModel.categoriesFor(form.type), form.categoryId) {
                viewModel.update { copy(categoryId = it) }
            }
            val others = form.categoryId == SystemCategories.EXPENSE_OTHERS ||
                form.categoryId == SystemCategories.INCOME_OTHERS
            if (others) {
                TextButton(onClick = { creatingCategory = true }) {
                    Icon(painterResource(R.drawable.ic_plus), contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.nueva_categoria))
                }
            }
        }

        Campo(R.drawable.ic_calendar, Modifier.clickable(role = Role.Button) { pickingDate = true }) {
            Text(
                stringResource(R.string.fecha),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(dateFormat.format(Instant.ofEpochMilli(form.occurredAt).atZone(ZoneId.systemDefault())))
        }
        if (viewModel.futureDate) MensajeError(R.string.error_fecha)

        if (form.type != MovementType.PROPIO) {
            CampoTexto(
                R.drawable.ic_person,
                if (expense) R.string.a_quien else R.string.de_quien,
                form.counterparty,
            ) { viewModel.update { copy(counterparty = it) } }
        }
        CampoTexto(R.drawable.ic_note, R.string.nota, form.note) { viewModel.update { copy(note = it) } }
    }

    Button(
        // Sin cambios no se reescribe el movimiento.
        onClick = { if (viewModel.editing && !viewModel.dirty) onClose() else viewModel.save() },
        enabled = viewModel.canSave,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).heightIn(min = 56.dp),
        colors = ButtonDefaults.buttonColors(
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
            disabledContentColor = MaterialTheme.colorScheme.onPrimary,
        ),
    ) {
        Icon(painterResource(R.drawable.ic_check), contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.guardar))
    }

    if (creatingCategory) {
        DialogoCategoria(
            categories = viewModel.categories,
            initial = null,
            kind = if (expense) CategoryKind.GASTO else CategoryKind.INGRESO,
            chooseKind = false,
            onSave = { name, _, icon, color ->
                creatingCategory = false
                viewModel.createCategory(name, icon, color) { avisos.cambio(categoryCreated.format(it.name)) }
            },
            onDismiss = { creatingCategory = false },
        )
    }
    if (pickingDate) {
        SelectorFecha(
            value = form.occurredAt,
            onSelect = {
                pickingDate = false
                viewModel.update { copy(occurredAt = it) }
            },
            onDismiss = { pickingDate = false },
        )
    }
}

@Composable
private fun ListaDeCuentas(
    selected: Pair<Place, Pocket>,
    currency: Currency,
    onSelect: (Pair<Place, Pocket>) -> Unit,
) {
    val options = Pocket.entries.flatMap { pocket -> Place.entries.map { it to pocket } }
    val names = options.associateWith { (place, pocket) -> nombreCuenta(Account(place, pocket, currency)) }
    ListaDesplegable(options = options, selected = selected, label = { names.getValue(it) }, onSelect = onSelect)
}

@Composable
private fun Titulo(@StringRes text: Int, modifier: Modifier = Modifier) {
    Text(stringResource(text), modifier = modifier, style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun MensajeError(@StringRes text: Int) {
    Text(
        stringResource(text),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
    )
}

@Composable
private fun BotonTipo(
    @DrawableRes icon: Int,
    @StringRes label: Int,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .heightIn(min = 64.dp)
            .clip(MaterialTheme.shapes.large)
            .background(if (selected) color.copy(alpha = 0.16f) else Color.Transparent)
            .border(1.dp, if (selected) color else FinanceColors.line, MaterialTheme.shapes.large)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = color)
        Text(
            stringResource(label),
            style = if (selected) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (selected) color else FinanceColors.text,
        )
    }
}

@Composable
private fun Categorias(categories: List<Category>, selected: String, onSelect: (String) -> Unit) {
    val columns = if (textoAmpliado()) 2 else 4
    categories.chunked(columns).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEach { category ->
                val active = category.id == selected
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(MaterialTheme.shapes.medium)
                        .selectable(selected = active, role = Role.RadioButton) { onSelect(category.id) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        Modifier
                            .size(48.dp)
                            .background(if (active) FinanceColors.primary else FinanceColors.surface2, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painterResource(iconoDe(category.icon)),
                            contentDescription = null,
                            tint = if (active) FinanceColors.onPrimary else FinanceColors.text,
                        )
                    }
                    Text(
                        category.name,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun Campo(@DrawableRes icon: Int, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(FinanceColors.surface)
            .border(1.dp, FinanceColors.line, MaterialTheme.shapes.medium)
            .then(modifier)
            .heightIn(min = 56.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(Modifier.weight(1f)) { content() }
    }
}

@Composable
private fun CampoTexto(
    @DrawableRes icon: Int,
    @StringRes label: Int,
    value: String,
    onValueChange: (String) -> Unit,
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        decorationBox = { input ->
            Campo(icon) {
                Text(
                    stringResource(label),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Box {
                    if (value.isEmpty()) {
                        Text(stringResource(R.string.opcional), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    input()
                }
            }
        },
    )
}
