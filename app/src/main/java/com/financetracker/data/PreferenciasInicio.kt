package com.financetracker.data

import android.content.Context
import androidx.core.content.edit

/** Preferencias de Inicio: quedan fuera de la base y del archivo exportado. */
class PreferenciasInicio(context: Context) {
    private val preferences = context.getSharedPreferences("inicio", Context.MODE_PRIVATE)

    var saldosOcultos: Boolean
        get() = preferences.getBoolean(SALDOS_OCULTOS, false)
        set(value) = preferences.edit { putBoolean(SALDOS_OCULTOS, value) }

    private companion object {
        const val SALDOS_OCULTOS = "saldos_ocultos"
    }
}
