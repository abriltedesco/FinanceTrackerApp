# Implementation Plan: Saldos y movimientos con carga manual

**Branch**: `001-saldos-carga-manual` | **Date**: 2026-12-27 | **Spec**: [spec.md](./spec.md)

## Summary

App Android personal para saber cuánta plata hay en Efectivo y Mercado Pago, cuánta está disponible
y cuánta ahorrada, y en qué se usa, con suscripciones y gastos fijos, una meta de ahorro mensual e
Inicio personalizable. Se construye en Kotlin con Jetpack Compose y una base de datos local. Los
saldos se calculan a partir de los movimientos, los montos son enteros en centavos y la app no tiene
permiso de internet.

## Fuentes de diseño

- **Comportamiento**: manda la [spec](./spec.md). Lo que esté en ella y no en la maqueta se
  implementa igual.
- **Estética**: manda la [maqueta](./mockups/inicio-carga.html), siempre, también en pantallas y
  elementos que no aparecen en ella. Sus valores están en "Diseño visual" de
  [contracts/ui.md](./contracts/ui.md). Los datos y textos de ejemplo de la maqueta no son
  requisitos.
- La maqueta se dio por aprobada el 2026-12-27 (FR-031).

**Orden de entrega** (cada etapa queda usable):

| Etapa | Contenido | Historia |
|---|---|---|
| 0 | Proyecto que compila y se instala en el teléfono | — |
| 1 | Cálculo de saldos con pruebas, saldos iniciales, ingresos, gastos, Inicio | P1 (MVP) |
| 2 | Movimientos propios y ahorro | P2 |
| 3 | Historial, filtros, edición, eliminación y corrección de saldos | P3 |
| 4 | Categorías propias, gráficos, cambio de mes y personalizar Inicio | P4 |
| 5 | Suscripciones y gastos fijos | P4 (historia 6) |
| 6 | Meta de ahorro | P4 (historia 7) |
| 7 | Exportar e importar | P5 |

El formato de montos (FR-033) y el tema de la maqueta entran en la etapa 1, porque los usan todas
las pantallas.

Hasta la etapa 7 no hay copia de seguridad: un error de carga o una desinstalación no se pueden
deshacer desde un archivo.

## Technical Context

**Language/Version**: Kotlin 2.5.0, JDK 21

**Primary Dependencies**: Jetpack Compose (BOM 2026.12.00, Material 3), Navigation Compose 2.10.2,
Lifecycle 2.11.1, Room 2.8.5 con KSP 2.3.16, kotlinx.serialization 1.13.0; AGP 9.5.3, Gradle 9.9.4

**Storage**: SQLite local mediante Room; `SharedPreferences` para las preferencias de Inicio

**Testing**: JUnit 4 y Robolectric 4.18.1

**Target Platform**: Android 8 (API 26) o superior; `compileSdk`/`targetSdk` 37

**Project Type**: mobile-app (un solo módulo)

**Performance Goals**: Inicio e Historial en menos de 2 s con 5.000 movimientos; gasto habitual
cargado en menos de 10 s

**Constraints**: Sin conexión y sin permiso de internet; datos solo en el teléfono; sin errores de
redondeo; interfaz en español

**Scale/Scope**: Una persona; miles de movimientos; Inicio, Historial, ajustes (con suscripciones,
meta de ahorro y personalizar Inicio), el formulario y el primer uso

**Requisito previo pendiente**: en esta PC no se encontraron Android Studio ni el SDK de Android.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

Constitución 2.2.0. Evaluada antes de la investigación y revisada después del diseño: **sin
violaciones**.

| Principio | Cómo se cumple | Estado |
|---|---|---|
| I. Claridad | Inicio muestra disponible, ahorro y total; Historial | ✅ |
| II. Clasificación | Tres tipos; disponible y ahorro separados | ✅ |
| III. Pocos pasos | Valores sugeridos; monto y Guardar | ✅ |
| IV. Control | Editar, eliminar, volver y deshacer; saldos calculados | ✅ |
| V. Datos confiables | Las suscripciones solo se registran al confirmarlas y quedan identificadas; importación combina por id | ✅ |
| VI. Trazabilidad | Todos los campos en el modelo | ✅ |
| VII. Monedas | Cálculos separados, sin conversión | ✅ |
| VIII. Precisión | Enteros en centavos | ✅ |
| IX. Privacidad | Sin internet ni copia automática; no lee notificaciones | ✅ |
| X. Sin conexión y portabilidad | Todo local; archivo JSON | ✅ |
| XI. Extensibilidad | Lugar y medio como valores ampliables | ✅ |
| XII. Calidad | Pruebas de saldos, vencimientos, meta e importación; no hay lectura automática aún | ✅ |
| XIII. Simplicidad | Un módulo, sin funciones fuera de la spec | ✅ |
| XIV. Interfaz | Maqueta aprobada como guía estética y revisión contra FR-027 a FR-031 | ✅ |

## Project Structure

### Documentation (this feature)

```text
specs/001-saldos-carga-manual/
├── spec.md
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── ui.md
│   └── backup-format.md
└── tasks.md             # lo genera /speckit-tasks
```

### Source Code (repository root)

```text
settings.gradle.kts
build.gradle.kts
gradle/libs.versions.toml
app/
├── build.gradle.kts
└── src/
    ├── main/
    │   ├── AndroidManifest.xml
    │   ├── res/                          # textos, ícono, fuente, iconos, reglas sin copia automática
    │   └── java/com/financetracker/
    │       ├── MainActivity.kt
    │       ├── domain/                   # modelos, montos, saldos, resúmenes, vencimientos, meta, combinación
    │       ├── data/                     # base Room, repositorio, exportar e importar
    │       └── ui/
    │           ├── inicio/
    │           ├── carga/
    │           ├── historial/
    │           ├── ajustes/              # saldos, categorías, suscripciones, meta, Inicio, datos
    │           ├── componentes/          # campo de monto y piezas visuales compartidas
    │           ├── primeruso/
    │           └── theme/
    └── test/java/com/financetracker/
        ├── domain/
        ├── data/
        └── ui/                       # solo lógica sin dispositivo (campo de monto)
```

**Structure Decision**: Un solo módulo Android. `domain` no depende de Android para probar toda la
lógica de saldos en la PC; `ui` accede a los datos solo a través del repositorio de `data`.

## Complexity Tracking

Sin violaciones de la constitución.
