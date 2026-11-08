# Selectors

Wherever `<bot>` is accepted you can use a bot name or a selector.

| Selector | Meaning |
| --- | --- |
| `@a` | All bots in your current dimension |
| `@p` | Nearest bot to the command source |
| `@r` | Random bot in your current dimension |
| `<name>` | Exact bot name, any dimension |

`@p` is measured from the command source: a player, a command block or the console position.
An exact name works across dimensions, so you can control a bot in the Nether from the Overworld.

## Examples

```text
/cbot attack @a constantly      # every bot in this dimension attacks
/cbot walk @a forward 40        # all bots walk forward for 2 seconds
/cbot info @p                   # state of the nearest bot
/cbot use @a stop               # stop using items on all bots
/cbot remove @r                 # remove one random bot
/cbot remove @a                 # remove all bots in this dimension
```

If nothing matches, the command reports `No bots matched ...`.

## Good to know

- Selectors only see bots, not real players.
- `@a` and `@r` are limited to the command source's dimension.
- Bots from other dimensions are reachable by their exact name.
- Selector matching is case-insensitive.
