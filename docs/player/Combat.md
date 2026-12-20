# Combat

## Attack

`/cbot attack` is a real left click. The bot performs the same raycast as a client from its
current look direction, applies the same attack checks and swings.

It does **not** aim at the nearest enemy, rotate or move. Aim it first with `/cbot rotate`.

Attack modes respect the vanilla attack cooldown: `constantly` waits for the attack strength bar
before clicking, so damage is not reduced by spam clicking. `once` and `interval` click at the
requested time.

## Mace smash

1. Give the bot a mace: `/give <bot> minecraft:mace`
2. Select its slot: `/cbot slot <bot> 0`
3. Aim down at the target: `/cbot rotate <bot> <yaw> 90`
4. Make sure the target is in front of the bot within attack range.
5. Run `/cbot attack <bot> smash`.

The bot receives the same fall bonus as a real smash from five blocks. Without a mace, or without
a target in range, the command reports that the smash failed.

## Spear

Spears use the piercing weapon flow instead of a normal attack.

- `/cbot attack <bot> once` performs a stab.
- Kinetic damage is dealt while the bot moves fast enough with a spear.
- Enable sprinting with `/cbot walk <bot> sprint true`, then run with
  `/cbot walk <bot> forward [ticks]`.
- Hold right click with `/cbot use <bot> constantly` to keep the spear use active while moving.
- The target must stay within the spear's 2.0–4.5 block range.

Kinetic damage needs speed above the spear threshold, so the bot has to be sprinting.

## Use items

`/cbot use` handles food, potions, bows, shields, blocks and other right-click items.

- The bot cannot attack while eating or drinking.
- `/cbot use <bot> stop` cancels the current use.
- `constantly` repeats the use every 4 ticks, like holding right click in the client.
- Hold items (bows, crossbows, shields, spyglasses, ...) are released after `use-release-ticks`
  ticks (`/cbot settings use-release-ticks`, default `60`, `0` disables auto-release).

## Armor and held items

Give equipment with vanilla commands:

```text
/item replace entity <bot> armor.head with minecraft:diamond_helmet
/item replace entity <bot> armor.chest with minecraft:diamond_chestplate
/item replace entity <bot> armor.legs with minecraft:diamond_leggings
/item replace entity <bot> armor.feet with minecraft:diamond_boots
/item replace entity <bot> weapon.mainhand with minecraft:diamond_sword
/item replace entity <bot> weapon.offhand with minecraft:shield
```

Items keep their normal attributes, durability and enchantments.

## Damage

Bots are normal survival players. They take melee, projectile, explosion, fire and fall damage,
and they can be killed by mobs or other players. A bot always disconnects one second after death.
