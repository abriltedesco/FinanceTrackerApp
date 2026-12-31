package com.financetracker.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.financetracker.R
import com.financetracker.data.FinanceRepository
import com.financetracker.data.PreferenciasInicio
import com.financetracker.data.backup.BackupService
import com.financetracker.domain.Currency
import com.financetracker.domain.Money
import com.financetracker.domain.Movement
import com.financetracker.domain.MovementType
import com.financetracker.ui.ajustes.AjustesScreen
import com.financetracker.ui.ajustes.AvisoDatos
import com.financetracker.ui.ajustes.DatosViewModel
import com.financetracker.ui.componentes.textosNegativos
import com.financetracker.ui.ajustes.CategoriasScreen
import com.financetracker.ui.ajustes.CategoriasViewModel
import com.financetracker.ui.ajustes.PersonalizarInicioScreen
import com.financetracker.ui.ajustes.CorregirSaldoScreen
import com.financetracker.ui.ajustes.CorregirSaldoViewModel
import com.financetracker.ui.ajustes.MetaAhorroScreen
import com.financetracker.ui.ajustes.MetaAhorroViewModel
import com.financetracker.ui.ajustes.SaldosInicialesScreen
import com.financetracker.ui.ajustes.SaldosInicialesViewModel
import com.financetracker.ui.ajustes.SuscripcionesScreen
import com.financetracker.ui.ajustes.SuscripcionesViewModel
import com.financetracker.ui.carga.CargaScreen
import com.financetracker.ui.carga.CargaViewModel
import com.financetracker.ui.historial.HistorialScreen
import com.financetracker.ui.historial.HistorialViewModel
import com.financetracker.ui.inicio.InicioScreen
import com.financetracker.ui.inicio.InicioViewModel
import com.financetracker.ui.primeruso.PrimerUsoScreen
import com.financetracker.ui.primeruso.PrimerUsoViewModel
import com.financetracker.ui.theme.FinanceColors
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

@Serializable
data object Inicio

@Serializable
data object Historial

@Serializable
data class Carga(val movementId: String? = null)

@Serializable
data object Ajustes

@Serializable
data object CorregirSaldos

@Serializable
data object SaldosIniciales

@Serializable
data object Categorias

@Serializable
data object Suscripciones

@Serializable
data object MetaAhorro

@Serializable
data object PersonalizarInicio

@Composable
fun AppNavigation(repository: FinanceRepository, preferences: PreferenciasInicio) {
    val firstUseDone by remember(repository) { repository.initialBalances.map { it.isNotEmpty() } }
        .collectAsStateWithLifecycle(null)
    // Compartido: el aviso de una importación hecha en el primer uso se muestra ya en las secciones.
    val datos = viewModel { DatosViewModel(BackupService(repository, System::currentTimeMillis)) }
    when (firstUseDone) {
        // Todavía leyendo: sin esto el primer uso aparecería un instante en cada apertura.
        null -> Surface(Modifier.fillMaxSize()) {}
        false -> PrimerUsoScreen(viewModel { PrimerUsoViewModel(repository) }, datos)
        true -> Secciones(repository, preferences, datos)
    }
}

@Composable
private fun Secciones(repository: FinanceRepository, preferences: PreferenciasInicio, datos: DatosViewModel) {
    var currency by rememberSaveable { mutableStateOf(Currency.ARS) }
    val expenseLabel = stringResource(R.string.gasto)
    val incomeLabel = stringResource(R.string.ingreso)
    val transferLabel = stringResource(R.string.mover)
    val savedMessage = stringResource(R.string.aviso_movimiento)
    val editedMessage = stringResource(R.string.aviso_editado)
    val deletedMessage = stringResource(R.string.aviso_eliminado)
    val fixedMessage = stringResource(R.string.aviso_corregido)
    val initialBalancesMessage = stringResource(R.string.aviso_saldos_iniciales)
    fun describe(message: String, movement: Movement): String {
        val type = when (movement.type) {
            MovementType.GASTO -> expenseLabel
            MovementType.INGRESO -> incomeLabel
            MovementType.PROPIO -> transferLabel
        }
        return message.format(type, Money.format(movement.amountMinor, movement.currency))
    }
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val destination = entry?.destination
    val snackbarHost = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val undoLabel = stringResource(R.string.deshacer)
    val avisos = remember(repository) { Avisos(snackbarHost, scope, undoLabel) { repository.undo() } }

    datos.notice?.let { notice ->
        val message = when (notice) {
            AvisoDatos.Exportado -> stringResource(R.string.aviso_exportado)
            is AvisoDatos.Importado -> with(notice.result) {
                val counts = stringResource(R.string.aviso_importado, added, updated, unchanged)
                (listOf(counts) + textosNegativos(negatives)).joinToString("\n")
            }
        }
        LaunchedEffect(notice) {
            if (notice is AvisoDatos.Importado && notice.result.changed) {
                avisos.cambio(message)
            } else {
                avisos.informar(message)
            }
            datos.noticeShown()
        }
    }

    fun openTab(route: Any) {
        navController.navigate(route) {
            popUpTo(Inicio) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val inHistory = destination?.hasRoute<Historial>() == true
    val hasBottomBar = destination != null && (inHistory || destination.hasRoute<Inicio>())

    CompositionLocalProvider(LocalAvisos provides avisos) {
        Scaffold(
            bottomBar = {
                if (hasBottomBar) {
                    BottomBar(
                        inHistory = inHistory,
                        onHome = { openTab(Inicio) },
                        onHistory = { openTab(Historial) },
                        onAdd = { navController.navigate(Carga()) { launchSingleTop = true } },
                    )
                }
            },
            snackbarHost = {
                // Sin barra inferior, el aviso taparía el botón principal de la pantalla.
                val modifier = if (hasBottomBar) Modifier else Modifier.imePadding().padding(bottom = 72.dp)
                SnackbarHost(snackbarHost, modifier) {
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
            NavHost(
                navController,
                startDestination = Inicio,
                Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(),
            ) {
                composable<Inicio> {
                    InicioScreen(
                        viewModel { InicioViewModel(repository, preferences) },
                        currency,
                        onCurrencyChange = { currency = it },
                        onSettings = { navController.navigate(Ajustes) { launchSingleTop = true } },
                        onHistory = { openTab(Historial) },
                        onSavingsGoal = { navController.navigate(MetaAhorro) { launchSingleTop = true } },
                    )
                }
                composable<Historial> {
                    HistorialScreen(viewModel { HistorialViewModel(repository) }) {
                        navController.navigate(Carga(it.id)) { launchSingleTop = true }
                    }
                }
                composable<Carga> { carga ->
                    val movementId = carga.toRoute<Carga>().movementId
                    CargaScreen(
                        viewModel { CargaViewModel(repository, movementId) },
                        onClose = { navController.popBackStack() },
                        onSaved = {
                            if (movementId == null) {
                                currency = it.currency
                                navController.popBackStack<Inicio>(inclusive = false)
                                avisos.cambio(describe(savedMessage, it))
                            } else {
                                navController.popBackStack()
                                avisos.cambio(describe(editedMessage, it))
                            }
                        },
                        onDeleted = {
                            navController.popBackStack()
                            avisos.cambio(describe(deletedMessage, it))
                        },
                    )
                }
                composable<Ajustes> {
                    AjustesScreen(
                        onBack = { navController.popBackStack() },
                        onFixBalance = { navController.navigate(CorregirSaldos) { launchSingleTop = true } },
                        onInitialBalances = { navController.navigate(SaldosIniciales) { launchSingleTop = true } },
                        onCategories = { navController.navigate(Categorias) { launchSingleTop = true } },
                        onSubscriptions = { navController.navigate(Suscripciones) { launchSingleTop = true } },
                        onSavingsGoal = { navController.navigate(MetaAhorro) { launchSingleTop = true } },
                        onCustomizeHome = { navController.navigate(PersonalizarInicio) { launchSingleTop = true } },
                        datos = datos,
                    )
                }
                composable<Categorias> {
                    CategoriasScreen(viewModel { CategoriasViewModel(repository) }) { navController.popBackStack() }
                }
                composable<Suscripciones> {
                    SuscripcionesScreen(viewModel { SuscripcionesViewModel(repository) }) { navController.popBackStack() }
                }
                composable<MetaAhorro> {
                    MetaAhorroScreen(viewModel { MetaAhorroViewModel(repository) }) { navController.popBackStack() }
                }
                composable<PersonalizarInicio> {
                    PersonalizarInicioScreen(preferences) { navController.popBackStack() }
                }
                composable<CorregirSaldos> {
                    CorregirSaldoScreen(
                        viewModel { CorregirSaldoViewModel(repository, currency) },
                        onClose = { navController.popBackStack() },
                        onSaved = {
                            currency = it.currency
                            navController.popBackStack<Inicio>(inclusive = false)
                            avisos.cambio(fixedMessage.format(Money.format(it.amountMinor, it.currency)))
                        },
                    )
                }
                composable<SaldosIniciales> {
                    SaldosInicialesScreen(
                        viewModel { SaldosInicialesViewModel(repository) },
                        onClose = { navController.popBackStack() },
                        onSaved = {
                            navController.popBackStack<Inicio>(inclusive = false)
                            avisos.cambio(initialBalancesMessage)
                        },
                    )
                }
            }
        }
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
                .padding(top = 4.dp)
                .width(32.dp)
                .height(3.dp)
                .clip(CircleShape)
                .background(if (active) color else FinanceColors.surface),
        )
    }
}
