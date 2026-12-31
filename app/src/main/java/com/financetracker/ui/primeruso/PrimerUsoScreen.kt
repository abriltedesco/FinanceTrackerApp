package com.financetracker.ui.primeruso

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.financetracker.R
import com.financetracker.ui.ajustes.DatosViewModel
import com.financetracker.ui.ajustes.DialogoErrorDatos
import com.financetracker.ui.ajustes.elegirImportacion
import com.financetracker.ui.componentes.BotonPrincipal
import com.financetracker.ui.componentes.DialogoDescartar
import com.financetracker.ui.componentes.FormularioSaldos

@Composable
fun PrimerUsoScreen(viewModel: PrimerUsoViewModel, datos: DatosViewModel) {
    var discarding by rememberSaveable { mutableStateOf(false) }
    val activity = LocalActivity.current
    val import = elegirImportacion(datos)

    BackHandler(enabled = viewModel.dirty) { discarding = true }
    DialogoErrorDatos(datos)

    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.safeDrawingPadding().imePadding().padding(horizontal = 16.dp)) {
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(stringResource(R.string.primer_uso_titulo), style = MaterialTheme.typography.headlineMedium)
                Text(
                    stringResource(R.string.primer_uso_ayuda),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FormularioSaldos(viewModel.amounts) { account, text -> viewModel.amounts[account] = text }
            }
            BotonPrincipal(
                stringResource(R.string.empezar),
                onClick = viewModel::start,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            TextButton(
                onClick = import,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(bottom = 8.dp),
            ) {
                Text(stringResource(R.string.importar_archivo))
            }
        }
    }

    if (discarding) {
        DialogoDescartar(onDiscard = { activity?.finish() }, onKeep = { discarding = false })
    }
}
