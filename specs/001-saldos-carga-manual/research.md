# Research: Saldos y movimientos con carga manual

Versiones consultadas el 2026-12-25 en Google Maven, Maven Central y services.gradle.org. La
compatibilidad del conjunto se confirma con la primera compilación.

## 1. Plataforma y lenguaje

- **Decision**: Android nativo con Kotlin 2.5.0 y Jetpack Compose (Material 3).
- **Rationale**: El producto es solo Android. A futuro leerá notificaciones de Mercado Pago, algo
  que en nativo se hace sin puentes.
- **Alternatives considered**: Flutter y React Native (agregan una capa sin necesidad de iOS);
  vistas XML (más código para lo mismo).

## 2. Herramientas de compilación

- **Decision**: Android Gradle Plugin 9.5.3, Gradle 9.9.4, JDK 21, `compileSdk`/`targetSdk` 37,
  `minSdk` 26 (Android 8).
- **Rationale**: Versiones estables actuales; JDK 21 ya está instalado. `minSdk` 26 cubre casi
  cualquier teléfono en uso e incluye `java.time`.
- **Alternatives considered**: `minSdk` más alto (no aporta nada a este alcance).

## 3. Almacenamiento

- **Decision**: Room 2.8.5 (SQLite) con KSP 2.3.16.
- **Rationale**: Transacciones (importación todo o nada), migraciones para crecer y mucha
  documentación.
- **Alternatives considered**: Room 3.0.3 (reciente, API distinta; se puede migrar después);
  archivos JSON (sin transacciones ni consultas).

## 4. Montos

- **Decision**: Enteros en centavos (`Long`). La entrada se convierte con `BigDecimal`.
- **Rationale**: Cumple el principio VIII sin errores de redondeo.
- **Alternatives considered**: `Double` (inexacto); `BigDecimal` guardado como texto (incómodo de
  sumar).

## 5. Saldos

- **Decision**: No se guardan; se calculan como saldo inicial + entradas − salidas en una clase de
  Kotlin sin dependencias de Android.
- **Rationale**: Editar o eliminar no puede desincronizar nada (SC-003) y se prueba fácil. 5.000
  movimientos se recorren en milisegundos.
- **Alternatives considered**: Saldos almacenados y actualizados por movimiento (riesgo de
  inconsistencia); vistas SQL (lógica más difícil de probar).

## 6. Estructura de la app

- **Decision**: Un solo módulo, capas `domain`, `data` y `ui`; `ViewModel` + `StateFlow`;
  Navigation Compose 2.10.2; dependencias armadas a mano.
- **Rationale**: Proporcional a una app personal de pocas pantallas (principio XIII).
- **Alternatives considered**: Varios módulos, Hilt, Navigation 3.

## 7. Gráficos

- **Decision**: Gráficos circulares, de barras y de línea dibujados con Compose, con sus cifras
  escritas.
- **Rationale**: Son pocos gráficos simples; no justifican una librería y son legibles sin depender
  del color.
- **Alternatives considered**: Vico, MPAndroidChart.

## 8. Exportar e importar

- **Decision**: Un archivo JSON versionado (kotlinx.serialization 1.13.0), elegido con el selector
  de archivos de Android. Ver [contracts/backup-format.md](./contracts/backup-format.md).
- **Rationale**: No requiere permisos de almacenamiento y permite combinar por identificador.
- **Alternatives considered**: CSV (varios archivos, frágil); copiar la base de datos (no permite
  combinar).

## 9. Privacidad

- **Decision**: Sin permiso `INTERNET` y con las copias automáticas de Android desactivadas
  (`allowBackup="false"` y reglas de extracción que excluyen los datos).
- **Rationale**: El principio IX exige que los datos queden en el teléfono; la copia automática los
  subiría a la nube o los transferiría.
- **Consecuencia**: La única copia de seguridad es la exportación manual.

## 10. Pruebas

- **Decision**: JUnit 4 para `domain`; Robolectric 4.18.1 para base de datos, repositorio e
  importación. Las pantallas se validan a mano con [quickstart.md](./quickstart.md).
- **Rationale**: Se ejecutan en la PC sin teléfono y cubren lo que exige el principio XII.
- **Alternatives considered**: Pruebas de interfaz instrumentadas (lentas para este tamaño).
