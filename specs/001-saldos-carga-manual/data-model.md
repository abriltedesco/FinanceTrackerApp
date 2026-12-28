# Data Model: Saldos y movimientos con carga manual

## Valores fijos (se guardan como texto)

| Nombre | Valores |
|---|---|
| Lugar | `EFECTIVO`, `MERCADO_PAGO` |
| Apartado | `DISPONIBLE`, `AHORRO` |
| Moneda | `ARS`, `USD` |
| Tipo | `INGRESO`, `GASTO`, `PROPIO` |
| Medio | `EFECTIVO`, `TRANSFERENCIA`, `QR` |
| Forma de carga | `MANUAL`, `SUSCRIPCION` |
| Frecuencia | `MENSUAL`, `ANUAL` |
| Resolución | `CONFIRMADO`, `OMITIDO` |
| Tipo de meta | `MONTO`, `PORCENTAJE`, `SIN_META` |

Agregar un banco o un medio es sumar un valor, sin cambiar las tablas (principio XI).

## Movimiento

| Campo | Tipo | Reglas |
|---|---|---|
| id | texto (UUID) | Identidad para combinar al importar |
| type | Tipo | |
| amountMinor | entero | Centavos; de 1 a 99999999999999 |
| currency | Moneda | |
| occurredAt | entero (instante) | No puede ser futuro |
| fromPlace, fromPocket | Lugar, Apartado | Obligatorios en `GASTO` y `PROPIO`; vacíos en `INGRESO` |
| toPlace, toPocket | Lugar, Apartado | Obligatorios en `INGRESO` y `PROPIO`; vacíos en `GASTO` |
| method | Medio | Ver reglas |
| categoryId | texto | Obligatorio en `INGRESO` y `GASTO`; vacío en `PROPIO` |
| counterparty | texto opcional | Solo `INGRESO` y `GASTO` |
| note | texto opcional | |
| loadMethod | Forma de carga | Automático |
| createdAt, updatedAt | entero (instante) | Automáticos |

El "origen" de FR-007 es `from*` en gastos y movimientos propios, y `to*` en ingresos.

**Reglas**

- `PROPIO`: origen y destino difieren en lugar o apartado.
- `INGRESO`: `toPocket` es `DISPONIBLE`, salvo que sea un ajuste.
- Medio en `INGRESO`/`GASTO`: `EFECTIVO` si el lugar es Efectivo; `TRANSFERENCIA` o `QR` si es
  Mercado Pago. En `PROPIO`: `EFECTIVO` si interviene Efectivo, si no `TRANSFERENCIA`.
- Es ajuste si su categoría es una de las dos categorías "Ajuste".
- Eliminar borra el registro definitivamente.

## Saldo inicial

Clave: lugar + apartado + moneda (8 filas).

| Campo | Tipo | Reglas |
|---|---|---|
| amountMinor | entero | Cero o mayor |
| updatedAt | entero (instante) | `0` si la persona no lo cargó |

Que las 8 filas existan indica que el primer uso ya se completó.

## Categoría

| Campo | Tipo | Reglas |
|---|---|---|
| id | texto | Fijo en las predefinidas, UUID en las propias |
| name | texto | No vacío; único por `kind`, sin distinguir mayúsculas ni acentos |
| kind | `INGRESO` o `GASTO` | No cambia |
| icon | texto | Clave de un icono incluido en la app |
| color | texto `#RRGGBB` | Uno de la paleta de la app |
| system | booleano | "Otros", "Sueldo" y "Ajuste": no se renombran ni eliminan |
| updatedAt | entero (instante) | |

"Ajuste" no aparece al cargar un movimiento común. Al eliminar una categoría, sus movimientos pasan
a "Otros" del mismo `kind` en una sola transacción y se actualiza su `updatedAt`; las suscripciones
que la usaban también pasan a "Otros".

## Suscripción

| Campo | Tipo | Reglas |
|---|---|---|
| id | texto (UUID) | |
| name | texto | No vacío |
| amountMinor | entero | Mismos límites que un movimiento |
| currency | Moneda | |
| frequency | Frecuencia | |
| dueDay | entero | De 1 a 31; si el mes no lo tiene, vence el último día |
| dueMonth | entero opcional | De 1 a 12; obligatorio solo si es `ANUAL` |
| categoryId | texto | Categoría de `GASTO`, nunca "Ajuste" |
| place, method | Lugar, Medio | Mismas reglas que un gasto |
| startDate | fecha | Alta, o último cambio de frecuencia; no hay vencimientos anteriores |
| updatedAt | entero (instante) | |

## Resolución de vencimiento

Clave: `subscriptionId` + `period` (`AAAA-MM` si es mensual, `AAAA` si es anual).

| Campo | Tipo | Reglas |
|---|---|---|
| status | Resolución | |
| movementId | texto opcional | Solo si es `CONFIRMADO` |
| updatedAt | entero (instante) | |

- Un vencimiento está **pendiente** si su fecha está entre `startDate` y hoy y no tiene resolución.
- **Confirmar** crea, en una transacción, la resolución y un `GASTO` desde `DISPONIBLE` con
  `loadMethod` `SUSCRIPCION` e id `sub-<subscriptionId>-<period>`, así no se duplica al importar.
  Monto y fecha se sugieren (la fecha es la del vencimiento) y se pueden cambiar. Valen los avisos
  de saldo negativo y la prohibición de fechas futuras.
- **Omitir** crea la resolución sin movimiento.
- **Volver a pendiente** borra una resolución `OMITIDO` cuya fecha no sea anterior a `startDate`.
- Cambiar la frecuencia actualiza `startDate`; si eso descarta pendientes, antes se confirma.
- Editar o eliminar el gasto confirmado no vuelve a abrir el pendiente.
- Eliminar la suscripción borra sus resoluciones y conserva los gastos.

## Meta de ahorro

Clave: `month` (`AAAA-MM`).

| Campo | Tipo | Reglas |
|---|---|---|
| type | Tipo de meta | |
| value | entero | Centavos ARS mayores que cero, o porcentaje de 1 a 100; 0 en `SIN_META` |
| updatedAt | entero (instante) | |

La meta de un mes es la fila con el mayor `month` menor o igual a él. Definir, cambiar o quitar
escribe la fila del mes actual (quitar usa `SIN_META`).

## Preferencias de Inicio

En `SharedPreferences`, fuera de la base y del archivo exportado: orden de los widgets
(`DONDE`, `GASTOS`, `RESUMEN`, `POR_DIA`, `SEIS_MESES`, `AHORRO`), cuáles están ocultos (`RESUMEN`
no se puede) y si los saldos están ocultos.

## Cálculos

Para cada lugar, apartado y moneda:

`saldo = saldo inicial + suma de montos con ese destino − suma de montos con ese origen`

- **Disponible**: suma de los saldos `DISPONIBLE`. **Ahorro**: suma de los `AHORRO`. **Total**:
  ambos.
- **Ingresos / gastos del mes**: suma por tipo y moneda, incluidos los ajustes.
- **Ahorro neto del mes**: entradas a `AHORRO` − salidas de `AHORRO`, sin ajustes.
- **Mes**: calendario, en la zona horaria actual del teléfono.
- **Dónde está tu dinero**: con `I` = ingresos, `G` = gastos y `A` = ahorro neto del mes (cero si es
  negativo): libre = máximo(`I − G − A`, 0) y exceso = máximo(`G + A − I`, 0). Gastado, ahorrado y
  libre se expresan como porcentaje de `I`; con exceso no hay libre y se muestra el monto excedido.
  Si `I` es cero, no hay porcentajes.
- **Meta del mes** (solo `ARS`): el monto, o el porcentaje de los ingresos del mes con categoría
  "Sueldo", redondeado al centavo. Con porcentaje y sin ingresos "Sueldo", sin calcular.
- **Estado de la meta**: no cumplida si ahorro neto < meta, cumplida si es igual, superada si es
  mayor. La barra muestra ahorro neto / meta, limitado entre 0 % y 100 %.

## Corrección de saldo

`diferencia = saldo real − saldo calculado`. Si es positiva se crea un `INGRESO`; si es negativa,
un `GASTO`, con la categoría "Ajuste" y la fecha actual. Si es cero no se crea nada. El saldo real
ingresado es cero o mayor. El medio es `EFECTIVO` en Efectivo; en Mercado Pago, `TRANSFERENCIA`
(sugerido) o `QR`.

Al editar un ajuste se puede cambiar todo. "Ajuste" sigue disponible como su categoría (la del
`kind` que corresponda al tipo). Si se elige otra categoría o pasa a `PROPIO`, deja de ser ajuste;
un ingreso que deja de ser ajuste entra a `DISPONIBLE`.

## Deshacer

El repositorio guarda en memoria el estado anterior de los registros que tocó el último cambio
(alta, edición, eliminación, corrección, saldos iniciales, categorías, suscripciones, confirmar u
omitir un vencimiento o volverlo a pendiente, meta o importación). "Deshacer"
los restaura tal como estaban, en una sola transacción. Un cambio nuevo reemplaza al anterior y al
cerrar la app se pierde. No se guarda en la base ni en el archivo exportado.

## Valores sugeridos al cargar

Tipo `GASTO`, moneda `ARS`, fecha y hora actuales y apartado `DISPONIBLE`. Lugar y categoría salen
del último movimiento creado (`createdAt`) del mismo tipo, sin contar ajustes; la primera vez,
Efectivo y "Otros". El medio depende del lugar: `EFECTIVO` en Efectivo; en Mercado Pago, el último
usado allí, o `TRANSFERENCIA`. En `PROPIO`, origen y destino salen del último movimiento propio; la
primera vez, Efectivo disponible → Mercado Pago disponible.
