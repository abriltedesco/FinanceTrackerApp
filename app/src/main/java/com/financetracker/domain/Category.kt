package com.financetracker.domain

data class Category(
    val id: String,
    val name: String,
    val kind: CategoryKind,
    val icon: String,
    val color: String,
    val system: Boolean,
    val updatedAt: Long = 0,
)
