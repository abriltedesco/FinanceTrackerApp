package com.financetracker.domain

// Se guardan como texto en la base y en el archivo exportado: no renombrar valores.

enum class Place { EFECTIVO, MERCADO_PAGO }

enum class Pocket { DISPONIBLE, AHORRO }

enum class Currency { ARS, USD }

enum class MovementType { INGRESO, GASTO, PROPIO }

enum class Method { EFECTIVO, TRANSFERENCIA, QR }

enum class LoadMethod { MANUAL, SUSCRIPCION }

enum class Frequency { MENSUAL, ANUAL }

enum class Resolution { CONFIRMADO, OMITIDO }

enum class GoalType { MONTO, PORCENTAJE, SIN_META }

enum class CategoryKind { INGRESO, GASTO }
