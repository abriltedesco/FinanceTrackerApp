package com.financetracker.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.toColorInt
import com.financetracker.R
import com.financetracker.domain.Category
import com.financetracker.domain.CategoryKind
import com.financetracker.domain.CategoryNameError
import com.financetracker.domain.CategoryNames
import com.financetracker.ui.theme.FinanceColors

private val categoryIcons = listOf(
    "food", "cart", "cup", "bus", "car",
    "plane", "house", "bolt", "health", "paw",
    "game", "book", "shirt", "gift", "star",
    "work", "tag", "piggy",
)

private val categoryColors = listOf(
    "#FFB74D", "#4DD0E1", "#D7A98C", "#FFD54F", "#F48FB1",
    "#CE93D8", "#B0BEC5", "#AED581", "#4DB6AC", "#FF8A65",
)

private const val COLUMNS = 5

/** Alta de una categoría, o edición si viene [initial]. */
@Composable
fun DialogoCategoria(
    categories: List<Category>,
    initial: Category?,
    kind: CategoryKind,
    chooseKind: Boolean,
    onSave: (name: String, kind: CategoryKind, icon: String, color: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val startName = initial?.name.orEmpty()
    val startIcon = initial?.icon ?: categoryIcons.first()
    val startColor = initial?.color ?: categoryColors.first()
    var name by rememberSaveable { mutableStateOf(startName) }
    var selectedKind by rememberSaveable { mutableStateOf(kind) }
    var icon by rememberSaveable { mutableStateOf(startIcon) }
    var color by rememberSaveable { mutableStateOf(startColor) }
    var discarding by rememberSaveable { mutableStateOf(false) }

    if (discarding) {
        DialogoDescartar(onDiscard = onDismiss, onKeep = { discarding = false })
        return
    }

    val dirty = name != startName || selectedKind != kind || icon != startIcon || color != startColor
    val cancel = { if (dirty) discarding = true else onDismiss() }
    val error = CategoryNames.error(name, selectedKind, categories, initial?.id)

    AlertDialog(
        onDismissRequest = cancel,
        properties = DialogProperties(dismissOnClickOutside = false),
        title = {
            Text(
                stringResource(if (initial == null) R.string.nueva_categoria else R.string.editar_categoria),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
                if (chooseKind) {
                    val labels = mapOf(
                        CategoryKind.GASTO to stringResource(R.string.gasto),
                        CategoryKind.INGRESO to stringResource(R.string.ingreso),
                    )
                    Chips(
                        options = listOf(CategoryKind.GASTO, CategoryKind.INGRESO),
                        selected = selectedKind,
                        label = { labels.getValue(it) },
                        onSelect = { selectedKind = it },
                    )
                }
                val duplicate = error == CategoryNameError.DUPLICATE
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.nombre_categoria)) },
                    isError = duplicate,
                    supportingText = if (duplicate) {
                        { Text(stringResource(R.string.error_categoria_repetida)) }
                    } else {
                        null
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )
                Grilla(categoryColors) { index, option ->
                    val label = stringResource(R.string.color_numero, index + 1)
                    Opcion(option == color, label, Color(option.toColorInt()), { color = option }) {
                        if (option == color) {
                            Icon(
                                painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                tint = FinanceColors.onPrimary,
                            )
                        }
                    }
                }
                Grilla(categoryIcons) { index, option ->
                    val selected = option == icon
                    val label = stringResource(R.string.icono_numero, index + 1)
                    val background = if (selected) FinanceColors.primary else FinanceColors.background
                    Opcion(selected, label, background, { icon = option }) {
                        Icon(
                            painterResource(iconoDe(option)),
                            contentDescription = null,
                            tint = if (selected) FinanceColors.onPrimary else FinanceColors.text,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, selectedKind, icon, color) }, enabled = error == null) {
                Text(stringResource(R.string.guardar))
            }
        },
        dismissButton = { TextButton(onClick = cancel) { Text(stringResource(R.string.cancelar)) } },
    )
}

@Composable
private fun Grilla(options: List<String>, item: @Composable (Int, String) -> Unit) {
    options.withIndex().chunked(COLUMNS).forEach { row ->
        Row(Modifier.fillMaxWidth()) {
            row.forEach { (index, option) ->
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { item(index, option) }
            }
            repeat(COLUMNS - row.size) { Box(Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun Opcion(
    selected: Boolean,
    description: String,
    background: Color,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(background)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
