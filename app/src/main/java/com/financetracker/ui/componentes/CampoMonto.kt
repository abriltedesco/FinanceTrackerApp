package com.financetracker.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.financetracker.domain.Currency
import com.financetracker.domain.Money

private const val MAX_INTEGER_DIGITS = 12
private const val MAX_DECIMALS = 2

/**
 * Campo de monto de toda la app. [value] es el texto sin puntos de miles ("1234,5"),
 * listo para [Money.parse].
 */
@Composable
fun CampoMonto(
    value: String,
    onValueChange: (String) -> Unit,
    currency: Currency,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = MaterialTheme.typography.displaySmall,
) {
    var state by remember { mutableStateOf(TextFieldValue(value, TextRange(value.length))) }
    val field = if (state.text == value) state else TextFieldValue(value, TextRange(value.length))
    val style = textStyle.copy(color = MaterialTheme.colorScheme.onSurface)
    val placeholderColor = MaterialTheme.colorScheme.onSurfaceVariant

    BasicTextField(
        value = field,
        onValueChange = {
            val clean = limpiarMonto(it)
            state = clean
            if (clean.text != value) onValueChange(clean.text)
        },
        modifier = modifier.fillMaxWidth(),
        textStyle = style,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        visualTransformation = PuntosDeMiles,
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        decorationBox = { input ->
            Column {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(Money.symbol(currency), style = style)
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty()) Text("0", style = style.copy(color = placeholderColor))
                        input()
                    }
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(MaterialTheme.colorScheme.primary),
                )
            }
        },
    )
}

/** Deja solo dígitos y una coma, sin mover el cursor de donde estaba escribiendo la persona. */
fun limpiarMonto(value: TextFieldValue): TextFieldValue {
    val kept = StringBuilder()
    var cursor = 0
    var integers = 0
    var decimals = 0
    var hasComma = false
    value.text.forEachIndexed { index, char ->
        val accepted = when {
            char == ',' && !hasComma -> true.also { hasComma = true }
            char !in '0'..'9' -> false
            hasComma -> decimals++ < MAX_DECIMALS
            else -> integers++ < MAX_INTEGER_DIGITS
        }
        if (accepted) {
            kept.append(char)
            if (index < value.selection.end) cursor++
        }
    }

    val zeros = kept.takeWhile { it == '0' }.length
    val integerLength = kept.indexOf(",").let { if (it < 0) kept.length else it }
    // Si la parte entera es toda de ceros, queda uno.
    val removed = if (zeros == integerLength) maxOf(zeros - 1, 0) else zeros
    var text = kept.substring(removed)
    cursor = maxOf(cursor - removed, 0)
    if (text.startsWith(",")) {
        text = "0$text"
        cursor++
    }
    return TextFieldValue(text, TextRange(cursor))
}

/** Muestra los puntos de miles sin que formen parte del texto editado. */
object PuntosDeMiles : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val integerLength = raw.indexOf(',').let { if (it < 0) raw.length else it }
        // Posiciones del texto original antes de las que va un punto.
        val breaks = (1 until integerLength).filter { (integerLength - it) % 3 == 0 }
        val shown = buildString {
            raw.forEachIndexed { index, char ->
                if (index in breaks) append('.')
                append(char)
            }
        }
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int) = offset + breaks.count { it < offset }

            override fun transformedToOriginal(offset: Int) =
                offset - breaks.indices.count { breaks[it] + it < offset }
        }
        return TransformedText(AnnotatedString(shown), mapping)
    }
}
