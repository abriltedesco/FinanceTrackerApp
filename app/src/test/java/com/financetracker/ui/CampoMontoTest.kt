package com.financetracker.ui

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.financetracker.ui.componentes.PuntosDeMiles
import com.financetracker.ui.componentes.limpiarMonto
import org.junit.Assert.assertEquals
import org.junit.Test

class CampoMontoTest {
    private fun shown(text: String) = PuntosDeMiles.filter(AnnotatedString(text)).text.text

    private fun typed(text: String, cursor: Int = text.length) =
        limpiarMonto(TextFieldValue(text, TextRange(cursor)))

    @Test
    fun `agrega puntos de miles sin tocar los centavos`() {
        assertEquals("", shown(""))
        assertEquals("100", shown("100"))
        assertEquals("1.000", shown("1000"))
        assertEquals("1.000,5", shown("1000,5"))
        assertEquals("1.234.567,89", shown("1234567,89"))
    }

    @Test
    fun `ignora los puntos escritos, las letras y la segunda coma`() {
        assertEquals("1000", typed("1.000").text)
        assertEquals("12", typed("1a2-").text)
        assertEquals("1,23", typed("1,2,3").text)
    }

    @Test
    fun `admite hasta dos decimales y doce enteros`() {
        assertEquals("1,23", typed("1,234").text)
        assertEquals("999999999999", typed("9999999999999").text)
    }

    @Test
    fun `quita ceros a la izquierda y completa el cero antes de la coma`() {
        assertEquals("5", typed("05").text)
        assertEquals("0", typed("00").text)
        assertEquals("0,5", typed(",5").text)
        assertEquals(TextRange(2), typed(",").selection)
    }

    @Test
    fun `el cursor no salta al ignorar un caracter`() {
        val result = typed("12.34", cursor = 3)

        assertEquals("1234", result.text)
        assertEquals(TextRange(2), result.selection)
    }

    @Test
    fun `la posicion del cursor acompaña a los puntos`() {
        val mapping = PuntosDeMiles.filter(AnnotatedString("1234567")).offsetMapping

        // 1234567 se ve 1.234.567
        assertEquals(listOf(0, 1, 3, 4, 5, 7, 8, 9), (0..7).map(mapping::originalToTransformed))
        assertEquals(listOf(0, 1, 1, 2, 3, 4, 4, 5, 6, 7), (0..9).map(mapping::transformedToOriginal))
    }
}
