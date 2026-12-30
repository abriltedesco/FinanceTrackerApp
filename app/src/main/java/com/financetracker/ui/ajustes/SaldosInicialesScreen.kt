package com.financetracker.ui.ajustes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.financetracker.R
import com.financetracker.ui.componentes.BotonPrincipal
import com.financetracker.ui.componentes.DialogoConfirmar
import com.financetracker.ui.componentes.DialogoDescartar
import com.financetracker.ui.componentes.Encabezado
import com.financetracker.ui.componentes.FormularioSaldos
import com.financetracker.ui.componentes.textosNegativos

@Composable
fun SaldosInicialesScreen(viewModel: SaldosInicialesViewModel, onClose: () -> Unit, onSaved: () -> Unit) {
    var discarding by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = viewModel.dirty) { discarding = true }
    LaunchedEffect(viewModel.saved) { if (viewModel.saved) onSaved() }

    Column(Modifier.fillMaxSize()) {
        Encabezado(R.string.saldos_iniciales, onBack = { if (viewModel.dirty) discarding = true else onClose() })
        if (!viewModel.loaded) return@Column
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            FormularioSaldos(viewModel.amounts) { account, text -> viewModel.amounts[account] = text }
        }
        BotonPrincipal(
            stringResource(R.string.guardar),
            onClick = { viewModel.save() },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            enabled = viewModel.dirty,
        )
    }

    if (discarding) {
        DialogoDescartar(onDiscard = onClose, onKeep = { discarding = false })
    }
    viewModel.warning?.let { negatives ->
        DialogoConfirmar(
            title = stringResource(R.string.guardar_igual),
            text = textosNegativos(negatives).joinToString(" "),
            confirm = stringResource(R.string.guardar),
            cancel = stringResource(R.string.cancelar),
            onConfirm = { viewModel.save(confirmed = true) },
            onCancel = viewModel::dismissWarning,
        )
    }
}
