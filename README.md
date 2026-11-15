# CBots

Server-side fake players for Minecraft **26.3** (Fabric). Bots are real `ServerPlayer` entities
without a network connection: health, hunger, inventory, fall damage, knockback, death drops, mace
smash and spear kinetic damage. Every outbound packet is discarded, so they stay lightweight.
No client mod required; commands require permission level 2.

## Commands

```text
/cbot spawn <name> [count]
/cbot remove <bot>
```

Without `count` a single bot with exactly that name is created. With `count`, a numbered
series is spawned by appending `1`, `2`, ... to the name:

```text
/cbot spawn bot_ 10    -> bot_1, bot_2, ... bot_10
```

`<bot>` accepts a bot name or a selector:

```text
@a  - all bots in the current dimension
@p  - nearest bot to the command source
@r  - random bot in the current dimension
```

### Attack / use

```text
/cbot attack <bot> once|interval [seconds]|constantly|smash|stop
/cbot use <bot> once|interval [seconds]|constantly|stop
```

`attack` is a real left click from the bot's current look direction — no auto-aim and no movement.
`smash` performs a mace smash. `use` is a right click and works with food, potions, bows, shields,
blocks and other usable items.

### Movement

```text
/cbot walk <bot> forward|backward|left|right [ticks]
/cbot walk <bot> stop
/cbot walk <bot> sprint true|false
/cbot jump <bot>
/cbot rotate <bot> <yaw> [pitch]
```

`ticks` is the walk duration; without it the bot walks until `stop`. Sprint + `use constantly`
while holding a spear enables kinetic spear damage.

While a bot is using an item, its movement input and sprinting follow the item's `USE_EFFECTS`
component, exactly like a real client. Shields, food, potions and bows slow the bot to 20% and
stop sprinting; kinetic weapons (spears) keep full speed so they can build kinetic damage.

### Skins

A bot automatically uses the skin of the Minecraft account with the same name:

```text
/cbot spawn Dream
```

The skin is looked up once, in the background, so the first spawn of a name may take a moment
before the bot appears, but the server is never frozen while Mojang is contacted. The result is
cached, and names that are not real Minecraft accounts keep the default skin.

### Other

```text
/cbot slot <bot> <0-8>
/cbot drop <bot> [all]
/cbot info <bot>
```

`slot` only changes the hotbar slot; item attribute modifiers update on the next tick. `info`
prints use state, sprinting, speed, motion, ground state and fall distance.

## Examples

Mace smash:

```text
/cbot spawn TestBot
give TestBot minecraft:mace
/cbot slot TestBot 0
/cbot rotate TestBot 0 90
tp TestBot ~ ~5 ~
/cbot attack TestBot smash
```

Spear kinetic damage:

```text
/cbot spawn SpearBot
give SpearBot minecraft:diamond_spear
/cbot slot SpearBot 0
/cbot walk SpearBot sprint true
/cbot use SpearBot constantly
/cbot walk SpearBot forward 100
/cbot remove SpearBot
```

## Anonymous stats

The mod sends a small anonymous heartbeat to `https://stats.stepan1411.site` every 30 seconds:
server type (dedicated/singleplayer), online players, online bots and max players. An
installation id stored in `config/cbots-stats-id.txt` is sent as well. No server name, address,
player names or other identifying data is transmitted. On shutdown an `online=false` heartbeat
removes the server from the site immediately.

Stats can be disabled with the JVM flag:

```text
-Dcbots.stats.disabled=true
```

## API

Other mods can control bots through `CbotApi` (`ru.stepan1411.cbots.api`). Actions run
immediately in the calling thread; helpers such as `attackWithSlot` switch the slot, refresh item
attribute modifiers and attack in one call. See [docs/dev](docs/dev/README.md) for the full
reference.

## Requirements

- Minecraft 26.3
- Fabric Loader
- Fabric API

Bots are saved like normal players and disconnect one second after death. Kinetic spear damage
needs speed above the spear's threshold — sprint toward the target and keep it in range.
