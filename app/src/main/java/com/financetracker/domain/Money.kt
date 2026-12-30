package com.financetracker.domain

import java.math.BigDecimal
import kotlin.math.absoluteValue

/** Los montos son siempre centavos en un [Long]; nunca números con coma flotante. */
object Money {
    const val MAX_MINOR = 99_999_999_999_999L

    private val pattern = Regex("""(\d{1,3}(\.\d{3})+|\d+)(,\d{0,2})?""")

    fun parse(text: String): Long? {
        val trimmed = text.trim()
        if (!pattern.matches(trimmed)) return null
        val minor = BigDecimal(trimmed.replace(".", "").replace(',', '.')).movePointRight(2)
        return if (minor <= BigDecimal.valueOf(MAX_MINOR)) minor.longValueExact() else null
    }

    fun isValidMovementAmount(minor: Long) = minor in 1..MAX_MINOR

    fun symbol(currency: Currency) = when (currency) {
        Currency.ARS -> "$"
        Currency.USD -> "US$"
    }

    fun format(minor: Long, currency: Currency): String {
        val sign = if (minor < 0) "-" else ""
        val absolute = minor.absoluteValue
        val integer = (absolute / 100).toString().reversed().chunked(3).joinToString(".").reversed()
        val cents = (absolute % 100).toString().padStart(2, '0')
        return "$sign${symbol(currency)} $integer,$cents"
    }
}
