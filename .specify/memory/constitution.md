<!--
Enmienda 1.1.0 → 2.0.0 (retirar antes de confirmar el archivo):
- Motivo: el ahorro puede estar en efectivo o en Mercado Pago; no es un lugar aparte.
- Principios modificados: II (redefinido) y VI. MAJOR por redefinición incompatible.
- Migración: ninguna, todavía no hay datos ni código.
Enmienda 2.0.0 → 2.1.0:
- Motivo: la persona usuaria pide poder arrepentirse siempre ante un error.
- Principio ampliado: IV. MINOR. Migración: ninguna.
Enmienda 2.1.0 → 2.2.0:
- Motivo: para la persona usuaria la interfaz es fundamental.
- Principios: XIV nuevo (incluye las heurísticas que estaban en IV). MINOR. Migración: ninguna.
-->

# Constitución de FinanceTracker

## Core Principles

### I. Claridad financiera

La aplicación DEBE mostrar de forma sencilla cuánto dinero tiene la persona, dónde se encuentra
y qué movimientos realizó.

### II. Clasificación correcta de movimientos

La plata está en uno de dos lugares, efectivo o Mercado Pago, y en cada uno se separa en
**disponible** (la que se puede usar) y **ahorro** (la que se elige no tocar). La aplicación DEBE
mostrar ambas por separado. Todo movimiento DEBE ser de uno de estos tipos:

- **Ingreso**: entra plata nueva y el total sube.
- **Gasto**: sale plata y el total baja.
- **Movimiento propio**: la plata cambia de lugar o de apartado y el total no cambia. Incluye pasar
  entre efectivo y Mercado Pago, apartar como ahorro y volver a disponible. NO DEBE contarse como
  ingreso ni como gasto.

Ejemplo, partiendo de $200.000 en efectivo y $100.000 en Mercado Pago, todo disponible:

| Situación | Efectivo disp. / ahorro | Mercado Pago disp. / ahorro | Disponible | Ahorro |
|---|---|---|---|---|
| Inicio | $200.000 / $0 | $100.000 / $0 | $300.000 | $0 |
| Paso $50.000 de efectivo a Mercado Pago | $150.000 / $0 | $150.000 / $0 | $300.000 | $0 |
| Ahorro $100.000 en Mercado Pago | $150.000 / $0 | $50.000 / $100.000 | $200.000 | $100.000 |

### III. Automatización con pocos pasos

El registro de un movimiento DEBE requerir la menor cantidad de pasos posible. La automatización
DEBE reducir la carga manual sin incumplir el control del usuario ni la confiabilidad de los datos.

### IV. Control y corrección por el usuario

Todo registro, incluidos los automáticos, DEBE poder editarse o eliminarse. Los saldos DEBEN
recalcularse para reflejar esas modificaciones.

La interfaz DEBE permitir siempre volver atrás o deshacer ante un error.

### V. Datos confiables y sin duplicados

La aplicación NO DEBE inventar datos que no haya podido leer ni duplicar movimientos. Los
registros automáticos DEBEN distinguirse de los manuales.

### VI. Trazabilidad de cada registro

Cada registro DEBE conservar tipo, monto, moneda, fecha y hora, origen (efectivo o Mercado Pago),
medio y forma de carga. También DEBE conservar la contraparte cuando exista. Un movimiento propio
DEBE conservar además el destino, e indicar si el origen y el destino son disponible o ahorro.

### VII. Monedas separadas y conversión explícita

La aplicación DEBE admitir pesos argentinos como moneda principal y dólares, y mostrar sus saldos
por separado. NO DEBE sumarlos ni convertirlos sin una cotización indicada por el usuario.

### VIII. Precisión monetaria

Los montos DEBEN almacenarse y calcularse sin errores de redondeo.

### IX. Privacidad local y lectura limitada

Los datos financieros DEBEN procesarse y almacenarse en el teléfono. De las notificaciones, la
aplicación SOLO DEBE leer las de Mercado Pago.

### X. Funcionamiento sin conexión y portabilidad

La aplicación DEBE funcionar sin conexión y permitir exportar e importar todos los datos.

### XI. Extensibilidad de fuentes

El diseño DEBE permitir agregar bancos u otras fuentes sin rehacer las fuentes existentes.

### XII. Calidad verificable

La lógica de saldos y la lectura de notificaciones y comprobantes DEBEN contar con pruebas
automatizadas.

### XIII. Simplicidad y alcance explícito

La interfaz DEBE estar en español. La aplicación NO DEBE incorporar funciones que no estén
especificadas.

### XIV. Interfaz fácil y entendible

La interfaz es fundamental. Toda pantalla DEBE aplicar correctamente las heurísticas de Nielsen,
las leyes de UX (entre ellas Hick, Fitts y Tesler), la teoría del color, los principios de diseño
visual (jerarquía, equilibrio, armonía y estética) y la arquitectura de la información. Cada
especificación DEBE traducirlos en criterios comprobables, y cada revisión DEBE verificarlos.

## Alcance y restricciones

- El producto es una aplicación Android personal para una sola persona usuaria.
- Efectivo y Mercado Pago son los orígenes contemplados inicialmente; la incorporación de otras
  fuentes requiere su especificación.
- La disponibilidad sin conexión y el procesamiento local se aplican también a las funciones de
  importación y exportación de datos financieros.

## Flujo de desarrollo y calidad

- Toda funcionalidad DEBE estar especificada antes de implementarse y DEBE respetar estos principios.
- Las revisiones DEBEN comprobar la clasificación de movimientos, la precisión y el recálculo de
  saldos cuando los cambios los afecten.
- Los cambios en saldos o en la lectura de notificaciones y comprobantes DEBEN incorporar o
  actualizar las pruebas automatizadas pertinentes y ejecutarlas antes de aceptarse.
- Las decisiones de diseño DEBEN justificar cómo preservan la privacidad, el funcionamiento sin
  conexión y la extensibilidad cuando afecten a esas propiedades.

## Governance

Esta constitución prevalece sobre las prácticas y los documentos del proyecto cuando entren en
conflicto. Toda especificación, plan, implementación y revisión DEBE comprobar su cumplimiento;
una incompatibilidad DEBE resolverse antes de aceptar el trabajo.

Las enmiendas DEBEN documentar su motivación, los principios afectados y cualquier migración
necesaria, y requieren la aprobación de la persona propietaria del proyecto. La versión sigue
versionado semántico: MAJOR para eliminar o redefinir principios de forma incompatible, MINOR
para añadir principios o ampliar materialmente sus reglas y PATCH para aclaraciones o correcciones
sin cambios de significado. La fecha de ratificación conserva la adopción original; la fecha de
última enmienda se actualiza al aprobar cada cambio.

**Version**: 2.2.0 | **Ratified**: 2026-12-25 | **Last Amended**: 2026-12-25
