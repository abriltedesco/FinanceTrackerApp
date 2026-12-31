package com.financetracker.ui.ajustes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.financetracker.R
import com.financetracker.data.PreferenciasInicio
import com.financetracker.domain.HomeLayout
import com.financetracker.ui.componentes.Encabezado
import com.financetracker.ui.componentes.Tarjeta
import com.financetracker.ui.inicio.nombreWidget

@Composable
fun PersonalizarInicioScreen(preferences: PreferenciasInicio, onBack: () -> Unit) {
    var layout by remember { mutableStateOf(preferences.widgets) }
    fun change(new: HomeLayout) {
        layout = new
        preferences.widgets = new
    }

    Column(Modifier.fillMaxSize()) {
        Encabezado(R.string.personalizar_inicio, onBack)
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            layout.order.forEachIndexed { index, widget ->
                val name = stringResource(nombreWidget(widget))
                val up = stringResource(R.string.subir, name)
                val down = stringResource(R.string.bajar, name)
                val show = stringResource(R.string.mostrar_widget, name)
                Tarjeta {
                    Row(Modifier.heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(name, style = MaterialTheme.typography.titleMedium)
                            if (!widget.hideable) {
                                Text(
                                    stringResource(R.string.siempre_visible),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        IconButton(onClick = { change(layout.move(widget, -1)) }, enabled = index > 0) {
                            Icon(painterResource(R.drawable.ic_chevron), up, Modifier.rotate(180f))
                        }
                        IconButton(
                            onClick = { change(layout.move(widget, 1)) },
                            enabled = index < layout.order.lastIndex,
                        ) {
                            Icon(painterResource(R.drawable.ic_chevron), down)
                        }
                        Switch(
                            checked = widget !in layout.hidden,
                            onCheckedChange = { change(layout.setVisible(widget, it)) },
                            modifier = Modifier.semantics { contentDescription = show },
                            enabled = widget.hideable,
                        )
                    }
                }
            }
        }
    }
}
