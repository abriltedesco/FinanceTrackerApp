package com.financetracker.domain

import java.text.Normalizer
import java.util.Locale

data class Category(
    val id: String,
    val name: String,
    val kind: CategoryKind,
    val icon: String,
    val color: String,
    val system: Boolean,
    val updatedAt: Long = 0,
)

enum class CategoryNameError { EMPTY, DUPLICATE }

object CategoryNames {
    // Solo tildes y diéresis: la ñ es otra letra.
    private val accents = Regex("[\\u0300\\u0301\\u0302\\u0308]")

    private fun key(name: String) = Normalizer.normalize(name.trim(), Normalizer.Form.NFD)
        .replace(accents, "")
        .lowercase(Locale.ROOT)

    /** [ownId] es la categoría que se está renombrando, que puede conservar su nombre. */
    fun error(name: String, kind: CategoryKind, categories: List<Category>, ownId: String? = null): CategoryNameError? {
        val key = key(name)
        return when {
            key.isEmpty() -> CategoryNameError.EMPTY
            categories.any { it.kind == kind && it.id != ownId && key(it.name) == key } -> CategoryNameError.DUPLICATE
            else -> null
        }
    }
}
