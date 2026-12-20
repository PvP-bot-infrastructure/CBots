# Inventory and attributes

[Back to API overview](README.md)

```java
public static void selectSlot(CbotPlayer bot, int slot)
public static void swapHands(CbotPlayer bot)
public static void applyEquipmentChanges(CbotPlayer bot)
public static void attackWithSlot(CbotPlayer bot, int slot)
public static void useWithSlot(CbotPlayer bot, int slot)
```

| Method | Description |
| --- | --- |
| `selectSlot(bot, slot)` | Selects hotbar slot `0-8` (throws `IllegalArgumentException` outside that range). Only changes the selection; item attribute modifiers update on the next tick, like a real hotbar key. |
| `swapHands(bot)` | Swaps main and off hand exactly like the vanilla `SWAP_ITEM_WITH_OFFHAND` action, then refreshes attributes immediately. |
| `applyEquipmentChanges(bot)` | Forces vanilla equipment detection now: item attribute modifiers, enchantment location effects and the equipment packet. |
| `attackWithSlot(bot, slot)` | `selectSlot` + `applyEquipmentChanges` + `attack`, all in one call. |
| `useWithSlot(bot, slot)` | `selectSlot` + `applyEquipmentChanges` + `use`, all in one call. |

---

## Attribute swap

Vanilla applies item attribute modifiers (attack damage, attack speed, movement speed, ...) once
per tick. That means a hotbar swap followed by an attack in the same tick would still use the old
weapon's stats.

`applyEquipmentChanges` invokes the same vanilla equipment detection immediately, so the new
modifiers are in place before the next action:

```java
CbotPlayer bot = CbotApi.getBot("TestBot");

// Slot 0: stick, slot 1: diamond sword
CbotApi.attackWithSlot(bot, 1);   // switches to the sword, applies its modifiers, then attacks
```

Use the pieces separately when you need more control:

```java
CbotApi.selectSlot(bot, 1);
CbotApi.applyEquipmentChanges(bot);
// attributes are up to date here
CbotApi.attack(bot);
```

`swapHands` already includes the attribute refresh because the vanilla hand-swap action is
normally followed by a tick.

---

Next: [Examples](examples.md)
