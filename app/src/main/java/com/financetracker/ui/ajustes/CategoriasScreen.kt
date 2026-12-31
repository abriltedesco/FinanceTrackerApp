package com.financetracker.ui.ajustes

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.financetracker.R
import com.financetracker.domain.Category
import com.financetracker.domain.CategoryKind
import com.financetracker.ui.LocalAvisos
import com.financetracker.ui.componentes.BotonPrincipal
import com.financetracker.ui.componentes.CirculoCategoria
import com.financetracker.ui.componentes.DialogoCategoria
import com.financetracker.ui.componentes.DialogoConfirmar
import com.financetracker.ui.componentes.Encabezado
import com.financetracker.ui.componentes.Tarjeta

@Composable
fun CategoriasScreen(viewModel: CategoriasViewModel, onBack: () -> Unit) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    var creating by rememberSaveable { mutableStateOf(false) }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    var deletingId by rememberSaveable { mutableStateOf<String?>(null) }

    val avisos = LocalAvisos.current
    val created = stringResource(R.string.aviso_categoria_creada)
    val updated = stringResource(R.string.aviso_categoria_actualizada)
    val deleted = stringResource(R.string.aviso_categoria_eliminada)

    Column(Modifier.fillMaxSize()) {
        Encabezado(R.string.categorias, onBack)
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Grupo(R.string.gastos, categories.filter { it.kind == CategoryKind.GASTO }, { editingId = it }) {
                deletingId = it
            }
            Grupo(R.string.ingresos, categories.filter { it.kind == CategoryKind.INGRESO }, { editingId = it }) {
                deletingId = it
            }
        }
        BotonPrincipal(
            stringResource(R.string.nueva_categoria),
            onClick = { creating = true },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
    }

    if (creating) {
        DialogoCategoria(
            categories = categories,
            initial = null,
            kind = CategoryKind.GASTO,
            chooseKind = true,
            onSave = { name, kind, icon, color ->
                creating = false
                viewModel.create(name, kind, icon, color) { avisos.cambio(created.format(it.name)) }
            },
            onDismiss = { creating = false },
        )
    }
    categories.find { it.id == editingId }?.let { category ->
        DialogoCategoria(
            categories = categories,
            initial = category,
            kind = category.kind,
            chooseKind = false,
            onSave = { name, _, icon, color ->
                editingId = null
                viewModel.update(category.id, name, icon, color) { avisos.cambio(updated.format(it.name)) }
            },
            onDismiss = { editingId = null },
        )
    }
    categories.find { it.id == deletingId }?.let { category ->
        DialogoConfirmar(
            title = stringResource(R.string.eliminar_categoria_titulo),
            text = stringResource(R.string.eliminar_categoria_texto, category.name),
            confirm = stringResource(R.string.eliminar),
            cancel = stringResource(R.string.cancelar),
            onConfirm = {
                deletingId = null
                viewModel.delete(category) { avisos.cambio(deleted.format(it.name)) }
            },
            onCancel = { deletingId = null },
        )
    }
}

@Composable
private fun Grupo(
    @StringRes title: Int,
    categories: List<Category>,
    onEdit: (String) -> Unit,
    onDelete: (String) -> Unit,
) {
    Tarjeta {
        Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
        categories.forEach { category ->
            val edit = if (category.system) {
                Modifier
            } else {
                Modifier.clickable(
                    onClickLabel = stringResource(R.string.editar_categoria),
                    role = Role.Button,
                ) { onEdit(category.id) }
            }
            Row(
                modifier = edit.heightIn(min = 56.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CirculoCategoria(category.icon, category.color)
                Text(category.name, Modifier.weight(1f))
                if (category.system) {
                    Text(
                        stringResource(R.string.categoria_fija),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    TextButton(onClick = { onDelete(category.id) }) {
                        Text(stringResource(R.string.eliminar), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
