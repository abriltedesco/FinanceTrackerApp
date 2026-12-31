package com.financetracker.ui.ajustes

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.financetracker.R
import com.financetracker.ui.componentes.Encabezado
import com.financetracker.ui.componentes.Tarjeta
import com.financetracker.ui.theme.FinanceColors

@Composable
fun AjustesScreen(
    onBack: () -> Unit,
    onFixBalance: () -> Unit,
    onInitialBalances: () -> Unit,
    onCategories: () -> Unit,
    onSubscriptions: () -> Unit,
    onSavingsGoal: () -> Unit,
    onCustomizeHome: () -> Unit,
    datos: DatosViewModel,
) {
    val export = elegirExportacion(datos)
    val import = elegirImportacion(datos)
    DialogoErrorDatos(datos)
    Column(Modifier.fillMaxSize()) {
        Encabezado(R.string.ajustes, onBack)
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Opcion(R.drawable.ic_wallet, R.string.corregir_saldos, R.string.corregir_saldos_ayuda, onFixBalance)
            Opcion(R.drawable.ic_money, R.string.saldos_iniciales, R.string.saldos_iniciales_ayuda, onInitialBalances)
            Opcion(R.drawable.ic_tag, R.string.categorias, R.string.categorias_ayuda, onCategories)
            Opcion(R.drawable.ic_calendar, R.string.suscripciones, R.string.suscripciones_ayuda, onSubscriptions)
            Opcion(R.drawable.ic_piggy, R.string.meta_de_ahorro, R.string.meta_ayuda, onSavingsGoal)
            Opcion(R.drawable.ic_pie, R.string.personalizar_inicio, R.string.personalizar_inicio_ayuda, onCustomizeHome)
                        Opcion(R.drawable.ic_up, R.string.exportar, R.string.exportar_ayuda, export)
                        Opcion(R.drawable.ic_down, R.string.importar, R.string.importar_ayuda, import)
        }
    }
}

@Composable
private fun Opcion(
    @DrawableRes icon: Int,
    @StringRes title: Int,
    @StringRes help: Int,
    onClick: () -> Unit,
) {
    Tarjeta(Modifier.clip(MaterialTheme.shapes.large).clickable(role = Role.Button, onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(painterResource(icon), contentDescription = null, tint = FinanceColors.primary)
            Column(Modifier.weight(1f)) {
                Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(help),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                painterResource(R.drawable.ic_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
