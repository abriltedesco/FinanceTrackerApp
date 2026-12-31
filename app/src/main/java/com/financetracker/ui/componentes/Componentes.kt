package com.financetracker.ui.componentes

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import com.financetracker.R
import com.financetracker.ui.theme.FinanceColors

/** Claves con las que se guardan los iconos de las categorías. */
private val icons = mapOf(
    "cash" to R.drawable.ic_cash,
    "phone" to R.drawable.ic_phone,
    "lock" to R.drawable.ic_lock,
    "wallet" to R.drawable.ic_wallet,
    "down" to R.drawable.ic_down,
    "up" to R.drawable.ic_up,
    "swap" to R.drawable.ic_swap,
    "home" to R.drawable.ic_home,
    "list" to R.drawable.ic_list,
    "plus" to R.drawable.ic_plus,
    "back" to R.drawable.ic_back,
    "chevron" to R.drawable.ic_chevron,
    "check" to R.drawable.ic_check,
    "undo" to R.drawable.ic_undo,
    "calendar" to R.drawable.ic_calendar,
    "person" to R.drawable.ic_person,
    "note" to R.drawable.ic_note,
    "qr" to R.drawable.ic_qr,
    "bank" to R.drawable.ic_bank,
    "pie" to R.drawable.ic_pie,
    "bars" to R.drawable.ic_bars,
    "trend" to R.drawable.ic_trend,
    "money" to R.drawable.ic_money,
    "food" to R.drawable.ic_food,
    "bus" to R.drawable.ic_bus,
    "house" to R.drawable.ic_house,
    "bolt" to R.drawable.ic_bolt,
    "health" to R.drawable.ic_health,
    "game" to R.drawable.ic_game,
    "dots" to R.drawable.ic_dots,
    "work" to R.drawable.ic_work,
    "tag" to R.drawable.ic_tag,
    "gift" to R.drawable.ic_gift,
    "car" to R.drawable.ic_car,
    "paw" to R.drawable.ic_paw,
    "book" to R.drawable.ic_book,
    "shirt" to R.drawable.ic_shirt,
    "cup" to R.drawable.ic_cup,
    "star" to R.drawable.ic_star,
    "plane" to R.drawable.ic_plane,
    "right" to R.drawable.ic_right,
    "eye" to R.drawable.ic_eye,
    "eyeOff" to R.drawable.ic_eye_off,
    "piggy" to R.drawable.ic_piggy,
    "all" to R.drawable.ic_all,
    "cart" to R.drawable.ic_cart,
    "filter" to R.drawable.ic_filter,
    "settings" to R.drawable.ic_settings,
)

/** Una clave desconocida (por ejemplo, de un archivo importado) muestra el icono de "Otros". */
@DrawableRes
fun iconoDe(key: String): Int = icons[key] ?: R.drawable.ic_dots

/** Con el texto ampliado, lo que va en columnas se apila para que no se corte. */
@Composable
fun textoAmpliado(): Boolean = LocalDensity.current.fontScale >= 1.3f

@Composable
fun Tarjeta(
    modifier: Modifier = Modifier,
    principal: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val gradient = if (principal) FinanceColors.mainCardGradient else FinanceColors.cardGradient
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(Brush.linearGradient(gradient))
            .border(1.dp, FinanceColors.cardBorder, MaterialTheme.shapes.large)
            .padding(16.dp),
        content = content,
    )
}

@Composable
fun <T> ListaDesplegable(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedButton(
            onClick = { open = true },
            modifier = Modifier.heightIn(min = 48.dp),
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
            contentPadding = PaddingValues(start = 12.dp, end = 8.dp),
        ) {
            Text(label(selected), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Icon(painterResource(R.drawable.ic_chevron), contentDescription = null, Modifier.padding(start = 8.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(label(option)) },
                    trailingIcon = if (option == selected) {
                        { Icon(painterResource(R.drawable.ic_check), contentDescription = null) }
                    } else {
                        null
                    },
                    onClick = {
                        open = false
                        onSelect(option)
                    },
                )
            }
        }
    }
}

@Composable
fun CirculoCategoria(icon: String, color: String, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    val tint = Color(color.toColorInt())
    Box(
        modifier = modifier
            .size(size)
            .background(tint.copy(alpha = 0.18f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(iconoDe(icon)), contentDescription = null, tint = tint)
    }
}

@Composable
fun <T> Chips(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    icon: ((T) -> Pair<Int, Color>)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val active = option == selected
            val background = if (active) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
            } else {
                FinanceColors.surface
            }
            val border = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .background(background)
                    .border(1.dp, border, CircleShape)
                    .selectable(selected = active, role = Role.Tab, onClick = { onSelect(option) }),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                icon?.invoke(option)?.let { (drawable, tint) ->
                    Icon(painterResource(drawable), contentDescription = null, Modifier.size(18.dp), tint = tint)
                }
                Text(
                    label(option),
                    style = if (active) {
                        MaterialTheme.typography.labelMedium.copy(fontWeight = MaterialTheme.typography.titleMedium.fontWeight)
                    } else {
                        MaterialTheme.typography.labelMedium
                    },
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
fun BotonPrincipal(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        colors = ButtonDefaults.buttonColors(
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
            disabledContentColor = MaterialTheme.colorScheme.onPrimary,
        ),
    ) {
        Text(text)
    }
}
