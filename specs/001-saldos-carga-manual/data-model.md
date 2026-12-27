# Data Model: Saldos y movimientos con carga manual

## Valores fijos (se guardan como texto)

| Nombre | Valores |
|---|---|
| Lugar | `EFECTIVO`, `MERCADO_PAGO` |
| Apartado | `DISPONIBLE`, `AHORRO` |
| Moneda | `ARS`, `USD` |
| Tipo | `INGRESO`, `GASTO`, `PROPIO` |
| Medio | `EFECTIVO`, `TRANSFERENCIA`, `QR` |
| Forma de carga | `MANUAL` |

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
| system | booleano | "Otros" y "Ajuste": no se renombran ni eliminan |
| updatedAt | entero (instante) | |

"Ajuste" no aparece al cargar un movimiento común. Al eliminar una categoría, sus movimientos pasan
a "Otros" del mismo `kind` en una sola transacción y se actualiza su `updatedAt`.

## Cálculos

Para cada lugar, apartado y moneda:

`saldo = saldo inicial + suma de montos con ese destino − suma de montos con ese origen`

- **Disponible**: suma de los saldos `DISPONIBLE`. **Ahorro**: suma de los `AHORRO`. **Total**:
  ambos.
- **Ingresos / gastos del mes**: suma por tipo y moneda, incluidos los ajustes.
- **Ahorro neto del mes**: entradas a `AHORRO` − salidas de `AHORRO`, sin ajustes.
- **Mes**: calendario, en la zona horaria actual del teléfono.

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
(alta, edición, eliminación, corrección, saldos iniciales, categorías o importación). "Deshacer"
los restaura tal como estaban, en una sola transacción. Un cambio nuevo reemplaza al anterior y al
cerrar la app se pierde. No se guarda en la base ni en el archivo exportado.

## Valores sugeridos al cargar

Tipo `GASTO`, moneda `ARS`, fecha y hora actuales y apartado `DISPONIBLE`. Lugar y categoría salen
del último movimiento creado (`createdAt`) del mismo tipo, sin contar ajustes; la primera vez,
Efectivo y "Otros". El medio depende del lugar: `EFECTIVO` en Efectivo; en Mercado Pago, el último
usado allí, o `TRANSFERENCIA`. En `PROPIO`, origen y destino salen del último movimiento propio; la
primera vez, Efectivo disponible → Mercado Pago disponible.
