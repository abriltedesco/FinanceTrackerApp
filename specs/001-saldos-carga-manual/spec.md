# Feature Specification: Saldos y movimientos con carga manual

**Feature Branch**: `001-saldos-carga-manual`

**Created**: 2026-12-25

**Status**: Draft

**Input**: User description: "Base de la app: saber cuánta plata tengo, dónde está y en qué la uso,
con carga manual. Efectivo, Mercado Pago y Ahorros en pesos y dólares (aclarado después: el
ahorro puede estar en efectivo o en Mercado Pago, separado de lo disponible); ingresos,
gastos y movimientos propios; categorías; edición, eliminación y ajustes; pantallas de Inicio e
Historial; exportar e importar sin duplicar. Fuera de alcance: lectura de notificaciones y
comprobantes, compra y venta de dólares, bancos, presupuestos y metas de ahorro." Las metas de ahorro
y las suscripciones se incorporaron después (ver Clarifications).

## Clarifications

### Session 2026-12-27

- Q: ¿Cómo se registra una suscripción o un gasto fijo cuando llega su fecha de cobro? → A: Aparece
  como pendiente en Inicio y se confirma con un toque, pudiendo cambiar el monto.
- Q: ¿Sobre qué monto se calcula la meta de ahorro en porcentaje? → A: Sobre los ingresos del mes
  con la categoría "Sueldo".
- Q: ¿Qué se cuenta como ahorrado para la meta? → A: El ahorro neto del mes (lo apartado menos lo
  sacado o gastado del ahorro), en pesos.
- Q: Al cambiar la meta, ¿qué pasa con los meses anteriores? → A: La nueva vale desde el mes actual;
  los anteriores conservan la suya.
- Q: ¿Con qué frecuencia se repiten las suscripciones y los gastos fijos? → A: Mensual o anual.
- Q: ¿Qué pasa con los pendientes atrasados al cambiar la frecuencia? → A: Se avisa que se van a
  descartar y se pide confirmación.
- Q: ¿Qué pendientes se ven al mirar una moneda? → A: Siempre los de pesos y los de dólares.
- Q: ¿Se puede recuperar un vencimiento omitido por error? → A: Sí, desde Suscripciones con
  "Volver a pendiente".
- Q: ¿Qué oculta el botón de ojo? → A: Todos los montos de Inicio.
- Q: ¿Qué muestra "Dónde está tu dinero"? → A: Qué parte de los ingresos del mes se gastó, se
  ahorró y quedó libre.

### Session 2026-12-25

- Q: ¿Qué pasa al gastar plata apartada como ahorro? → A: Se puede cargar el gasto directo desde
  ahorro, con un aviso de confirmación.
- Q: ¿Se pueden ver el resumen y los gráficos de meses anteriores? → A: Sí, en Inicio se puede
  cambiar de mes; los saldos siguen mostrando lo que hay hoy.
- Q: ¿Los ajustes cuentan en los ingresos y gastos del mes? → A: Sí, identificados como "Ajuste" en
  el gráfico por categoría.
- Q: ¿Cómo se indica el medio de pago o cobro? → A: En Mercado Pago se elige transferencia o QR; en
  Efectivo es siempre efectivo. La tarjeta no se incluye porque hoy no tengo.
- Q: ¿La app debe pedir desbloqueo para abrirse? → A: No en la primera versión; queda anotado para
  el futuro.
- Q: ¿Qué medio lleva un ajuste en Mercado Pago? → A: Se puede elegir transferencia o QR; viene
  marcada transferencia.
- Q: ¿Qué se puede cambiar al editar un ajuste? → A: Todo.
- Q: ¿Qué pasa si me equivoco? → A: Siempre tengo que poder volver atrás o deshacer, y la interfaz
  debe cumplir las heurísticas de usabilidad.
- Q: ¿Qué importancia tiene la interfaz? → A: Es fundamental: tiene que ser fácil y entendible, y
  aplicar correctamente las heurísticas, las leyes de UX, la teoría del color, los principios de
  diseño visual y la arquitectura de la información.
- Q: ¿Se aprueba el diseño antes de programarlo? → A: Sí, el de Inicio y la carga de movimientos;
  el resto se ajusta sobre la app.
- Q: ¿Modo claro u oscuro? → A: Solo oscuro.
- Q: ¿Qué estilo de colores? → A: Sobrio: grises oscuros y un color principal; verde para
  ingresos, rojo para gastos y azul para ahorro.
- Q: ¿Cómo se ven los dólares en Inicio? → A: Con un selector "Pesos / Dólares": una moneda por
  vez, y abre en pesos.
- Q: ¿Qué se cambia tras ver la primera maqueta? → A: Más gráficos; cada categoría con icono y
  color propios (sin emojis); listas desplegables en lugar de tantos botones en fila; al tocar
  "Otros" se puede crear una categoría; menos texto y más símbolos; y sin la sección "Más" mientras
  no tenga contenido.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Saber cuánta plata tengo y registrar lo que entra y sale (Priority: P1)

La primera vez cargo cuánto tengo en cada lugar y en cada moneda, separando lo disponible de lo
ahorrado. Desde ahí registro ingresos y gastos, y veo en Inicio los saldos actualizados.

**Why this priority**: Es el mínimo que responde "cuánta plata tengo y dónde está".

**Independent Test**: Cargar saldos iniciales, registrar un ingreso y un gasto, y comprobar que
los saldos por lugar y los totales por moneda son correctos.

**Acceptance Scenarios**:

1. **Given** la app sin datos, **When** cargo $200.000 en Efectivo y $100.000 en Mercado Pago como
   saldos iniciales disponibles, **Then** el disponible en pesos es $300.000 y los ingresos del mes
   son $0.
2. **Given** $100.000 en Mercado Pago, **When** registro un gasto de $15.000 desde Mercado Pago,
   **Then** Mercado Pago queda en $85.000 y los gastos del mes suben $15.000.
3. **Given** $200.000 en Efectivo, **When** registro un ingreso de $50.000 en Efectivo, **Then**
   Efectivo queda en $250.000 y los ingresos del mes suben $50.000.
4. **Given** saldos en pesos y en dólares, **When** miro Inicio, **Then** veo las cifras en pesos
   y, al tocar "Dólares", las de dólares, sin suma ni conversión entre monedas.

---

### User Story 2 - Mover mi plata y apartar ahorro (Priority: P2)

Retiro o ingreso efectivo en Mercado Pago, aparto plata como ahorro (en efectivo o en Mercado Pago)
o la vuelvo a disponible, sin que cuente como ingreso ni como gasto.

**Why this priority**: Sin esto, los saldos por lugar dejan de reflejar la realidad y los ingresos
y gastos se distorsionan.

**Independent Test**: Registrar movimientos propios entre lugares y apartados, y comprobar que
cambian los saldos, pero no el total, los ingresos ni los gastos.

**Acceptance Scenarios**:

1. **Given** $200.000 en Efectivo y $100.000 en Mercado Pago, **When** paso $50.000 de Efectivo a
   Mercado Pago, **Then** quedan $150.000 y $150.000, y el total sigue en $300.000.
2. **Given** $150.000 disponibles en Mercado Pago, **When** aparto $100.000 como ahorro ahí mismo,
   **Then** quedan $50.000 disponibles y $100.000 de ahorro en Mercado Pago, y los gastos del mes no
   cambian.
3. **Given** un movimiento propio en carga, **When** elijo el mismo lugar y apartado como origen y
   destino, **Then** la app no me deja guardarlo.
4. **Given** un mes en el que aparté $100.000 como ahorro y volví $30.000 a disponible, **When**
   miro Inicio, **Then** el ahorro neto del mes es $70.000.
5. **Given** $100.000 de ahorro en Mercado Pago, **When** los retiro y sigo guardándolos en
   efectivo, **Then** pasan a ahorro en Efectivo y ni el ahorro total ni el ahorro del mes cambian.
6. **Given** $100.000 de ahorro en Mercado Pago, **When** cargo un gasto de $20.000 desde ese
   ahorro y confirmo el aviso, **Then** el ahorro queda en $80.000, los gastos del mes suben
   $20.000, el ahorro neto del mes baja $20.000 y el disponible no cambia.

---

### User Story 3 - Revisar y corregir lo que registré (Priority: P3)

Veo el historial, lo filtro, edito o elimino movimientos, y corrijo un saldo que no coincide con
la realidad.

**Why this priority**: Permite entender en qué uso la plata y mantener los datos confiables.

**Independent Test**: Con movimientos cargados, filtrar el historial, editar uno, eliminar otro y
ajustar un saldo, verificando los resultados y los saldos.

**Acceptance Scenarios**:

1. **Given** movimientos de distintas fechas, **When** abro Historial, **Then** los veo del más
   reciente al más antiguo y distingo ingresos, gastos y movimientos propios a simple vista.
2. **Given** filtros de mes y categoría activos, **When** miro la lista, **Then** solo aparecen
   los movimientos que cumplen ambos.
3. **Given** un gasto de $15.000, **When** lo edito a $12.000, **Then** el saldo del lugar sube
   $3.000 y los gastos del mes bajan $3.000.
4. **Given** un movimiento existente, **When** lo elimino y confirmo, **Then** desaparece y los
   saldos se recalculan.
5. **Given** la app muestra $85.000 en Mercado Pago y en realidad hay $83.000, **When** corrijo el
   saldo a $83.000, **Then** se crea un gasto de $2.000 marcado como ajuste.
6. **Given** acabo de eliminar un movimiento, **When** toco "Deshacer", **Then** el movimiento y
   los saldos vuelven a como estaban.
7. **Given** un formulario con cambios sin guardar, **When** vuelvo atrás, **Then** la app pregunta
   si quiero descartarlos o seguir editando.

---

### User Story 4 - Organizar en qué uso la plata (Priority: P4)

Uso categorías predefinidas, creo las mías, las renombro o elimino, y veo gráficos de mi dinero.

**Why this priority**: Mejora la lectura de los gastos, pero la app ya es útil sin personalizarlo.

**Independent Test**: Crear, renombrar y eliminar una categoría con movimientos, y comprobar que
ninguno se pierde y que los gráficos coinciden con los datos.

**Acceptance Scenarios**:

1. **Given** una categoría con movimientos, **When** la renombro, **Then** esos movimientos
   muestran el nombre nuevo.
2. **Given** una categoría con movimientos, **When** la elimino, **Then** esos movimientos pasan a
   "Otros" y conservan el resto de sus datos.
3. **Given** gastos del mes en varias categorías, **When** miro Inicio, **Then** el gráfico por
   categoría coincide con la suma de esos gastos en la moneda mostrada.
4. **Given** gastos en el mes anterior, **When** cambio de mes en Inicio, **Then** veo los
   ingresos, gastos, ahorro neto y gráficos de ese mes, y los saldos de hoy sin cambios.
5. **Given** los gráficos en el orden por defecto, **When** oculto uno, subo otro y vuelvo a abrir
   la app, **Then** Inicio respeta lo que elegí.
6. **Given** un campo de monto vacío, **When** escribo "1000,5", **Then** se ve "1.000,5" y se
   guarda como mil con cincuenta centavos.

---

### User Story 5 - Resguardar mis datos (Priority: P5)

Exporto todo a un archivo y lo importo en otro teléfono o después de reinstalar.

**Why this priority**: Protege la información, y cobra valor cuando ya hay datos cargados.

**Independent Test**: Exportar, borrar los datos de la app, importar y comparar; importar el mismo
archivo otra vez y verificar que nada se duplica.

**Acceptance Scenarios**:

1. **Given** datos cargados, **When** exporto y luego importo en la app vacía, **Then** saldos,
   movimientos y categorías quedan iguales.
2. **Given** un archivo ya importado, **When** lo importo de nuevo, **Then** no se crea ningún
   registro duplicado y los saldos no cambian.
3. **Given** un archivo dañado o ajeno a la app, **When** intento importarlo, **Then** veo un
   mensaje de error y mis datos quedan intactos.

---

### User Story 6 - Controlar mis suscripciones y gastos fijos (Priority: P4)

Cargo una vez cada suscripción o gasto fijo y, cuando llega su fecha, lo confirmo desde Inicio.

**Why this priority**: Evita olvidar cobros que se repiten, pero la app ya es útil sin esto.

**Independent Test**: Crear una suscripción que venza hoy y comprobar que los saldos cambian recién
al confirmarla.

**Acceptance Scenarios**:

1. **Given** una suscripción de $5.000 que vence hoy, **When** abro Inicio, **Then** la veo como
   pendiente y los saldos y gastos no cambiaron.
2. **Given** ese pendiente, **When** cambio el monto a $5.500 y confirmo, **Then** se crea un gasto
   de $5.500, el pendiente desaparece y vuelve a aparecer en el siguiente vencimiento.
3. **Given** un pendiente que este mes no me cobraron, **When** lo omito, **Then** no se crea ningún
   gasto.
4. **Given** un vencimiento omitido por error, **When** toco "Volver a pendiente" en Suscripciones,
   **Then** vuelve a aparecer en Inicio.

---

### User Story 7 - Cumplir mi meta de ahorro (Priority: P4)

Defino cuánto quiero ahorrar como mínimo por mes y veo si lo cumplí.

**Why this priority**: Ayuda a ahorrar, pero depende de que ya se registren movimientos.

**Independent Test**: Definir una meta, apartar ahorro y comprobar el estado que muestra Inicio.

**Acceptance Scenarios**:

1. **Given** una meta de $100.000, **When** el ahorro neto del mes es $80.000, **Then** Inicio indica
   que no se cumplió y que faltan $20.000.
2. **Given** una meta del 10% y $800.000 de ingresos "Sueldo", **When** el ahorro neto es $80.000,
   **Then** figura cumplida; con $100.000, figura superada por $20.000.
3. **Given** un mes anterior con meta de $100.000, **When** cambio la meta a $150.000, **Then** ese
   mes sigue evaluado con $100.000.

### Edge Cases

- Una suscripción vence un día que el mes no tiene (por ejemplo, el 31): vence el último día.
- Pasa más de un período sin abrir la app: queda un pendiente por cada vencimiento no confirmado ni
  omitido.
- Cambiar la frecuencia con pendientes atrasados: se avisa que se van a descartar y se pide
  confirmación.
- Meta en porcentaje en un mes sin ingresos "Sueldo": se muestra que todavía no se puede calcular.
- Editar o eliminar una suscripción no cambia los gastos ya confirmados.
- Un gasto, movimiento propio, edición o eliminación deja un saldo negativo: la app avisa y
  permite confirmar.
- Monto vacío, cero o negativo: no se puede guardar.
- Cambiar la fecha a otro mes: los resúmenes de ambos meses se actualizan.
- Editar el tipo, lugar o moneda de un movimiento: se revierte su efecto anterior y se aplica el
  nuevo.
- Corregir un saldo con el mismo valor que ya muestra: no se crea ningún ajuste.
- Crear o renombrar una categoría con un nombre ya usado: no se permite.
- Importar un archivo con un registro que existe con otros datos: se conserva la versión
  modificada más recientemente.
- Mes o filtros sin movimientos: se muestra un estado vacío, con los resúmenes en cero.
- Importar un archivo que contiene un movimiento eliminado después de exportarlo: el movimiento
  vuelve a aparecer y los saldos se recalculan.
- Elegir una fecha u hora futura: no se puede guardar.
- Cerrar la app o hacer otro cambio: ya no se puede deshacer el anterior; se corrige editando.
- Importar deja un saldo negativo: el resultado de la importación lo informa y se puede deshacer.

## Requirements *(mandatory)*

### Functional Requirements

**Saldos**

- **FR-001**: La app MUST manejar dos lugares (Efectivo y Mercado Pago), cada uno con dos
  apartados, disponible y ahorro, y cada apartado con un saldo en pesos y otro en dólares.
- **FR-002**: En el primer uso, la app MUST pedir los saldos iniciales (cero si se omiten), que no
  cuentan como ingresos y se pueden editar después.
- **FR-003**: Cada saldo MUST ser igual a su saldo inicial más el efecto de todos los movimientos
  guardados, sin errores de redondeo, con montos de hasta dos decimales.
- **FR-004**: La app MUST mostrar por moneda el disponible (suma de ambos lugares, sin el ahorro),
  el ahorro (suma de ambos lugares) y el total (disponible más ahorro), y MUST NOT sumar ni
  convertir entre monedas.

**Movimientos**

- **FR-005**: La app MUST permitir registrar ingresos (entran al disponible de Efectivo o Mercado
  Pago) y gastos (salen del disponible o, con un aviso que se debe confirmar, directamente del
  ahorro).
- **FR-006**: La app MUST permitir movimientos propios en una misma moneda entre dos combinaciones
  distintas de lugar y apartado, sin contarlos como ingreso ni gasto.
- **FR-007**: Cada movimiento MUST conservar tipo, monto, moneda, fecha y hora, origen (en un
  ingreso, el lugar donde entra), apartado del que sale o al que entra, destino si es un movimiento
  propio, medio (efectivo, transferencia o QR)
  y forma de carga, asignada automáticamente como "manual" o, si se confirmó desde un pendiente,
  "suscripción". En un ingreso o gasto, el medio
  es efectivo si el lugar es Efectivo, y transferencia o QR si es Mercado Pago. En un
  movimiento propio se asigna solo: efectivo si interviene Efectivo y transferencia si no.
- **FR-008**: Ingresos y gastos MUST tener una categoría y MAY tener una contraparte (a quién le
  di o transferí, o quién me dio o transfirió). Todo movimiento MAY tener una nota. Los
  movimientos propios no llevan categoría ni contraparte.
- **FR-009**: Al cargar, la app MUST completar la fecha y hora actuales, la moneda pesos, el lugar
  y la categoría usados la última vez y el medio según el lugar (Efectivo: efectivo; Mercado Pago:
  el último usado, o transferencia la primera vez). Todos los que admitan otra opción MUST poder
  cambiarse. Un gasto MUST salir del disponible salvo que se elija
  ahorro expresamente.
- **FR-010**: Las personas usuarias MUST poder editar cualquier movimiento, y eliminarlo con una
  confirmación; los saldos y resúmenes MUST recalcularse de inmediato.
- **FR-011**: La app MUST avisar antes de guardar un cambio que deje un saldo negativo y permitir
  confirmarlo.
- **FR-012**: Las personas usuarias MUST poder corregir el saldo real de cualquier lugar, apartado
  y moneda, viendo también la suma del lugar para compararla con la realidad. La diferencia MUST
  registrarse como un ingreso o gasto marcado como ajuste (en un ajuste, también el ingreso puede
  entrar al ahorro), que se ve, edita y elimina como los demás y cuenta en los totales del mes. Un
  ajuste MUST crearse con la categoría "Ajuste", visible en el gráfico por categoría si es un gasto,
  que no se puede renombrar, eliminar ni elegir en la carga común. En Mercado Pago, su medio MUST
  poder ser transferencia (sugerido) o QR. Al editar un ajuste MUST poder cambiarse todo; si se le
  cambia la categoría o pasa a movimiento propio, deja de ser ajuste.

**Categorías**

- **FR-013**: La app MUST incluir categorías predefinidas de gasto (Comida, Transporte, Hogar,
  Servicios, Salud, Ocio, Otros) y de ingreso (Sueldo, Ventas, Regalos, Otros).
- **FR-014**: Las personas usuarias MUST poder crear, renombrar y eliminar categorías. Al eliminar
  una, sus movimientos MUST pasar a "Otros". "Otros" y "Sueldo" (que usa la meta de ahorro) no se
  pueden eliminar ni renombrar. Cada categoría
  MUST tener un icono y un color propios, elegidos al crearla. Al elegir "Otros" en la carga, la
  app MUST ofrecer crear una categoría nueva sin salir del formulario.

**Suscripciones y gastos fijos**

- **FR-034**: Las personas usuarias MUST poder crear, editar y eliminar suscripciones o gastos fijos
  mensuales o anuales con nombre, monto, moneda, frecuencia, día de cobro (y mes, si es anual),
  categoría, lugar y medio. Si al cambiar la frecuencia hay pendientes atrasados, la app MUST avisar
  que se van a descartar y pedir confirmación.
- **FR-035**: Desde su día de cobro, cada una MUST aparecer como pendiente en Inicio, sin afectar
  saldos ni totales hasta confirmarla. Al confirmar se puede cambiar el monto y la fecha; también se
  puede omitir ese vencimiento. MUST NOT registrarse ningún gasto sin confirmación. Los pendientes de
  pesos y de dólares MUST verse siempre, sin importar la moneda elegida. Un vencimiento omitido MUST
  poder volver a pendiente desde Suscripciones.

**Meta de ahorro**

- **FR-036**: Las personas usuarias MUST poder definir, cambiar y quitar una meta mínima de ahorro
  mensual, como monto fijo o como porcentaje de los ingresos del mes con categoría "Sueldo". Cambiarla
  o quitarla MUST valer desde el mes actual; los meses anteriores conservan la suya.
- **FR-037**: Inicio MUST mostrar para el mes elegido la meta, lo ahorrado y si se cumplió, no se
  cumplió o se superó, indicando cuánto falta o sobra. Lo ahorrado es el ahorro neto del mes en
  pesos (FR-016); los dólares no cuentan ni se convierten. El avance se muestra con una barra en
  la tarjeta de Ahorro.

**Pantallas**

- **FR-015**: Inicio MUST mostrar, con un selector "Pesos / Dólares" que abre en pesos y una moneda
  por vez, el disponible como cifra principal y
  aparte el ahorro, ambos detallados por lugar; el total; y los ingresos, gastos y ahorro neto de
  un mes. MUST abrir en el mes actual y permitir cambiar a otro; los saldos siempre son los de hoy.
- **FR-016**: El ahorro neto del mes MUST calcularse, por moneda, como lo que pasó de disponible a
  ahorro menos lo que pasó de ahorro a disponible y lo gastado directamente del ahorro en el mes.
  Mover ahorro entre lugares, los saldos iniciales y los ajustes no cuentan. Puede ser negativo.
- **FR-017**: Inicio MUST incluir gráficos de la moneda elegida: "Dónde está tu dinero" (qué parte
  de los ingresos del mes se gastó, se ahorró y quedó libre; un ahorro negativo cuenta como cero; si
  gastos más ahorro superan los ingresos, se muestra cuánto se excedió),
  gastos del mes por categoría, gastos del mes por día, ingresos frente a gastos de los últimos 6
  meses y evolución del ahorro en los últimos 6 meses. Por defecto van en este orden bajo el
  ahorro: "Dónde está tu dinero", gastos por categoría, resumen del mes y los demás.
- **FR-038**: Inicio MUST saludar con "Bienvenido, Abril" y permitir ocultar y mostrar los saldos
  todos los montos de Inicio (saldos, meta, pendientes y gráficos) con un botón de ojo; la elección
  MUST conservarse.
- **FR-032**: Las personas usuarias MUST poder elegir qué gráficos se muestran en Inicio y en qué
  orden. El resumen del mes se puede reordenar, pero no ocultar; los saldos quedan siempre arriba.
  La elección MUST conservarse al cerrar la app.
- **FR-018**: Inicio MUST tener un botón de carga rápida que abra el registro de un movimiento con
  "Gasto" ya elegido; se puede cambiar el tipo. No se permiten fechas ni horas futuras.
- **FR-019**: Historial MUST listar los movimientos del más reciente al más antiguo, agrupados por
  día, y distinguir visualmente ingresos, gastos, movimientos propios, ajustes y gastos confirmados
  desde una suscripción, sin depender solo del color.
- **FR-020**: Historial MUST permitir combinar filtros por mes, tipo, lugar, moneda y categoría,
  con accesos directos arriba para Todos, Ingresos y Gastos.
  El filtro por lugar MUST ofrecer Efectivo, Mercado Pago y Ahorro (cualquier movimiento que
  afecte un ahorro), e incluir movimientos propios donde coincida el origen o el destino.

**Datos**

- **FR-021**: Las personas usuarias MUST poder exportar a un archivo todos sus datos: saldos
  iniciales, movimientos, categorías, suscripciones y metas de ahorro.
- **FR-022**: La importación MUST combinar el archivo con los datos existentes sin duplicar
  registros, informar el resultado y no modificar nada si el archivo es inválido. Si la app no tiene
  movimientos, las categorías predefinidas que no estén en el archivo MUST quitarse, salvo que las use
  una suscripción, para que las categorías queden como al exportar.

**Errores y usabilidad**

- **FR-025**: Todas las pantallas, formularios y diálogos MUST permitir volver atrás o cancelar sin
  guardar, también con el gesto de atrás del teléfono. Si hay cambios sin guardar, la app MUST
  preguntar antes de descartarlos.
- **FR-026**: Después de guardar, editar o eliminar un movimiento, corregir un saldo, cambiar
  saldos iniciales, categorías, suscripciones o la meta, omitir un
  pendiente o volver a activarlo, o importar, la app MUST confirmar lo hecho y ofrecer "Deshacer"
  durante 10 segundos, que deja los datos como estaban. Los saldos del primer uso se corrigen desde
  "Saldos iniciales".
- **FR-027**: La interfaz MUST cumplir las heurísticas de usabilidad de Nielsen: mostrar el
  resultado de cada acción, usar palabras simples y siempre los mismos nombres, prevenir errores
  antes que avisarlos, mostrar las opciones sin obligar a recordarlas y explicar cada error con la
  forma de resolverlo.

**Diseño de la interfaz**

- **FR-028**: La interfaz MUST aplicar las leyes de UX de forma comprobable:
  - Hick: una sola acción principal por pantalla; en la carga, apartado y medio quedan plegados en
    "Ver más"; fecha y hora, contraparte y nota se ven debajo de la categoría como opcionales.
  - Fitts: botones y zonas táctiles de 48×48 dp como mínimo; la acción principal es grande y está
    abajo, al alcance del pulgar.
  - Tesler: la app resuelve la complejidad que pueda (valores sugeridos, medio automático, cálculos).
  - Jakob: usa los controles y gestos habituales de Android.
  - Miller y Gestalt: la información se agrupa en pocos bloques, con lo relacionado junto.
  - Von Restorff: la cifra disponible es lo que más se destaca en Inicio.
  - Doherty: cada toque muestra una respuesta en menos de 0,4 segundos.
- **FR-029**: La app MUST verse siempre en modo oscuro, con grises oscuros, un color principal y
  color con significado: verde para ingresos, rojo para gastos, azul para ahorro y azul claro con
  icono de intercambio para movimientos propios. El texto MUST tener un contraste mínimo de 4,5:1 (3:1 en texto grande e
  íconos) y el color MUST NOT ser la única forma de transmitir algo. Los símbolos MUST ser iconos
  dibujados (no emojis) y reemplazar texto cuando se entiendan solos; si no, llevan una palabra
  corta. Las opciones de moneda, mes, lugar, apartado y medio MUST elegirse en listas desplegables.
  La estética MUST seguir siempre la [maqueta](./mockups/inicio-carga.html), también en lo que no
  aparece en ella. Los gráficos usan azules y violetas; verde y rojo solo distinguen ingresos de
  gastos.
- **FR-030**: El diseño MUST mantener jerarquía, equilibrio, alineación y armonía: espaciado en
  múltiplos de 4 dp, no más de cuatro tamaños de letra por pantalla y el mismo estilo para los
  mismos elementos. La información MUST estar a no más de dos toques de la barra principal, y la
  app MUST respetar el tamaño de letra del teléfono sin cortar contenido.
- **FR-031**: Antes de programar Inicio y la carga de movimientos, la persona usuaria MUST ver y
  aprobar una maqueta navegable de ambas.

**Generales**

- **FR-023**: Todas las funciones MUST estar disponibles sin conexión, con los datos guardados en
  el teléfono.
- **FR-024**: La interfaz MUST estar en español y mostrar los montos con formato argentino,
  identificando siempre la moneda.
- **FR-033**: Todo campo de monto MUST poner los puntos de miles mientras se escribe (1000 se ve
  como 1.000). La coma MUST separar los centavos, con hasta dos decimales, y los puntos no se
  escriben a mano.

### Key Entities

- **Lugar**: Efectivo o Mercado Pago.
- **Apartado**: disponible o ahorro, dentro de un lugar.
- **Saldo inicial**: monto de partida de un lugar y apartado en una moneda.
- **Movimiento**: ingreso, gasto o movimiento propio, con los datos de FR-007 y FR-008. Puede
  estar marcado como ajuste.
- **Categoría**: nombre, tipo (ingreso o gasto), icono y color; agrupa movimientos.
- **Suscripción**: gasto fijo mensual o anual con los datos de FR-034; cada vencimiento queda
  pendiente, confirmado u omitido.
- **Meta de ahorro**: monto fijo o porcentaje, con el mes desde el que vale.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Un gasto habitual se registra desde Inicio en menos de 10 segundos, ingresando solo
  el monto y confirmando.
- **SC-002**: Al abrir la app se ve cuánto hay disponible y cuánto ahorrado en pesos en cada lugar
  sin ningún toque adicional, y en dólares con un toque.
- **SC-003**: El 100% de los saldos coincide con saldos iniciales más movimientos, después de
  cualquier alta, edición, eliminación o ajuste.
- **SC-004**: Con 5.000 movimientos, Inicio e Historial muestran su contenido en menos de 2
  segundos.
- **SC-005**: Exportar e importar en una app vacía recupera el 100% de los datos, y reimportar
  genera 0 duplicados.
- **SC-006**: El 100% de las funciones puede usarse en modo avión.
- **SC-007**: El 100% de los cambios de FR-026 se pueden deshacer con un toque, y de cualquier
  pantalla se puede volver atrás.
- **SC-008**: Sin ayuda, la persona usuaria encuentra cuánto tiene ahorrado, carga un gasto y lo
  deshace al primer intento.

## Assumptions

- Hay una sola persona usuaria; no hay cuentas ni inicio de sesión. El nombre del saludo es fijo.
- La separación entre disponible y ahorro es propia de la app; no hace falta que la plata esté
  separada físicamente ni en Mercado Pago.
- Los meses son calendario, según la hora del teléfono.
- La persona usuaria cuida el archivo exportado; no lleva contraseña.
- Quedan fuera de alcance: lectura de notificaciones y comprobantes, compra y venta de dólares,
  bancos y presupuestos.
- Esta primera versión es un MVP básico y funcional, que se mejorará después.
- Es una app Android; las tecnologías con las que se construye están en [plan.md](./plan.md).
- A futuro, fuera de la primera versión: bloqueo de la app con huella o PIN, compra y venta de
  dólares, recordatorio para exportar los datos cada tanto, y tarjeta como medio de pago.