# Contrato: archivo de exportación (versión 1)

JSON en UTF-8. Nombre sugerido: `financetracker-AAAA-MM-DD.json`.

```json
{
  "app": "financetracker",
  "formatVersion": 1,
  "exportedAt": 1798224000000,
  "categories": [
    { "id": "gasto-comida", "name": "Comida", "kind": "GASTO", "icon": "food", "color": "#FFB74D",
      "system": false, "updatedAt": 0 }
  ],
  "initialBalances": [
    { "place": "EFECTIVO", "pocket": "DISPONIBLE", "currency": "ARS",
      "amountMinor": 20000000, "updatedAt": 1798224000000 }
  ],
  "movements": [
    { "id": "3f2b0c1e-8f0a-4a52-9d7e-2a1f5b6c7d8e", "type": "GASTO", "amountMinor": 500000,
      "currency": "ARS", "occurredAt": 1798224000000, "fromPlace": "EFECTIVO",
      "fromPocket": "DISPONIBLE", "toPlace": null, "toPocket": null, "method": "EFECTIVO",
      "categoryId": "gasto-comida", "counterparty": null, "note": null, "loadMethod": "MANUAL",
      "createdAt": 1798224000000, "updatedAt": 1798224000000 }
  ],
  "subscriptions": [
    { "id": "9a1c4e2b-5d6f-4a80-b1c2-3d4e5f607182", "name": "Música", "amountMinor": 500000,
      "currency": "ARS", "frequency": "MENSUAL", "dueDay": 10, "dueMonth": null,
      "categoryId": "gasto-servicios", "place": "MERCADO_PAGO", "method": "TRANSFERENCIA",
      "startDate": "2026-12-27", "updatedAt": 1798224000000 }
  ],
  "resolutions": [
    { "subscriptionId": "9a1c4e2b-5d6f-4a80-b1c2-3d4e5f607182", "period": "2027-01",
      "status": "OMITIDO", "movementId": null, "updatedAt": 1798224000000 }
  ],
  "savingsGoals": [
    { "month": "2026-12", "type": "PORCENTAJE", "value": 10, "updatedAt": 1798224000000 }
  ]
}
```

Los campos y sus reglas son los de [data-model.md](../data-model.md). Los instantes son
milisegundos desde 1970 (UTC).

## Validación

El archivo se rechaza completo, sin cambiar ningún dato, si no es JSON válido, `app` no coincide,
`formatVersion` es desconocida, falta un campo obligatorio, un registro incumple las reglas del
modelo, hay identificadores o claves repetidos, un movimiento o suscripción apunta a una categoría
que no está ni en el archivo ni en la app, o una resolución a una suscripción que no está en el
archivo. La regla de fecha futura no se aplica al importar.

## Combinación

Se aplica en una sola transacción.

| Caso | Resultado |
|---|---|
| Identificador que no existe | Se agrega |
| Mismo identificador, `updatedAt` mayor en el archivo | Reemplaza al local |
| Mismo identificador, `updatedAt` igual o menor | Se conserva el local |
| Categoría nueva con nombre y `kind` ya usados | Se usa la local; sus movimientos y suscripciones la referencian |
| Categoría renombrada cuyo nombre ya usa otra | Se conserva el nombre local |
| Saldo inicial | Gana el de `updatedAt` mayor |
| Suscripción | Igual que los movimientos, por identificador |
| Resolución (suscripción + período) o meta (mes) | Gana la de `updatedAt` mayor |
| Movimiento o categoría eliminados después de exportar | Vuelven a aparecer |
| La app no tiene movimientos y una categoría predefinida (no del sistema) no está en el archivo ni la usa una suscripción | Se quita |

Una categoría que vuelve a aparecer queda vacía si sus movimientos ya habían pasado a "Otros",
porque esa versión es más reciente.

Al terminar se informa cuántos movimientos se agregaron, se actualizaron y quedaron sin cambios, se
avisa si algún saldo quedó negativo y se ofrece "Deshacer".
Exportar e importar el mismo archivo dos veces produce 0 agregados y 0 actualizados.
