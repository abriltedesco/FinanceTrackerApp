# FinanceTracker

App personal para Android que lleva la cuenta de la plata en efectivo y en Mercado Pago, en pesos y
en dólares. Todo se carga a mano y queda guardado en el teléfono: la app no usa internet.

> [!WARNING]
> **Desinstalar la app o borrar sus datos desde Android borra todo.** No hay copia automática en la
> nube. Antes de hacer cualquiera de las dos cosas, o de cambiar de teléfono, usá **Ajustes →
> Exportar** y guardá el archivo fuera del teléfono.

## Qué hace

- Saldos disponibles y ahorrados por lugar y moneda.
- Gastos, ingresos y movimientos entre lo propio, con categorías editables.
- Historial con filtros, edición, eliminación y "Deshacer".
- Resumen del mes con gráficos que se pueden ocultar y reordenar.
- Suscripciones y gastos fijos, que se confirman u omiten en cada vencimiento.
- Meta de ahorro mensual.
- Exportar e importar los datos sin duplicarlos.

## Cómo instalarla

Hace falta:

- Android Studio, con **Android SDK Platform 37.1** y Build-Tools.
- JDK 21.
- Un teléfono con Android 8 o superior y la depuración por USB activada.

Con el teléfono conectado, desde la raíz del proyecto, en PowerShell:

```powershell
.\gradlew.bat installDebug
```

Para actualizarla, volvé a ejecutar lo mismo: se instala encima y conserva los datos.

## Desarrollo

```powershell
.\gradlew.bat testDebugUnitTest   # pruebas automatizadas
.\gradlew.bat lintDebug           # revisión estática
```

Las pruebas dejan en `app/build/sample-backup.json` un archivo con 5.000 movimientos para probar el
rendimiento. Importalo solo en una instalación sin datos reales.

La especificación, el diseño y los escenarios de validación están en
[specs/001-saldos-carga-manual](specs/001-saldos-carga-manual/quickstart.md).
