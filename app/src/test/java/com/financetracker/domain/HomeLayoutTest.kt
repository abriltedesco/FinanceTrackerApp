package com.financetracker.domain

import com.financetracker.domain.Widget.AHORRO
import com.financetracker.domain.Widget.DONDE
import com.financetracker.domain.Widget.GASTOS
import com.financetracker.domain.Widget.POR_DIA
import com.financetracker.domain.Widget.RESUMEN
import com.financetracker.domain.Widget.SEIS_MESES
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeLayoutTest {
    @Test
    fun `por defecto se ven todos en el orden de la spec`() {
        assertEquals(listOf(DONDE, GASTOS, RESUMEN, POR_DIA, SEIS_MESES, AHORRO), HomeLayout().visible)
    }

    @Test
    fun `mover sube o baja un lugar sin salirse de la lista`() {
        val layout = HomeLayout().move(RESUMEN, -1)

        assertEquals(listOf(DONDE, RESUMEN, GASTOS, POR_DIA, SEIS_MESES, AHORRO), layout.order)
        assertEquals(HomeLayout(), HomeLayout().move(DONDE, -1))
        assertEquals(HomeLayout(), HomeLayout().move(AHORRO, 1))
    }

    @Test
    fun `ocultar y volver a mostrar conserva el lugar`() {
        val layout = HomeLayout().setVisible(GASTOS, false)

        assertEquals(listOf(DONDE, RESUMEN, POR_DIA, SEIS_MESES, AHORRO), layout.visible)
        assertEquals(HomeLayout(), layout.setVisible(GASTOS, true))
    }

    @Test
    fun `el resumen del mes se puede mover pero no ocultar`() {
        assertEquals(HomeLayout(), HomeLayout().setVisible(RESUMEN, false))
        assertEquals(HomeLayout(), HomeLayout.of(emptyList(), setOf("RESUMEN")))
    }

    @Test
    fun `lo guardado se completa con lo que falte y descarta lo desconocido`() {
        val layout = HomeLayout.of(listOf("AHORRO", "NO_EXISTE", "DONDE", "AHORRO"), setOf("DONDE", "OTRO"))

        assertEquals(listOf(AHORRO, DONDE, GASTOS, RESUMEN, POR_DIA, SEIS_MESES), layout.order)
        assertEquals(setOf(DONDE), layout.hidden)
    }
}
