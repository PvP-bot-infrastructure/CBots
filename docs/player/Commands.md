# Commands

All commands start with `/cbot` and require permission level 2 (gamemasters / OP).

Wherever `<bot>` is accepted you can use a bot name or a selector — see [Selectors](Selectors.md).

| Command | What it does |
| --- | --- |
| `/cbot spawn <name> [count]` | Spawn a bot or a numbered series |
| `/cbot mass-spawn <name> <count>` | Spawn a series with random offsets |
| `/cbot settings [key] [value]` | View or change mod settings |
| `/cbot remove <bot>` | Remove one or more bots |
| `/cbot attack <bot> ...` | Left click |
| `/cbot use <bot> ...` | Right click |
| `/cbot walk <bot> ...` | Walk, stop or toggle sprint |
| `/cbot jump <bot>` | Jump |
| `/cbot rotate <bot> <yaw> [pitch]` | Set the look direction |
| `/cbot slot <bot> <0-8>` | Select a hotbar slot |
| `/cbot drop <bot> [all]` | Drop an item |
| `/cbot info <bot>` | Print the bot's state |

## Spawn

```text
/cbot spawn <name>
/cbot spawn <name> <count>
/cbot mass-spawn <name> <count>
```

Creates a bot at your position and rotation. Names must be 1–16 characters: letters, digits or
underscore, and must not be used by another player or bot.

With `count`, a numbered series is created by appending `1`, `2`, ... to the name:
`/cbot spawn bot_ 10` creates `bot_1` ... `bot_10`. `count` is limited to `1000` bots per command.
Series spawns — both `spawn <name> <count>` and `mass-spawn <name> <count>` — give every bot a
random horizontal offset of up to `mass-spawn-offset` (default `0.1`, max `10`) blocks so a large
group does not end up on exactly the same position. Set it to `0` to spawn the whole series on one
spot.

Skins are resolved in the background; a bot spawns immediately with the default skin and is updated
when its skin arrives. Up to `spawns-per-tick` bots (default `10`) are placed per server tick, so
even very large groups do not stall the server. Set `/cbot settings load-skins false` to skip skin
lookups. By default bots do not participate in the locator bar, which keeps the waypoint system
cheap for large groups.

If the world already has saved player data for the bot's name/UUID in `playerdata`, that data is
loaded first (inventory, health, food, effects and other player state); the bot still appears at
the spawn position and rotation. Without saved data, bots spawn as survival players with full
health, full hunger and an empty inventory.

## Settings

```text
/cbot settings
/cbot settings locator-bar <true|false>
/cbot settings load-skins <true|false>
/cbot settings bot-collision <true|false>
/cbot settings spawns-per-tick <count>
/cbot settings mass-spawn-offset <blocks>
/cbot settings use-release-ticks <ticks>
```

Settings are stored per world in `<world>/cbots-settings.json` and saved immediately:

- `locator-bar` (default `false`) - bots appear on the locator bar of real players. Bots only
  transmit waypoints and never receive them (they have no client), so this stays cheap even with
  large groups; it no longer creates connections between every pair of bots.
- `load-skins` (default `true`) - look up Mojang skins in the background. Bots spawn immediately
  with the default skin and update when their skin arrives. Disabling it skips HTTP requests.
- `bot-collision` (default `true`) - whether bots collide with and push each other. Disable it to
  let bots pass through each other; collisions with blocks, mobs and real players stay normal.
- `spawns-per-tick` (default `10`) - how many queued bots are placed per server tick.
- `mass-spawn-offset` (default `0.1`, max `10`) - maximum random horizontal offset in blocks for
  each bot spawned with `/cbot mass-spawn`. Set it to `0` to place the whole group on one spot.
- `use-release-ticks` (default `60`, `0` disables auto-release) - how many ticks the bot holds a
  right-click item before releasing it (bow shot, shield lowered and so on). Items that finish
  earlier, such as food, stop on their own.

## Remove

```text
/cbot remove <bot>
```

Disconnects the bot, broadcasts "left the game" and removes it from the bot list and tab list.
Bots also disconnect on their own one second after death.

## Attack

```text
/cbot attack <bot> once
/cbot attack <bot> interval [seconds]
/cbot attack <bot> constantly
/cbot attack <bot> smash
/cbot attack <bot> stop
```

- `once` — one left click on the next tick.
- `interval [seconds]` — one click every `seconds` (default `1`).
- `constantly` — clicks at the vanilla attack cooldown while a target is in front.
- `smash` — performs a mace smash immediately.
- `stop` — stops attacking.

The bot never turns or walks by itself. Aim it first with `/cbot rotate`.

## Use

```text
/cbot use <bot> once
/cbot use <bot> interval [seconds]
/cbot use <bot> constantly
/cbot use <bot> stop
```

Right click: eat, drink, shoot, block with a shield, place a block and so on. While the bot is
using an item it does not attack. Hold items are released automatically after `use-release-ticks`
ticks (default `60`; `0` disables auto-release). `stop` also cancels the current use.

## Walk

```text
/cbot walk <bot> forward|backward|left|right [ticks]
/cbot walk <bot> stop
/cbot walk <bot> sprint true|false
```

Starts or stops walking. `ticks` is the duration in game ticks (20 ticks = 1 second); without it
the bot walks until `stop`. `sprint` toggles sprinting for later walking.

Directions are relative to the bot's look direction.

## Jump

```text
/cbot jump <bot>
```

Makes the bot jump. Useful for climbing one-block steps or dodging.

## Rotate

```text
/cbot rotate <bot> <yaw> [pitch]
```

Sets the direction the bot looks.

- `yaw` is horizontal, from `-180` to `180`. `0` = south, `90` = west, `180` = north,
  `-90` = east.
- `pitch` is vertical, from `-90` (up) to `90` (down). Without it the current pitch is kept.

## Slot

```text
/cbot slot <bot> <0-8>
```

Selects a hotbar slot. Item attribute modifiers (attack damage, attack speed, ...) update on the
next tick, just like pressing a hotbar key in the client.

## Drop

```text
/cbot drop <bot>
/cbot drop <bot> all
```

Drops one item from the selected stack, or the whole stack with `all`.

## Info

```text
/cbot info <bot>
```

Prints the bot's state: using item, sprinting, speed, motion, ground state and fall distance.
Useful for checking spear and mace behaviour.
