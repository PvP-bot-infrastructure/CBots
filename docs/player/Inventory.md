# Inventory

## Hotbar

```text
/cbot slot <bot> <0-8>
```

Selects a hotbar slot. `0` is the leftmost slot, `8` the rightmost, exactly like the number keys
in the client.

The bot's item attribute modifiers (attack damage, attack speed, movement speed, ...) update on
the next tick. If you need them immediately, use the API's `applyEquipmentChanges` — see
[docs/dev](../dev/README.md).

## Dropping items

```text
/cbot drop <bot>
/cbot drop <bot> all
```

Drops one item from the selected stack, or the whole stack with `all`. Dropped items behave like
normal player drops and can be picked up.

## Giving items

Use normal vanilla commands. `/give` places items in the first free inventory slot:

```text
/give <bot> minecraft:diamond_sword
/give <bot> minecraft:bread 16
```

To put an item into a specific slot, use `/item replace`:

```text
/item replace entity <bot> hotbar.0 with minecraft:diamond_sword
/item replace entity <bot> hotbar.1 with minecraft:golden_apple 16
```

Equipment slots:

```text
/item replace entity <bot> weapon.mainhand with minecraft:mace
/item replace entity <bot> weapon.offhand with minecraft:shield
/item replace entity <bot> armor.head with minecraft:diamond_helmet
/item replace entity <bot> armor.chest with minecraft:diamond_chestplate
/item replace entity <bot> armor.legs with minecraft:diamond_leggings
/item replace entity <bot> armor.feet with minecraft:diamond_boots
```

## Inventory behaviour

- Without saved player data, bots spawn with an empty inventory; saved inventories are restored
  when a bot with the same name is spawned.
- They have a normal 36-slot inventory and can pick up items.
- Items keep attributes, durability and enchantments.
- Inventories are saved when the bot disconnects and restored the next time a bot with the same
  name is spawned, like normal player data.
- Bots have hunger and can eat with [`/cbot use`](Combat.md#use-items).
