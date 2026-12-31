package com.financetracker.data

import android.content.Context
import androidx.core.content.edit
import com.financetracker.domain.HomeLayout

/** Preferencias de Inicio: quedan fuera de la base y del archivo exportado. */
class PreferenciasInicio(context: Context) {
    private val preferences = context.getSharedPreferences("inicio", Context.MODE_PRIVATE)

    var saldosOcultos: Boolean
        get() = preferences.getBoolean(SALDOS_OCULTOS, false)
        set(value) = preferences.edit { putBoolean(SALDOS_OCULTOS, value) }

    var widgets: HomeLayout
        get() = HomeLayout.of(
            preferences.getString(ORDEN, null)?.split(',').orEmpty(),
            preferences.getStringSet(OCULTOS, null).orEmpty(),
        )
        set(value) = preferences.edit {
            putString(ORDEN, value.order.joinToString(",") { it.name })
            putStringSet(OCULTOS, value.hidden.map { it.name }.toSet())
        }

    private companion object {
        const val SALDOS_OCULTOS = "saldos_ocultos"
        const val ORDEN = "orden_widgets"
        const val OCULTOS = "widgets_ocultos"
    }
}
