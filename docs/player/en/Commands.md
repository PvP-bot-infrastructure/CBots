# Commands

All commands start with `/cbot` and require permission level 2 (gamemasters / OP).

Wherever `<bot>` is accepted you can use a bot name or a selector — see [Selectors](Selectors.md).

| Command | What it does |
| --- | --- |
| `/cbot spawn <name>` | Spawn a bot |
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
```

Creates a bot at your position and rotation. Names must be 1–16 characters: letters, digits or
underscore, and must not be used by another player or bot.

Bots spawn as survival players with full health, full hunger and an empty inventory.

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
using an item it does not attack. `stop` also cancels the current use.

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
