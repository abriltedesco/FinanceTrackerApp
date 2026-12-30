# Quickstart: validar la primera versión

## Requisitos previos

1. Instalar Android Studio y, desde su SDK Manager, **Android SDK Platform 37.1** y Build-Tools.
2. JDK 21 (ya instalado).
3. Un teléfono con Android 8 o superior y la depuración por USB activada, o un emulador.

## Comandos (desde la raíz del proyecto, en PowerShell)

```powershell
.\gradlew.bat testDebugUnitTest   # pruebas automatizadas
.\gradlew.bat lintDebug           # revisión estática
.\gradlew.bat installDebug        # compilar e instalar en el teléfono
```

Resultado esperado: `BUILD SUCCESSFUL` en los tres.

> Desinstalar la app borra todos los datos. Para actualizarla, instalar encima; antes de probar
> cambios con datos reales, exportar.

## Escenarios de validación

Las pantallas están descritas en [contracts/ui.md](./contracts/ui.md).

| # | Pasos | Resultado esperado |
|---|---|---|
| 1 | Primer uso: $200.000 en Efectivo y $100.000 en MP, disponibles | Disponible $300.000, ingresos del mes $0 |
| 2 | Movimiento propio de $50.000, Efectivo → MP | $150.000 y $150.000; total igual |
| 3 | Apartar $100.000 como ahorro en MP | Disponible $200.000, ahorro $100.000, ahorro neto $100.000 |
| 4 | Gasto de $20.000 desde el ahorro de MP | Pide confirmación; ahorro $80.000, ahorro neto $80.000, gastos $20.000 |
| 5 | Carga rápida de un gasto, solo monto y Guardar | Se guarda en menos de 10 segundos |
| 6 | Editar ese gasto y después eliminarlo | Saldos y resumen se recalculan |
| 7 | Corregir MP disponible con $2.000 menos | Gasto "Ajuste" de $2.000 |
| 8 | Ingreso de US$ 100 | Aparece solo en dólares |
| 9 | Eliminar una categoría con movimientos | Pasan a "Otros" |
| 10 | Exportar, borrar los datos de la app desde Android, importar | Todo igual que antes |
| 11 | Importar de nuevo el mismo archivo | 0 agregados, 0 actualizados |
| 12 | Repetir 1 a 11 en modo avión | Todo funciona |
| 13 | Eliminar un movimiento y tocar Deshacer; escribir en un formulario y volver atrás | Vuelve el movimiento; pregunta antes de descartar |
| 14 | Escribir `1000,5` en un monto | Se ve `1.000,5` |
| 15 | Crear una suscripción que venza hoy y confirmarla con otro monto | Los saldos cambian solo al confirmar |
| 16 | Crear otra que venza hoy, omitirla y después tocar "Volver a pendiente" | No se crea ningún gasto y vuelve a Inicio |
| 17 | Meta de 10 % con $800.000 de "Sueldo" y $100.000 de ahorro neto | Superada por $20.000 |
| 18 | Ocultar un gráfico, mover otro, ocultar saldos, cerrar y abrir la app | Se respeta la elección |
| 19 | Comparar cada pantalla con la maqueta, incluidas las que no aparecen en ella | Misma estética |

Los escenarios 10 y 11 deben conservar también suscripciones, pendientes resueltos y meta. El 12
abarca todos los demás.

Para SC-004 (5.000 movimientos en menos de 2 segundos), importar un archivo de prueba con ese
volumen, con el formato de [contracts/backup-format.md](./contracts/backup-format.md), y abrir
Inicio e Historial. Usar una instalación sin datos reales.
