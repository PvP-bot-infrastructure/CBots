# Movement

```text
/cbot walk <bot> forward|backward|left|right [ticks]
/cbot walk <bot> stop
/cbot walk <bot> sprint true|false
/cbot jump <bot>
/cbot rotate <bot> <yaw> [pitch]
```

## Walking

`walk` starts moving the bot in one of four directions relative to where it looks.

- `ticks` is the duration in game ticks. 20 ticks = 1 second.
- Without `ticks` the bot walks until `/cbot walk <bot> stop`.
- Starting a new direction replaces the current one.
- Walking does not change the look direction.

## Sprinting

```text
/cbot walk <bot> sprint true
/cbot walk <bot> sprint false
```

Sprint affects subsequent walking. `true`/`on` enables it, `false`/`off` disables it. Sprinting is
required for spear kinetic damage.

## Jumping

```text
/cbot jump <bot>
```

Makes the bot jump. A jump does not stop walking, so it can be used to climb steps while moving.

## Rotating

```text
/cbot rotate <bot> <yaw> [pitch]
```

- `yaw` — horizontal direction from `-180` to `180`: `0` = south, `90` = west, `180` = north,
  `-90` = east.
- `pitch` — vertical direction from `-90` (up) to `90` (down). Without it the current pitch is kept.

Rotation is applied immediately and is used by attacks and item use. The bot never aims on its
own.

## Example

Walk forward for two seconds while sprinting, then jump:

```text
/cbot walk Explorer sprint true
/cbot walk Explorer forward 40
/cbot jump Explorer
```

Stop all bots in the dimension:

```text
/cbot walk @a stop
```
