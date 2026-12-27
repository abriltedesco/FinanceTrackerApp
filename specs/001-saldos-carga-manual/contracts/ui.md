# Contrato de pantallas

Toda la interfaz está en español. Montos en formato argentino: `$ 1.234,50` y `US$ 1.234,50`.

## Navegación

Barra inferior con **Inicio**, el botón **＋** (cargar) en el centro e **Historial**. No hay
sección "Más": desde la historia 3, las funciones restantes se abren con un icono de ajustes en el
encabezado de Inicio.

La maqueta de referencia es [inicio-carga.html](../mockups/inicio-carga.html).

## Volver y deshacer (todas las pantallas)

- Cada pantalla secundaria tiene flecha para volver y cada diálogo tiene **Cancelar**; el gesto de
  atrás del teléfono hace lo mismo.
- Con cambios sin guardar, volver pregunta: **Descartar** o **Seguir editando**.
- Después de cada cambio aparece un aviso abajo con lo que se hizo y **Deshacer** (10 segundos).
- Los errores se muestran junto al campo y dicen cómo resolverlos.
- Las mismas acciones usan siempre el mismo nombre, ícono y lugar.

## Diseño visual

Solo modo oscuro, con paleta fija (sin color dinámico). Grises oscuros, un color principal; verde
para ingresos, rojo para gastos, azul para ahorro y neutro para movimientos propios, siempre con
ícono, signo o texto. Las reglas comprobables son FR-028 a FR-030 de la spec.

## Primer uso

Saldos iniciales por lugar, apartado y moneda (vacío = 0). Acciones: **Empezar** e **Importar un
archivo**.

## Inicio

1. Lista desplegable **Pesos / Dólares** en el encabezado (abre en pesos); todo lo que sigue es de
   la moneda elegida. **Disponible** destacado, **Ahorro** y **Total**, con detalle por lugar.
2. Gráfico circular de dónde está el dinero hoy.
3. Lista desplegable de mes (abre en el actual; sin meses futuros).
4. Ingresos, gastos y ahorro neto del mes.
5. Gráficos: gastos por categoría (circular, con icono y color), gastos por día, ingresos frente a
   gastos de 6 meses y evolución del ahorro. Un saldo negativo no ocupa porción y figura escrito.

Sin movimientos en dólares, se muestra en cero.

## Carga y edición

- Orden: monto (con teclado numérico abierto) y moneda, tipo (tres botones con icono: Gasto,
  Ingreso, Mover), lugar, apartado y categoría. Medio, fecha y hora, contraparte y nota quedan
  plegados en **Más detalles**. Con los valores sugeridos alcanza con escribir el monto y tocar
  **Guardar** (botón grande, abajo).
- Moneda, lugar, apartado y medio son listas desplegables. La categoría es una grilla de iconos
  de colores.
- Al elegir **Otros** aparece **Nueva categoría**: nombre, icono y color; no admite nombres
  repetidos y al crearla queda seleccionada.
- En `PROPIO` se eligen origen y destino; se ocultan categoría, contraparte y medio.
- En `INGRESO` no se elige apartado.
- **Guardar** queda deshabilitado con monto inválido, origen igual a destino o fecha futura.
- Antes de guardar se confirma si el gasto sale del ahorro o si algún saldo quedaría negativo.
- Al editar aparece **Eliminar**, con confirmación; si deja un saldo negativo, el aviso lo indica.
- Al editar un ajuste se puede cambiar todo, y "Ajuste" aparece como su categoría.

## Historial

Lista del más reciente al más antiguo. Filtros combinables: mes, tipo, lugar (Efectivo, Mercado
Pago, Ahorro), moneda y categoría. Ingresos, gastos, movimientos propios y ajustes se distinguen
por ícono, signo y texto, además del color. Tocar un movimiento abre la edición. Sin resultados se
muestra un estado vacío.

## Ajustes (icono en Inicio, desde la historia 3)

- **Corregir saldos**: elegir lugar, apartado y moneda; muestra disponible, ahorro y la suma del
  lugar; se ingresa el saldo real y se confirma la diferencia. En Mercado Pago se puede elegir
  transferencia (marcada) o QR.
- **Saldos iniciales**: editar.
- **Categorías**: crear, renombrar y eliminar.
- **Exportar** e **Importar**: con mensaje de resultado o de error.
