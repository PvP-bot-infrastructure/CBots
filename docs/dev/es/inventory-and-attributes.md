# Inventario y atributos

[Volver a la descripción general de API](README.md)

```java
public static void selectSlot(CbotPlayer bot, int slot)
public static void swapHands(CbotPlayer bot)
public static void applyEquipmentChanges(CbotPlayer bot)
public static void attackWithSlot(CbotPlayer bot, int slot)
public static void useWithSlot(CbotPlayer bot, int slot)
```

| Método | Descripción |
| --- | --- |
| `selectSlot(bot, slot)` | Selecciona la ranura de la barra de acceso rápido `0-8`. Sólo cambia la selección; Los modificadores de atributos de elementos se actualizan en el siguiente tic, como una tecla de barra de acceso rápido real. |
| `swapHands(bot)` | Intercambia la mano principal y secundaria exactamente como la acción básica `SWAP_ITEM_WITH_OFFHAND`, luego actualiza los atributos inmediatamente. |
| `applyEquipmentChanges(bot)` | Fuerza la detección de equipos básicos ahora: modificadores de atributos de elementos, efectos de ubicación de encantamientos y el paquete de equipos. |
| `attackWithSlot(bot, slot)` | `selectSlot` + `applyEquipmentChanges` + `attack`, todo en una sola llamada. |
| `useWithSlot(bot, slot)` | `selectSlot` + `applyEquipmentChanges` + `use`, todo en una sola llamada. |

---

## Intercambio de atributos

Vanilla aplica modificadores de atributos de elementos (daño de ataque, velocidad de ataque, velocidad de movimiento, ...) una vez.
por tic. Eso significa que un intercambio de barra de acceso rápido seguido de un ataque en el mismo tick seguiría usando la antigua
estadísticas del arma.

`applyEquipmentChanges` invoca la misma detección de equipo básica inmediatamente, por lo que el nuevo
Los modificadores están en su lugar antes de la siguiente acción:

```java
CbotPlayer bot = CbotApi.getBot("TestBot");

// Slot 0: stick, slot 1: diamond sword
CbotApi.attackWithSlot(bot, 1);   // switches to the sword, applies its modifiers, then attacks
```

Utilice las piezas por separado cuando necesite más control:

```java
CbotApi.selectSlot(bot, 1);
CbotApi.applyEquipmentChanges(bot);
// attributes are up to date here
CbotApi.attack(bot);
```

`swapHands` ya incluye la actualización del atributo porque la acción básica de intercambio de manos es
normalmente seguido de un tic.

---

Siguiente: [Ejemplos](examples.md)
