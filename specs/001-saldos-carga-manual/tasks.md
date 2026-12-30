---
description: "Tareas para saldos y movimientos con carga manual"
---

# Tasks: Saldos y movimientos con carga manual

**Input**: documentos de `specs/001-saldos-carga-manual/`: [plan.md](./plan.md),
[spec.md](./spec.md), [research.md](./research.md), [data-model.md](./data-model.md),
[contracts/](./contracts/) y [quickstart.md](./quickstart.md)

**Tests**: incluidos para saldos, resúmenes, vencimientos, meta e importación, porque la
constitución (principio XII) exige pruebas automatizadas de la lógica de saldos. Cada prueba se
escribe antes del código que prueba y debe fallar primero.

**Diseño**: toda tarea de `ui` sigue la estética de `mockups/inicio-carga.html` y "Diseño visual" de
`contracts/ui.md`, también en lo que la maqueta no muestra. El comportamiento es el de `spec.md`.
La maqueta ya está aprobada (FR-031).

**Formato**: `[ID] [P?] [Historia] Descripción con ruta`. `[P]` indica que puede hacerse en
paralelo con las otras `[P]` contiguas.

**Abreviaturas de rutas** (relativas a la raíz del proyecto):

- `MAIN` = `app/src/main/java/com/financetracker`
- `TEST` = `app/src/test/java/com/financetracker`

## Phase 1: Setup

**Purpose**: un proyecto Android que compila y se instala.

- [X] T001 (manual, la hace la persona usuaria) Instalar Android Studio y, en su SDK Manager, Platform 37, Build-Tools y Platform-Tools; activar la depuración USB del teléfono, según `specs/001-saldos-carga-manual/quickstart.md`
- [X] T002 Crear `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml` y `.gitignore` con las versiones de `specs/001-saldos-carga-manual/research.md`, e ignorar `local.properties` y las carpetas `build/`
- [X] T003 Generar el wrapper de Gradle 9.9.4 (`gradlew`, `gradlew.bat`, `gradle/wrapper/`) y crear `local.properties` con `sdk.dir` del SDK instalado
- [X] T004 Crear `app/build.gradle.kts` con `compileSdk`/`targetSdk` 37, `minSdk` 26, Compose, KSP, Room, serialización, JUnit 4, Robolectric y `room-testing`, con recursos de Android y los esquemas de `app/schemas/` disponibles en las pruebas
- [X] T005 Crear `app/src/main/AndroidManifest.xml` sin permiso `INTERNET` y con `allowBackup="false"`, `app/src/main/res/xml/data_extraction_rules.xml` que excluya todos los datos, `app/src/main/res/values/strings.xml` en español y `MAIN/MainActivity.kt` mínima
- [X] T006 Compilar e instalar con `.\gradlew.bat installDebug` y `.\gradlew.bat lintDebug`, ajustando `gradle/libs.versions.toml` si alguna versión no es compatible y anotando el cambio en `specs/001-saldos-carga-manual/research.md`

---

## Phase 2: Foundational (bloquea todas las historias)

**Purpose**: modelo, montos, saldos, base de datos, sistema visual y estructura de pantallas.

- [ ] T007 [P] Definir los enums de "Valores fijos" de `data-model.md` en `MAIN/domain/Enums.kt`, y los ids fijos de las categorías "Ajuste" y "Sueldo" en `MAIN/domain/SystemCategories.kt`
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
- [ ] T020 [P] Agregar Plus Jakarta Sans con su licencia OFL en `app/src/main/res/font/` y convertir los iconos de la maqueta en vectores en `app/src/main/res/drawable/`
- [ ] T021 Crear el tema Material 3 solo oscuro, sin color dinámico, en `MAIN/ui/theme/Theme.kt`, con los colores, tipografía, tamaños y radios de "Diseño visual" de `contracts/ui.md`
- [ ] T022 [P] Escribir `TEST/ui/CampoMontoTest.kt`: puntos de miles, coma, dos decimales, punto escrito ignorado y posición del cursor (FR-033)
- [ ] T023 Implementar el campo de monto único en `MAIN/ui/componentes/CampoMonto.kt` con una `VisualTransformation` (decisión 11 de `research.md`); usarlo en todos los montos de la app
- [ ] T024 Crear en `MAIN/ui/componentes/Componentes.kt` las piezas de la maqueta: tarjeta, lista desplegable, círculo de categoría, chips y botón principal
- [ ] T025 Crear la navegación con la barra inferior flotante de la maqueta (Inicio, botón central de carga e Historial, sin "Más") en `MAIN/ui/AppNavigation.kt`, con pantallas vacías, flecha y gesto para volver y un aviso común con "Deshacer" de 10 segundos (FR-025, FR-026), y conectarla en `MAIN/MainActivity.kt`

**Checkpoint**: `.\gradlew.bat testDebugUnitTest` pasa y la app abre con Inicio e Historial.

---

## Phase 3: User Story 1 - Saber cuánta plata tengo y registrar lo que entra y sale (P1) 🎯 MVP

**Goal**: cargar saldos iniciales, registrar ingresos y gastos, y ver los saldos en Inicio.

**Independent Test**: escenarios 1, 5, 8 y 14 de `quickstart.md`, más un ingreso y un gasto,
verificando saldos por lugar y por moneda.

- [ ] T026 [P] [US1] Escribir `TEST/domain/MonthSummaryTest.kt`: ingresos y gastos por mes y moneda, límites de mes en la zona horaria del teléfono
- [ ] T027 [P] [US1] Escribir `TEST/domain/EntryDefaultsTest.kt` con "Valores sugeridos al cargar" de `data-model.md`
- [ ] T028 [US1] Implementar ingresos y gastos del mes en `MAIN/domain/MonthSummary.kt`
- [ ] T029 [US1] Implementar `MAIN/domain/EntryDefaults.kt`
- [ ] T030 [P] [US1] Crear `MAIN/data/PreferenciasInicio.kt` sobre `SharedPreferences` con los saldos ocultos ("Preferencias de Inicio" de `data-model.md`)
- [ ] T031 [P] [US1] Crear la pantalla de primer uso de `contracts/ui.md` en `MAIN/ui/primeruso/PrimerUsoScreen.kt` y `MAIN/ui/primeruso/PrimerUsoViewModel.kt` (`data-model.md` `Saldo inicial.amountMinor`, `Saldo inicial.updatedAt`; sin el botón Importar, que llega en US5) y mostrarla desde `MAIN/ui/AppNavigation.kt` cuando no hay saldos iniciales
- [ ] T032 [US1] Crear "Nueva transacción" para ingresos y gastos según "Carga y edición" de `contracts/ui.md` en `MAIN/ui/carga/CargaScreen.kt` y `MAIN/ui/carga/CargaViewModel.kt`: valores sugeridos, "Gasto" preseleccionado, medio en "Ver más", categorías sin "Ajuste", fecha, contraparte y nota visibles, Guardar deshabilitado con datos inválidos, sin fechas futuras, errores junto al campo, confirmación al descartar y "Deshacer" (FR-025 a FR-028)
- [ ] T033 [US1] Agregar en `MAIN/ui/carga/CargaViewModel.kt` el aviso confirmable de saldo negativo (FR-011), usando `MAIN/domain/BalanceCalculator.kt`
- [ ] T034 [US1] Crear Inicio en `MAIN/ui/inicio/InicioScreen.kt` y `MAIN/ui/inicio/InicioViewModel.kt`: saludo "Bienvenido, Abril", lista Pesos / Dólares, tarjeta Disponible con botón de ojo (FR-038), tarjeta Ahorro plegable con total, e ingresos y gastos del mes actual; el ojo oculta todos los montos de Inicio, también los que se agreguen después
- [ ] T035 [US1] Ejecutar `.\gradlew.bat testDebugUnitTest installDebug` y validar en el teléfono los escenarios de `specs/001-saldos-carga-manual/spec.md` User Story 1 y SC-001

**Checkpoint**: MVP usable.

---

## Phase 4: User Story 2 - Mover mi plata y apartar ahorro (P2)

**Goal**: movimientos propios, ahorro, gasto desde el ahorro y ahorro neto del mes.

**Independent Test**: escenarios 2, 3 y 4 de `quickstart.md`: el total no cambia con movimientos
propios y el ahorro neto es correcto.

**Depende de**: US1 (formulario e Inicio).

- [ ] T036 [US2] Agregar a `TEST/domain/MonthSummaryTest.kt` y `TEST/domain/BalanceCalculatorTest.kt` los escenarios 1, 2, 4, 5 y 6 de User Story 2 de `spec.md`
- [ ] T037 [US2] Implementar el ahorro neto del mes (FR-016, sin ajustes) en `MAIN/domain/MonthSummary.kt`
- [ ] T038 [US2] Agregar el tipo movimiento propio ("Mover") en `MAIN/ui/carga/CargaScreen.kt` y `MAIN/ui/carga/CargaViewModel.kt`: origen y destino con lugar y apartado, distintos entre sí, sin categoría ni contraparte y con medio automático
- [ ] T039 [US2] Agregar en "Ver más" del gasto, en `MAIN/ui/carga/CargaScreen.kt` y `MAIN/ui/carga/CargaViewModel.kt`, la elección de apartado (por defecto disponible) con confirmación al usar ahorro
- [ ] T040 [US2] Mostrar el detalle del ahorro por lugar y el ahorro neto del mes en `MAIN/ui/inicio/InicioScreen.kt` y `MAIN/ui/inicio/InicioViewModel.kt`, y validar los escenarios de User Story 2 en el teléfono

**Checkpoint**: US1 y US2 funcionan.

---

## Phase 5: User Story 3 - Revisar y corregir lo que registré (P3)

**Goal**: historial con filtros, edición, eliminación, corrección de saldos y saldos iniciales.

**Independent Test**: escenarios 6 y 7 de `quickstart.md` y filtros combinados en Historial.

**Depende de**: US1. El filtro y la edición de movimientos propios se prueban con US2.

- [ ] T041 [P] [US3] Escribir `TEST/domain/HistoryFilterTest.kt`: orden, agrupación por día y filtros combinados por mes, tipo, lugar (incluido Ahorro, por origen o destino), moneda y categoría
- [ ] T042 [P] [US3] Escribir `TEST/domain/BalanceAdjustmentTest.kt` con "Corrección de saldo" de `data-model.md`, incluidos diferencia cero, ajuste sobre ahorro y medio en Mercado Pago
- [ ] T043 [US3] Agregar a `TEST/data/FinanceRepositoryTest.kt` edición y eliminación con saldos recalculados, y deshacerlas
- [ ] T044 [P] [US3] Implementar `MAIN/domain/HistoryFilter.kt`
- [ ] T045 [P] [US3] Implementar `MAIN/domain/BalanceAdjustment.kt`
- [ ] T046 [US3] Agregar editar (actualiza `data-model.md` `Movimiento.updatedAt`, conserva `Movimiento.createdAt`), eliminar y actualizar saldos iniciales en `MAIN/data/FinanceRepository.kt`, todos con "Deshacer"
- [ ] T047 [US3] Crear Historial de `contracts/ui.md` en `MAIN/ui/historial/HistorialScreen.kt` y `MAIN/ui/historial/HistorialViewModel.kt`: encabezados por día, chips Todos/Ingresos/Gastos, icono para los demás filtros, filas con `>`, distinción por icono, signo, texto y color, marca "Suscripción" según `Movimiento.loadMethod`, y estado vacío
- [ ] T048 [US3] Agregar edición y eliminación a `MAIN/ui/carga/CargaScreen.kt` y `MAIN/ui/carga/CargaViewModel.kt`, abiertas desde Historial: confirmación, aviso de saldo negativo calculado sin el efecto anterior, ajustes editables por completo según "Corrección de saldo" de `data-model.md`, confirmación al descartar y "Deshacer"
- [ ] T049 [US3] Crear el menú de ajustes en `MAIN/ui/ajustes/AjustesScreen.kt`, abierto con un icono en el encabezado de Inicio, y "Corregir saldos" en `MAIN/ui/ajustes/CorregirSaldoScreen.kt` y `MAIN/ui/ajustes/CorregirSaldoViewModel.kt`, con transferencia o QR en Mercado Pago, volver sin guardar y "Deshacer"
- [ ] T050 [US3] Crear "Saldos iniciales" en `MAIN/ui/ajustes/SaldosInicialesScreen.kt` y `MAIN/ui/ajustes/SaldosInicialesViewModel.kt` (`data-model.md` `Saldo inicial.amountMinor`, `Saldo inicial.updatedAt`), con aviso de saldo negativo, confirmación al descartar y "Deshacer", y validar User Story 3 en el teléfono

**Checkpoint**: US1 a US3 funcionan.

---

## Phase 6: User Story 4 - Organizar en qué uso la plata (P4)

**Goal**: categorías propias, gráficos, cambio de mes y personalizar Inicio.

**Independent Test**: escenarios 9 y 18 de `quickstart.md` y gráficos que coinciden con las cifras
de un mes anterior.

**Depende de**: US1 (Inicio), US2 (ahorro neto) y US3 (menú de ajustes).

- [ ] T051 [US4] Agregar a `TEST/data/FinanceRepositoryTest.kt` crear, renombrar y eliminar categorías, nombres repetidos, categorías del sistema (incluida "Sueldo") y reasignación a "Otros"
- [ ] T052 [P] [US4] Agregar a `TEST/domain/MonthSummaryTest.kt` los gastos por categoría (incluidos los ajustes) y por día, "Dónde está tu dinero" (con libre, con exceso y sin ingresos) y las series de 6 meses
- [ ] T053 [P] [US4] Escribir `TEST/domain/HomeLayoutTest.kt`: orden por defecto, mover, ocultar y resumen que no se puede ocultar (FR-017, FR-032)
- [ ] T054 [US4] Implementar la gestión de categorías en `MAIN/data/FinanceRepository.kt` según `data-model.md` `Categoría.name`, `Categoría.kind`, `Categoría.icon`, `Categoría.color`, `Categoría.system` y `Categoría.updatedAt`, moviendo movimientos en una transacción que se puede deshacer
- [ ] T055 [US4] Crear "Categorías" en `MAIN/ui/ajustes/CategoriasScreen.kt` y `MAIN/ui/ajustes/CategoriasViewModel.kt`, enlazarla desde `MAIN/ui/ajustes/AjustesScreen.kt` y ofrecer "Nueva categoría" al elegir "Otros" en `MAIN/ui/carga/CargaScreen.kt`, con Cancelar y "Deshacer"
- [ ] T056 [US4] Implementar en `MAIN/domain/MonthSummary.kt` los gastos por categoría y por día, "Dónde está tu dinero" y las series de 6 meses
- [ ] T057 [US4] Implementar `MAIN/domain/HomeLayout.kt` y guardar orden y visibilidad en `MAIN/data/PreferenciasInicio.kt`
- [ ] T058 [P] [US4] Crear en `MAIN/ui/inicio/Graficos.kt` los widgets de "Inicio" de `contracts/ui.md` con sus cifras escritas y la paleta de series, sin verde ni rojo salvo para distinguir ingresos de gastos
- [ ] T059 [US4] Agregar selector de mes (sin meses futuros) y widgets en `MAIN/ui/inicio/InicioScreen.kt` y `MAIN/ui/inicio/InicioViewModel.kt`, crear "Personalizar Inicio" en `MAIN/ui/ajustes/PersonalizarInicioScreen.kt`, y validar User Story 4 en el teléfono

**Checkpoint**: US1 a US4 funcionan.

---

## Phase 7: User Story 6 - Controlar mis suscripciones y gastos fijos (P4)

**Goal**: cargar suscripciones mensuales o anuales y confirmarlas u omitirlas desde Inicio.

**Independent Test**: escenarios 15 y 16 de `quickstart.md`: los saldos cambian solo al confirmar.

**Depende de**: US1, US3 (menú de ajustes) y US4 (categorías).

- [ ] T060 [P] [US6] Escribir `TEST/domain/DueDatesTest.kt`: mensual y anual, día 31 y 29 de febrero, varios períodos atrasados, resueltos, cambio de frecuencia y vuelta a pendiente
- [ ] T061 [US6] Agregar a `TEST/data/FinanceRepositoryTest.kt` confirmar, omitir, volver a pendiente, eliminar la suscripción, reasignar su categoría a "Otros" y deshacer
- [ ] T062 [US6] Definir en `MAIN/domain/Subscription.kt` con `data-model.md` `Suscripción.id`, `Suscripción.name`, `Suscripción.amountMinor`, `Suscripción.currency`, `Suscripción.frequency`, `Suscripción.dueDay`, `Suscripción.dueMonth`, `Suscripción.categoryId`, `Suscripción.place`, `Suscripción.method`, `Suscripción.startDate` y `Suscripción.updatedAt`, y la resolución con `Resolución de vencimiento.subscriptionId`, `Resolución de vencimiento.period`, `Resolución de vencimiento.status`, `Resolución de vencimiento.movementId` y `Resolución de vencimiento.updatedAt`
- [ ] T063 [US6] Implementar los pendientes en `MAIN/domain/DueDates.kt` según "Resolución de vencimiento" de `data-model.md`
- [ ] T064 [US6] Escribir primero en `TEST/data/MigrationTest.kt` la prueba de la migración 1→2 (se conservan movimientos, categorías y saldos) y después agregar las tablas, DAOs y la migración de base 1→2 en `MAIN/data/db/Entities.kt`, `MAIN/data/db/Daos.kt` y `MAIN/data/db/AppDatabase.kt`
- [ ] T065 [US6] Implementar en `MAIN/data/FinanceRepository.kt` crear, editar, eliminar, confirmar, omitir y volver a pendiente, y la reasignación de categoría, todo con "Deshacer"
- [ ] T066 [US6] Crear "Suscripciones y gastos fijos" en `MAIN/ui/ajustes/SuscripcionesScreen.kt` y `MAIN/ui/ajustes/SuscripcionesViewModel.kt` y enlazarla desde `MAIN/ui/ajustes/AjustesScreen.kt`, con los omitidos y "Volver a pendiente", la confirmación al cambiar la frecuencia con atrasados, y volver o descartar (FR-025)
- [ ] T067 [US6] Mostrar "Pendientes" bajo la tarjeta Ahorro en `MAIN/ui/inicio/InicioScreen.kt` y `MAIN/ui/inicio/InicioViewModel.kt`, de ambas monedas, con Confirmar (monto y fecha editables, avisos de saldo) y Omitir, y validar User Story 6 en el teléfono

**Checkpoint**: las suscripciones funcionan.

---

## Phase 8: User Story 7 - Cumplir mi meta de ahorro (P4)

**Goal**: definir una meta mensual y ver si se cumplió.

**Independent Test**: escenario 17 de `quickstart.md` y los escenarios de User Story 7.

**Depende de**: US2 (ahorro neto), US3 (menú de ajustes) y US4 (selector de mes).

- [ ] T068 [P] [US7] Escribir `TEST/domain/SavingsGoalTest.kt`: monto, porcentaje de "Sueldo", sin sueldo, sin meta, tres estados, ahorro negativo y cambios que no alteran meses anteriores
- [ ] T069 [US7] Agregar a `TEST/data/FinanceRepositoryTest.kt` definir, cambiar, quitar y deshacer la meta
- [ ] T070 [US7] Implementar `MAIN/domain/SavingsGoal.kt` con `data-model.md` `Meta de ahorro.month`, `Meta de ahorro.type`, `Meta de ahorro.value`, `Meta de ahorro.updatedAt` y "Meta del mes" de "Cálculos"
- [ ] T071 [US7] Escribir primero en `TEST/data/MigrationTest.kt` la prueba de la migración 2→3 (se conservan los datos) y después agregar la tabla y la migración en `MAIN/data/db/Entities.kt`, `MAIN/data/db/Daos.kt` y `MAIN/data/db/AppDatabase.kt`, y guardar la meta con "Deshacer" en `MAIN/data/FinanceRepository.kt`
- [ ] T072 [US7] Crear "Meta de ahorro" en `MAIN/ui/ajustes/MetaAhorroScreen.kt` y `MAIN/ui/ajustes/MetaAhorroViewModel.kt` y enlazarla desde `MAIN/ui/ajustes/AjustesScreen.kt`, con volver o descartar (FR-025)
- [ ] T073 [US7] Agregar en la tarjeta Ahorro de `MAIN/ui/inicio/InicioScreen.kt` y `MAIN/ui/inicio/InicioViewModel.kt` la barra, el mes, el estado y lo que falta o sobra (solo en pesos), "sin calcular" si es porcentaje y no hay ingresos "Sueldo", o "Definir meta", y validar User Story 7 en el teléfono

**Checkpoint**: la meta funciona.

---

## Phase 9: User Story 5 - Resguardar mis datos (P5)

**Goal**: exportar e importar sin duplicar.

**Independent Test**: escenarios 10 y 11 de `quickstart.md`.

**Depende de**: US1, US3, US6 y US7 (exporta también suscripciones y metas).

- [ ] T074 [P] [US5] Escribir `TEST/domain/BackupMergeTest.kt` con cada fila de "Combinación" de `contracts/backup-format.md`, incluidas una categoría predefinida eliminada antes de exportar, una usada por una suscripción y la reasignación de suscripciones a la categoría local
- [ ] T075 [P] [US5] Escribir `TEST/data/BackupServiceTest.kt`: ida y vuelta completa, reimportar con 0 cambios y cada causa de rechazo de "Validación" sin modificar datos
- [ ] T076 [US5] Implementar `MAIN/domain/BackupMerge.kt` usando `data-model.md` `Movimiento.id`, `Movimiento.updatedAt`, `Categoría.id`, `Categoría.name`, `Categoría.icon`, `Categoría.color`, `Categoría.updatedAt`, `Saldo inicial.updatedAt`, `Suscripción.id`, `Suscripción.categoryId`, `Suscripción.updatedAt`, `Resolución de vencimiento.updatedAt`, `Meta de ahorro.month` y `Meta de ahorro.updatedAt`
- [ ] T077 [US5] Implementar el formato y la validación de `contracts/backup-format.md` en `MAIN/data/backup/BackupFormat.kt`
- [ ] T078 [US5] Implementar `MAIN/data/backup/BackupService.kt`: exportar, e importar en una sola transacción informando agregados, actualizados, sin cambios y saldos negativos, con "Deshacer"
- [ ] T079 [US5] Crear "Exportar" e "Importar" con el selector de archivos de Android en `MAIN/ui/ajustes/DatosViewModel.kt` y `MAIN/ui/ajustes/AjustesScreen.kt`
- [ ] T080 [US5] Agregar "Importar un archivo" en `MAIN/ui/primeruso/PrimerUsoScreen.kt` y `MAIN/ui/primeruso/PrimerUsoViewModel.kt`, y validar User Story 5 en el teléfono

**Checkpoint**: todas las historias funcionan.

---

## Phase 10: Polish

- [ ] T081 [P] Agregar el ícono de la app en `app/src/main/res/` y referenciarlo en `app/src/main/AndroidManifest.xml`
- [ ] T082 [P] Crear `README.md` con qué hace la app, cómo instalarla y el aviso de que desinstalar borra los datos
- [ ] T083 [P] Crear `TEST/data/SampleBackupGenerator.kt`, que genera un archivo de prueba con 5.000 movimientos
- [ ] T084 Ejecutar `.\gradlew.bat testDebugUnitTest lintDebug installDebug` y corregir lo que falle en `app/`
- [ ] T085 Validar los 19 escenarios de `specs/001-saldos-carga-manual/quickstart.md`, incluidos modo avión (SC-006) y 5.000 movimientos (SC-004), en una instalación sin datos reales; comparar cada pantalla con la maqueta y revisarla contra FR-025 a FR-030, FR-032, FR-033, FR-038 y SC-008; comprobar zonas táctiles de 48 dp, letra del teléfono al máximo sin cortes, máximo dos toques desde la barra, respuesta en menos de 0,4 s y hasta cuatro tamaños de letra por pantalla

---

## Dependencies & Execution Order

```text
Setup → Foundational → US1 (MVP) → US2 → US3 → US4 → US6 → US7 → US5 → Polish
```

- Las historias comparten archivos de `ui` y `FinanceRepository.kt`; conviene hacerlas en orden.
- El menú de ajustes se crea en US3; US4, US6, US7 y US5 lo amplían.
- Dentro de cada historia: pruebas → `domain` → `data` → `ui` → validación.

## Parallel Examples

| Fase | Pueden hacerse a la vez |
|---|---|
| Foundational | T010, T012, T014 y T022 (pruebas); T020 con ellas |
| US1 | T026 y T027; después T030 y T031 |
| US2 | Sin paralelismo útil: las tareas comparten archivos |
| US3 | T041 y T042; después T044 y T045 |
| US4 | T052 y T053 |
| US6 | T060 mientras se define el modelo |
| US7 | T068 antes de la pantalla |
| US5 | T074 y T075 |

## Implementation Strategy

1. **MVP**: T001 a T035. Validar en el teléfono antes de seguir.
2. **Entregas sucesivas**: una historia por vez, instalando encima para no perder datos.
3. **Datos reales**: hasta terminar US5 no hay copia de seguridad posible.
