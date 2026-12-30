package com.financetracker.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.financetracker.R
import com.financetracker.data.FinanceRepository
import com.financetracker.ui.theme.FinanceColors
import kotlinx.serialization.Serializable

@Serializable
data object Inicio

@Serializable
data object Historial

@Serializable
data object Carga

@Composable
fun AppNavigation(repository: FinanceRepository) {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val destination = entry?.destination
    val snackbarHost = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val undoLabel = stringResource(R.string.deshacer)
    val avisos = remember(repository) { Avisos(snackbarHost, scope, undoLabel) { repository.undo() } }

    fun openTab(route: Any) {
        navController.navigate(route) {
            popUpTo(Inicio) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    CompositionLocalProvider(LocalAvisos provides avisos) {
        Scaffold(
            bottomBar = {
                if (destination != null && !destination.hasRoute<Carga>()) {
                    BottomBar(
                        inHistory = destination.hasRoute<Historial>(),
                        onHome = { openTab(Inicio) },
                        onHistory = { openTab(Historial) },
                        onAdd = { navController.navigate(Carga) { launchSingleTop = true } },
                    )
                }
            },
            snackbarHost = {
                SnackbarHost(snackbarHost) {
                    Snackbar(
                        snackbarData = it,
                        shape = MaterialTheme.shapes.medium,
                        containerColor = FinanceColors.snackbar,
                        contentColor = FinanceColors.onSnackbar,
                        actionColor = FinanceColors.snackbarAction,
                    )
                }
            },
        ) { padding ->
            NavHost(navController, startDestination = Inicio, Modifier.fillMaxSize().padding(padding)) {
                composable<Inicio> { ScreenHeader(R.string.inicio) }
                composable<Historial> { ScreenHeader(R.string.historial) }
                composable<Carga> {
                    ScreenHeader(R.string.nueva_transaccion, onBack = { navController.popBackStack() })
                }
            }
        }
    }
}

@Composable
private fun ScreenHeader(@StringRes title: Int, onBack: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_back), stringResource(R.string.volver))
            }
        }
        Text(
            stringResource(title),
            style = if (onBack == null) {
                MaterialTheme.typography.headlineMedium
            } else {
                MaterialTheme.typography.titleLarge
            },
        )
    }
}

@Composable
private fun BottomBar(inHistory: Boolean, onHome: () -> Unit, onHistory: () -> Unit, onAdd: () -> Unit) {
    Surface(
        modifier = Modifier.navigationBarsPadding().padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
        shape = MaterialTheme.shapes.extraLarge,
        color = FinanceColors.surface,
        border = BorderStroke(1.dp, FinanceColors.cardBorder),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Tab(R.drawable.ic_home, R.string.inicio, active = !inHistory, onHome, Modifier.weight(1f))
            FilledIconButton(onClick = onAdd, modifier = Modifier.size(64.dp), shape = CircleShape) {
                Icon(painterResource(R.drawable.ic_plus), stringResource(R.string.cargar), Modifier.size(32.dp))
            }
            Tab(R.drawable.ic_list, R.string.historial, active = inHistory, onHistory, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Tab(
    @DrawableRes icon: Int,
    @StringRes label: Int,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(MaterialTheme.shapes.large)
            .selectable(selected = active, role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = color)
        Text(stringResource(label), style = MaterialTheme.typography.labelMedium, color = color)
        Box(
            Modifier
                .padding(top = 2.dp)
                .width(32.dp)
                .height(3.dp)
                .clip(CircleShape)
                .background(if (active) color else FinanceColors.surface),
        )
    }
}
