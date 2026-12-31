package com.financetracker.domain

enum class Widget(val hideable: Boolean = true) {
    DONDE,
    GASTOS,
    RESUMEN(hideable = false),
    POR_DIA,
    SEIS_MESES,
    AHORRO,
}

/** Orden y visibilidad de los widgets de Inicio. */
data class HomeLayout(val order: List<Widget> = Widget.entries, val hidden: Set<Widget> = emptySet()) {
    val visible: List<Widget> get() = order.filterNot { it in hidden }

    /** [offset] es -1 para subir y 1 para bajar. */
    fun move(widget: Widget, offset: Int): HomeLayout {
        val from = order.indexOf(widget)
        val to = from + offset
        if (to !in order.indices) return this
        return copy(order = order.toMutableList().apply { add(to, removeAt(from)) })
    }

    fun setVisible(widget: Widget, visible: Boolean): HomeLayout = when {
        visible -> copy(hidden = hidden - widget)
        widget.hideable -> copy(hidden = hidden + widget)
        else -> this
    }

    companion object {
        fun of(order: List<String>, hidden: Set<String>): HomeLayout {
            val saved = order.mapNotNull { name -> Widget.entries.find { it.name == name } }.distinct()
            return HomeLayout(
                order = saved + (Widget.entries - saved.toSet()),
                hidden = Widget.entries.filter { it.hideable && it.name in hidden }.toSet(),
            )
        }
    }
}
