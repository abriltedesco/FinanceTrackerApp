# Contrato de pantallas

Toda la interfaz está en español. Montos en formato argentino: `$ 1.234,50` y `US$ 1.234,50`.

## Navegación

Barra inferior con **Inicio**, el botón **＋** (cargar) en el centro e **Historial**. No hay
sección "Más": desde la historia 3, las funciones restantes se abren con un icono de ajustes en el
encabezado de Inicio.

La [maqueta](../mockups/inicio-carga.html) define la estética. El comportamiento es el de este
contrato y la spec, aunque la maqueta no lo muestre o muestre datos de ejemplo.

## Volver y deshacer (todas las pantallas)

- Cada pantalla secundaria tiene flecha para volver y cada diálogo tiene **Cancelar**; el gesto de
  atrás del teléfono hace lo mismo.
- Con cambios sin guardar, volver pregunta: **Descartar** o **Seguir editando**.
- Después de cada cambio aparece un aviso abajo con lo que se hizo y **Deshacer** (10 segundos).
- Los errores se muestran junto al campo y dicen cómo resolverlos.
- Las mismas acciones usan siempre el mismo nombre, ícono y lugar.

## Diseño visual

Solo modo oscuro, con paleta fija (sin color dinámico). Las reglas comprobables son FR-028 a FR-030.
Toda pantalla nueva reutiliza estos valores y componentes de la maqueta.

| Elemento | Valor |
|---|---|
| Fondo / superficie / superficie 2 / línea | `#0C1220` / `#161E30` / `#1F293D` / `#2E3A52` |
| Texto / texto secundario | `#EEF1F7` / `#A3ADC2` |
| Principal / texto sobre principal | `#6C9CE6` / `#0A1530` |
| Ingreso / gasto / ahorro y movimientos propios | `#5FCF98` / `#FF7F80` / `#78AEFB` |
| Series de gráficos | `#5B9CF0`, `#4FC3C7`, `#8B7CF0`, `#8FC7FF`, `#3F6FC4`, `#B3A8FF`, `#7FA3B8` |
| Fuente | Plus Jakarta Sans; títulos y montos principales en negrita fuerte |
| Tamaños de letra | 36, 20, 16 y 13 sp; 28 sp el título de Inicio e Historial |
| Radios | tarjeta 20, campo 14, sub-tarjeta 12, barra inferior 28 dp; chips y botón principal en píldora |
| Tarjetas | degradado azul oscuro mate con borde blanco al 7 %; sin brillos |

- Barra inferior flotante, `+` circular sin resplandor y subrayado azul en la pestaña activa.
- Iconos de línea de la maqueta; las categorías en círculo con su color.
- **Guardar** es azul sólido también deshabilitado, con menor opacidad.
- Ningún tamaño de letra nuevo: en cada pantalla se usan como máximo cuatro.

## Primer uso

Saldos iniciales por lugar, apartado y moneda (vacío = 0). Acciones: **Empezar** e **Importar un
archivo**.

## Inicio

1. Encabezado: **Bienvenido, Abril**, lista desplegable **Pesos / Dólares** (abre en pesos) e icono
   de ajustes. Todo lo que sigue es de la moneda elegida.
2. Tarjeta **Disponible**, con botón de ojo y sub-tarjetas Efectivo y M. Pago.
3. Tarjeta **Ahorro**: total ahorrado, avance de la meta, detalle por lugar (se pliega) y **Total**.
   Solo en pesos, la barra indica mes, estado (no cumplida, cumplida o superada) y cuánto falta o
   sobra. Sin meta, ofrece **Definir meta**.
4. **Pendientes**, solo si hay, de pesos y de dólares aunque se esté viendo la otra moneda: nombre,
   monto y fecha, con **Confirmar** (permite cambiar monto y
   fecha) y **Omitir**.
5. Lista desplegable de mes (abre en el actual; sin meses futuros). Afecta la meta y los widgets.
6. Widgets, en el orden y con la visibilidad elegidos. Por defecto: **Dónde está tu dinero**
   (circular con leyenda lateral: gastado, ahorrado y libre sobre los ingresos del mes, o el monto
   excedido; la flecha abre Historial), gastos por categoría, resumen del mes,
   gastos por día, ingresos frente a gastos de 6 meses y evolución del ahorro.

Con el ojo activado, todos los montos de Inicio (saldos, meta, pendientes y gráficos) muestran
`••••`. Sin movimientos en dólares, se
muestra en cero.

## Carga y edición

- Título **Nueva transacción**. Orden: monto con `$` o `US$` fijo (teclado numérico abierto) y
  moneda; tipo (Gasto con flecha abajo, Ingreso con flecha arriba, Mover); **Pagá con** o
  **Entró en**; categoría; fecha; **¿A quién?** o **¿De quién?**; nota. **Ver más** despliega
  apartado y medio. Alcanza con escribir el monto y tocar **Guardar** (botón grande, abajo).
- Todos los campos de monto de la app agregan los puntos de miles al escribir; la coma separa los
  centavos (FR-033).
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

Lista del más reciente al más antiguo, con un encabezado por día (**Hoy — 27 dic.**). Arriba, chips
**Todos**, **Ingresos** y **Gastos**; cada fila termina en `>`. Filtros combinables: mes, tipo,
lugar (Efectivo, Mercado Pago, Ahorro), moneda y categoría; los chips son el filtro de tipo y los
demás se abren desde un icono de filtros. Ingresos, gastos, movimientos propios y ajustes se distinguen
por ícono, signo y texto, además del color; los gastos que vienen de una suscripción llevan además
su icono y la palabra **Suscripción**. Tocar un movimiento abre la edición. Sin resultados se
muestra un estado vacío.

## Ajustes (icono en Inicio, desde la historia 3)

- **Corregir saldos**: elegir lugar, apartado y moneda; muestra disponible, ahorro y la suma del
  lugar; se ingresa el saldo real y se confirma la diferencia. En Mercado Pago se puede elegir
  transferencia (marcada) o QR.
- **Saldos iniciales**: editar.
- **Categorías**: crear, renombrar y eliminar.
- **Suscripciones y gastos fijos**: lista con total mensual y anual por moneda; crear, editar y
  eliminar (nombre, monto, moneda, frecuencia, día y mes si es anual, categoría, lugar y medio).
  Cambiar la frecuencia con pendientes atrasados pide confirmar que se descartan. Los vencimientos
  omitidos se listan con **Volver a pendiente**.
- **Meta de ahorro**: monto fijo en pesos o porcentaje del sueldo; cambiar o quitar, desde este
  mes.
- **Personalizar Inicio**: mostrar u ocultar cada gráfico y subirlo o bajarlo; el resumen del mes
  solo se mueve.
- **Exportar** e **Importar**: con mensaje de resultado o de error.
