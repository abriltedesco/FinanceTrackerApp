---
description: "Tareas para saldos y movimientos con carga manual"
---

# Tasks: Saldos y movimientos con carga manual

**Input**: documentos de `specs/001-saldos-carga-manual/`: [plan.md](./plan.md),
[spec.md](./spec.md), [research.md](./research.md), [data-model.md](./data-model.md),
[contracts/](./contracts/) y [quickstart.md](./quickstart.md)

**Tests**: incluidos para saldos, resúmenes e importación, porque la constitución (principio XII)
exige pruebas automatizadas de la lógica de saldos. Cada prueba se escribe antes del código que
prueba y debe fallar primero.

**Formato**: `[ID] [P?] [Historia] Descripción con ruta`. `[P]` indica que puede hacerse en
paralelo con las otras `[P]` contiguas.

**Abreviaturas de rutas** (relativas a la raíz del proyecto):

- `MAIN` = `app/src/main/java/com/financetracker`
- `TEST` = `app/src/test/java/com/financetracker`

## Phase 1: Setup

**Purpose**: un proyecto Android que compila y se instala.

- [ ] T001 (manual, la hace la persona usuaria) Instalar Android Studio y, en su SDK Manager, Platform 37, Build-Tools y Platform-Tools; activar la depuración USB del teléfono, según `specs/001-saldos-carga-manual/quickstart.md`
- [ ] T002 Crear `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml` y `.gitignore` con las versiones de `specs/001-saldos-carga-manual/research.md`, e ignorar `local.properties` y las carpetas `build/`
- [ ] T003 Generar el wrapper de Gradle 9.9.4 (`gradlew`, `gradlew.bat`, `gradle/wrapper/`) y crear `local.properties` con `sdk.dir` del SDK instalado
- [ ] T004 Crear `app/build.gradle.kts` con `compileSdk`/`targetSdk` 37, `minSdk` 26, Compose, KSP, Room, serialización, JUnit 4 y Robolectric, con recursos de Android disponibles en las pruebas
- [ ] T005 Crear `app/src/main/AndroidManifest.xml` sin permiso `INTERNET` y con `allowBackup="false"`, `app/src/main/res/xml/data_extraction_rules.xml` que excluya todos los datos, `app/src/main/res/values/strings.xml` en español y `MAIN/MainActivity.kt` mínima
- [ ] T006 Compilar e instalar con `.\gradlew.bat installDebug` y `.\gradlew.bat lintDebug`, ajustando `gradle/libs.versions.toml` si alguna versión no es compatible y anotando el cambio en `specs/001-saldos-carga-manual/research.md`

---

## Phase 2: Foundational (bloquea todas las historias)

**Purpose**: modelo, montos, saldos, base de datos y estructura de pantallas.

- [ ] T007 [P] Definir los enums de "Valores fijos" de `data-model.md` en `MAIN/domain/Enums.kt`, y los ids fijos de las dos categorías "Ajuste" en `MAIN/domain/SystemCategories.kt`
- [ ] T008 Definir `Movement` en `MAIN/domain/Movement.kt` con `data-model.md` `Movimiento.id`, `Movimiento.type`, `Movimiento.amountMinor`, `Movimiento.currency`, `Movimiento.occurredAt`, `Movimiento.fromPlace`, `Movimiento.fromPocket`, `Movimiento.toPlace`, `Movimiento.toPocket`, `Movimiento.method`, `Movimiento.categoryId`, `Movimiento.counterparty`, `Movimiento.note`, `Movimiento.loadMethod`, `Movimiento.createdAt` y `Movimiento.updatedAt`
- [ ] T009 [P] Definir `Category` e `InitialBalance` en `MAIN/domain/Category.kt` y `MAIN/domain/InitialBalance.kt` con `data-model.md` `Categoría.id`, `Categoría.name`, `Categoría.kind`, `Categoría.icon`, `Categoría.color`, `Categoría.system`, `Categoría.updatedAt`, `Saldo inicial.amountMinor` y `Saldo inicial.updatedAt`, clave lugar + apartado + moneda
- [ ] T010 [P] Escribir `TEST/domain/MoneyTest.kt`: lectura de "1.234,50", más de dos decimales, vacío, cero, negativo, máximo, y formato `$` y `US$`
- [ ] T011 Implementar `MAIN/domain/Money.kt` (texto ↔ centavos con `BigDecimal`, formato argentino, límites de `data-model.md` `Movimiento.amountMinor`)
- [ ] T012 [P] Escribir `TEST/domain/BalanceCalculatorTest.kt`: saldo inicial más entradas menos salidas, disponible, ahorro, total, monedas separadas y 5.000 movimientos
- [ ] T013 Implementar `MAIN/domain/BalanceCalculator.kt` según "Cálculos" de `data-model.md`
- [ ] T014 [P] Escribir `TEST/domain/MovementValidatorTest.kt` con las reglas de cada tipo, medio por lugar, categoría, contraparte y fecha futura
- [ ] T015 Implementar `MAIN/domain/MovementValidator.kt` con las "Reglas" de `data-model.md` para `Movimiento.fromPlace`, `Movimiento.fromPocket`, `Movimiento.toPlace`, `Movimiento.toPocket`, `Movimiento.method`, `Movimiento.categoryId`, `Movimiento.counterparty`, `Movimiento.occurredAt` y `Movimiento.amountMinor`
- [ ] T016 Crear entidades, DAOs y base en `MAIN/data/db/Entities.kt`, `MAIN/data/db/Daos.kt` y `MAIN/data/db/AppDatabase.kt`, con exportación del esquema a `app/schemas/`
- [ ] T017 Sembrar al crear la base las categorías de FR-013 más "Ajuste" de cada `kind`, con ids fijos (`data-model.md` `Categoría.id`, `Categoría.system`, `Categoría.icon`, `Categoría.color`), en `MAIN/data/db/SeedCategories.kt`, con los iconos y colores de la maqueta
- [ ] T018 Escribir `TEST/data/FinanceRepositoryTest.kt` (Robolectric, base en memoria): semilla, guardar y leer un movimiento, guardar saldos iniciales, rechazar un movimiento inválido y deshacer un alta
- [ ] T019 Implementar `MAIN/data/FinanceRepository.kt` (flujos de movimientos, categorías y saldos iniciales; alta con validación; fija `data-model.md` `Movimiento.id`, `Movimiento.loadMethod`, `Movimiento.createdAt`, `Movimiento.updatedAt`), con el mecanismo "Deshacer" de `data-model.md`, y crearlo en `MAIN/FinanceApp.kt`, registrada en el manifiesto
- [ ] T020 Crear la maqueta navegable de Inicio y carga en `specs/001-saldos-carga-manual/mockups/inicio-carga.html` según `contracts/ui.md` y FR-028 a FR-030; con la aprobación de la persona usuaria (FR-031), crear el tema Material 3 solo oscuro, sin color dinámico, en `MAIN/ui/theme/Theme.kt`
- [ ] T021 Crear la navegación con Inicio, botón central de carga e Historial (sin "Más") en `MAIN/ui/AppNavigation.kt`, con pantallas vacías, flecha y gesto para volver y un aviso común con "Deshacer" de 10 segundos (FR-025, FR-026), y conectarla en `MAIN/MainActivity.kt`

**Checkpoint**: `.\gradlew.bat testDebugUnitTest` pasa y la app abre con Inicio e Historial.

---

## Phase 3: User Story 1 - Saber cuánta plata tengo y registrar lo que entra y sale (P1) 🎯 MVP

**Goal**: cargar saldos iniciales, registrar ingresos y gastos, y ver los saldos en Inicio.

**Independent Test**: escenarios 1, 5 y 8 de `quickstart.md`, más un ingreso y un gasto, verificando
saldos por lugar y por moneda.

- [ ] T022 [P] [US1] Escribir `TEST/domain/MonthSummaryTest.kt`: ingresos y gastos por mes y moneda, límites de mes en la zona horaria del teléfono
- [ ] T023 [P] [US1] Escribir `TEST/domain/EntryDefaultsTest.kt` con "Valores sugeridos al cargar" de `data-model.md`
- [ ] T024 [US1] Implementar ingresos y gastos del mes en `MAIN/domain/MonthSummary.kt`
- [ ] T025 [US1] Implementar `MAIN/domain/EntryDefaults.kt`
- [ ] T026 [P] [US1] Crear la pantalla de primer uso de `contracts/ui.md` en `MAIN/ui/primeruso/PrimerUsoScreen.kt` y `MAIN/ui/primeruso/PrimerUsoViewModel.kt` (`data-model.md` `Saldo inicial.amountMinor`, `Saldo inicial.updatedAt`; sin el botón Importar, que llega en US5) y mostrarla desde `MAIN/ui/AppNavigation.kt` cuando no hay saldos iniciales
- [ ] T027 [US1] Crear el formulario de ingreso y gasto de `contracts/ui.md` en `MAIN/ui/carga/CargaScreen.kt` y `MAIN/ui/carga/CargaViewModel.kt`: valores sugeridos, "Gasto" preseleccionado, medio según lugar, categorías sin "Ajuste", contraparte, nota, Guardar deshabilitado con datos inválidos, sin fechas futuras, errores explicados junto al campo, confirmación al descartar cambios y "Deshacer" tras guardar (FR-025 a FR-027), según la maqueta aprobada, con listas desplegables, grilla de categorías con icono y color y lo opcional en "Más detalles" (FR-028)
- [ ] T028 [US1] Agregar en `MAIN/ui/carga/CargaViewModel.kt` el aviso confirmable de saldo negativo (FR-011), usando `MAIN/domain/BalanceCalculator.kt`
- [ ] T029 [US1] Crear Inicio en `MAIN/ui/inicio/InicioScreen.kt` y `MAIN/ui/inicio/InicioViewModel.kt` según la maqueta aprobada: lista desplegable Pesos / Dólares, disponible destacado, ahorro, total, detalle por lugar e ingresos y gastos del mes actual
- [ ] T030 [US1] Ejecutar `.\gradlew.bat testDebugUnitTest installDebug` y validar en el teléfono los escenarios de `specs/001-saldos-carga-manual/spec.md` User Story 1 y SC-001

**Checkpoint**: MVP usable.

---

## Phase 4: User Story 2 - Mover mi plata y apartar ahorro (P2)

**Goal**: movimientos propios, ahorro, gasto desde el ahorro y ahorro neto del mes.

**Independent Test**: escenarios 2, 3 y 4 de `quickstart.md`: el total no cambia con movimientos
propios y el ahorro neto es correcto.

**Depende de**: US1 (formulario e Inicio).

- [ ] T031 [US2] Agregar a `TEST/domain/MonthSummaryTest.kt` y `TEST/domain/BalanceCalculatorTest.kt` los escenarios 1, 2, 4, 5 y 6 de User Story 2 de `spec.md`
- [ ] T032 [US2] Implementar el ahorro neto del mes (FR-016, sin ajustes) en `MAIN/domain/MonthSummary.kt`
- [ ] T033 [US2] Agregar el tipo movimiento propio en `MAIN/ui/carga/CargaScreen.kt` y `MAIN/ui/carga/CargaViewModel.kt`: origen y destino con lugar y apartado, distintos entre sí, sin categoría ni contraparte y con medio automático
- [ ] T034 [US2] Agregar en el gasto de `MAIN/ui/carga/CargaScreen.kt` y `MAIN/ui/carga/CargaViewModel.kt` la elección de apartado (por defecto disponible) con confirmación al usar ahorro
- [ ] T035 [US2] Mostrar el ahorro neto del mes en `MAIN/ui/inicio/InicioScreen.kt` y `MAIN/ui/inicio/InicioViewModel.kt`, y validar los escenarios de User Story 2 en el teléfono

**Checkpoint**: US1 y US2 funcionan.

---

## Phase 5: User Story 3 - Revisar y corregir lo que registré (P3)

**Goal**: historial con filtros, edición, eliminación, corrección de saldos y saldos iniciales.

**Independent Test**: escenarios 6 y 7 de `quickstart.md` y filtros combinados en Historial.

**Depende de**: US1. El filtro y la edición de movimientos propios se prueban con US2.

- [ ] T036 [P] [US3] Escribir `TEST/domain/HistoryFilterTest.kt`: orden, filtros combinados por mes, tipo, lugar (incluido Ahorro, por origen o destino), moneda y categoría
- [ ] T037 [P] [US3] Escribir `TEST/domain/BalanceAdjustmentTest.kt` con "Corrección de saldo" de `data-model.md`, incluidos diferencia cero, ajuste sobre ahorro y medio en Mercado Pago
- [ ] T038 [US3] Agregar a `TEST/data/FinanceRepositoryTest.kt` edición y eliminación con saldos recalculados, y deshacerlas
- [ ] T039 [P] [US3] Implementar `MAIN/domain/HistoryFilter.kt`
- [ ] T040 [P] [US3] Implementar `MAIN/domain/BalanceAdjustment.kt`
- [ ] T041 [US3] Agregar editar (actualiza `data-model.md` `Movimiento.updatedAt`, conserva `Movimiento.createdAt`), eliminar y actualizar saldos iniciales en `MAIN/data/FinanceRepository.kt`, todos con "Deshacer"
- [ ] T042 [US3] Crear Historial de `contracts/ui.md` en `MAIN/ui/historial/HistorialScreen.kt` y `MAIN/ui/historial/HistorialViewModel.kt`: lista, filtros, distinción por ícono, signo, texto y color, y estado vacío
- [ ] T043 [US3] Agregar edición y eliminación a `MAIN/ui/carga/CargaScreen.kt` y `MAIN/ui/carga/CargaViewModel.kt`, abiertas desde Historial: confirmación, aviso de saldo negativo calculado sin el efecto anterior, ajustes editables por completo según "Corrección de saldo" de `data-model.md`, confirmación al descartar y "Deshacer"
- [ ] T044 [US3] Crear el menú de ajustes en `MAIN/ui/ajustes/AjustesScreen.kt`, abierto con un icono en Inicio, y "Corregir saldos" en `MAIN/ui/ajustes/CorregirSaldoScreen.kt` y `MAIN/ui/ajustes/CorregirSaldoViewModel.kt`, con transferencia o QR en Mercado Pago, volver sin guardar y "Deshacer"
- [ ] T045 [US3] Crear "Saldos iniciales" en `MAIN/ui/ajustes/SaldosInicialesScreen.kt` y `MAIN/ui/ajustes/SaldosInicialesViewModel.kt` (`data-model.md` `Saldo inicial.amountMinor`, `Saldo inicial.updatedAt`), con aviso de saldo negativo, confirmación al descartar y "Deshacer", y validar User Story 3 en el teléfono

**Checkpoint**: US1 a US3 funcionan.

---

## Phase 6: User Story 4 - Organizar en qué uso la plata (P4)

**Goal**: categorías propias, gráficos y cambio de mes.

**Independent Test**: escenario 9 de `quickstart.md` y gráficos que coinciden con las cifras de un
mes anterior.

**Depende de**: US1 (Inicio) y US3 (menú de ajustes).

- [ ] T046 [US4] Agregar a `TEST/data/FinanceRepositoryTest.kt` crear, renombrar y eliminar categorías, nombres repetidos, categorías del sistema y reasignación a "Otros"
- [ ] T047 [P] [US4] Agregar a `TEST/domain/MonthSummaryTest.kt` los gastos por categoría (incluidos los ajustes) y por día, y las series de 6 meses de ingresos, gastos y ahorro
- [ ] T048 [US4] Implementar la gestión de categorías en `MAIN/data/FinanceRepository.kt` según `data-model.md` `Categoría.name`, `Categoría.kind`, `Categoría.icon`, `Categoría.color`, `Categoría.system` y `Categoría.updatedAt`, moviendo movimientos en una transacción que se puede deshacer
- [ ] T049 [P] [US4] Implementar en `MAIN/domain/MonthSummary.kt` los gastos por categoría y por día y las series de 6 meses
- [ ] T050 [US4] Crear "Categorías" en `MAIN/ui/ajustes/CategoriasScreen.kt` y `MAIN/ui/ajustes/CategoriasViewModel.kt`, enlazarla desde `MAIN/ui/ajustes/AjustesScreen.kt` y ofrecer "Nueva categoría" (nombre, icono y color) al elegir "Otros" en `MAIN/ui/carga/CargaScreen.kt`, con Cancelar y "Deshacer"
- [ ] T051 [P] [US4] Crear en `MAIN/ui/inicio/Graficos.kt` los gráficos de `contracts/ui.md` (dónde está, gastos por categoría, por día, 6 meses y ahorro), con sus cifras escritas
- [ ] T052 [US4] Agregar selector de mes (sin meses futuros) y gráficos en `MAIN/ui/inicio/InicioScreen.kt` y `MAIN/ui/inicio/InicioViewModel.kt`, y validar User Story 4 en el teléfono

**Checkpoint**: US1 a US4 funcionan.

---

## Phase 7: User Story 5 - Resguardar mis datos (P5)

**Goal**: exportar e importar sin duplicar.

**Independent Test**: escenarios 10 y 11 de `quickstart.md`.

**Depende de**: US1 y US3 (menú de ajustes). Con US4 se verifican además las categorías propias.

- [ ] T053 [P] [US5] Escribir `TEST/domain/BackupMergeTest.kt` con cada fila de "Combinación" de `contracts/backup-format.md`, incluida una categoría predefinida eliminada antes de exportar
- [ ] T054 [P] [US5] Escribir `TEST/data/BackupServiceTest.kt`: ida y vuelta completa, reimportar con 0 cambios y cada causa de rechazo de "Validación" sin modificar datos
- [ ] T055 [US5] Implementar `MAIN/domain/BackupMerge.kt` usando `data-model.md` `Movimiento.id`, `Movimiento.updatedAt`, `Categoría.id`, `Categoría.name`, `Categoría.icon`, `Categoría.color`, `Categoría.updatedAt` y `Saldo inicial.updatedAt`
- [ ] T056 [US5] Implementar el formato y la validación en `MAIN/data/backup/BackupFormat.kt`
- [ ] T057 [US5] Implementar `MAIN/data/backup/BackupService.kt`: exportar, e importar en una sola transacción informando agregados, actualizados, sin cambios y saldos negativos, con "Deshacer"
- [ ] T058 [US5] Crear "Exportar" e "Importar" con el selector de archivos de Android en `MAIN/ui/ajustes/DatosViewModel.kt` y `MAIN/ui/ajustes/AjustesScreen.kt`
- [ ] T059 [US5] Agregar "Importar un archivo" en `MAIN/ui/primeruso/PrimerUsoScreen.kt` y `MAIN/ui/primeruso/PrimerUsoViewModel.kt`, y validar User Story 5 en el teléfono

**Checkpoint**: todas las historias funcionan.

---

## Phase 8: Polish

- [ ] T060 [P] Agregar el ícono de la app en `app/src/main/res/` y referenciarlo en `app/src/main/AndroidManifest.xml`
- [ ] T061 [P] Crear `README.md` con qué hace la app, cómo instalarla y el aviso de que desinstalar borra los datos
- [ ] T062 Ejecutar `.\gradlew.bat testDebugUnitTest lintDebug installDebug` y corregir lo que falle en `app/`
- [ ] T063 Validar los 13 escenarios de `specs/001-saldos-carga-manual/quickstart.md`, incluidos modo avión (SC-006) y 5.000 movimientos (SC-004), en una instalación sin datos reales; generar ese archivo de prueba con `TEST/data/SampleBackupGenerator.kt`, y revisar cada pantalla contra FR-025 a FR-031 y SC-008

---

## Dependencies & Execution Order

```text
Setup → Foundational → US1 (MVP) → US2 → US3 → US4 → US5 → Polish
```

- US2, US3 y US4 comparten archivos de `ui/carga` e `ui/inicio`; conviene hacerlas en orden.
- El menú de ajustes se crea en US3; US4 y US5 lo amplían.
- Dentro de cada historia: pruebas → `domain` → `data` → `ui` → validación.

## Parallel Examples

| Fase | Pueden hacerse a la vez |
|---|---|
| Foundational | T010, T012 y T014 (pruebas) |
| US1 | T022 y T023 |
| US2 | Sin paralelismo útil: las tareas comparten archivos |
| US3 | T036 y T037; después T039 y T040 |
| US4 | T047 y T051 |
| US5 | T053 y T054 |

## Implementation Strategy

1. **MVP**: T001 a T030. Validar en el teléfono antes de seguir.
2. **Entregas sucesivas**: una historia por vez, instalando encima para no perder datos.
3. **Datos reales**: hasta terminar US5 no hay copia de seguridad posible.
