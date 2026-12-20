# CBots

Server-side fake players for Minecraft **1.21.11 – 26.4.1** (Fabric; 26.1 jar covers 26.1–26.1.2, 26.4 jar covers 26.4–26.4.1), working both on dedicated
servers and in singleplayer integrated servers. Bots are real `ServerPlayer` entities
without a network connection: health, hunger, inventory, fall damage, knockback, death drops, mace
smash and spear kinetic damage. Every outbound packet is discarded, so they stay lightweight.
No client mod required; commands require permission level 2.

## Commands

```text
/cbot spawn <name> [count]
/cbot mass-spawn <name> <count>
/cbot remove <bot>
/cbot settings
```

Without `count` a single bot with exactly that name is created. With `count`, a numbered
series is spawned by appending `1`, `2`, ... to the name:

```text
/cbot spawn bot_ 10    -> bot_1, bot_2, ... bot_10
```

Series spawns — both `spawn <name> <count>` and `mass-spawn <name> <count>` — give every bot a
random horizontal offset of up to the configured `mass-spawn-offset` (default `0.1` blocks, maximum
`10`) so a large group does not end up as one stacked pile. `mass-spawn` also reports the offset in
chat. `count` is limited to `1000` bots per command.

```text
/cbot mass-spawn bot_ 10
```

Set the offset to `0` with `/cbot settings mass-spawn-offset 0` to spawn a series on one spot.

`<bot>` accepts a bot name or a selector:

```text
@a  - all bots in the current dimension
@p  - nearest bot to the command source
@r  - random bot in the current dimension
```

### Settings

```text
/cbot settings
/cbot settings locator-bar <true|false>
/cbot settings load-skins <true|false>
/cbot settings bot-collision <true|false>
/cbot settings spawns-per-tick <count>
/cbot settings mass-spawn-offset <blocks>
/cbot settings use-release-ticks <ticks>
```

Settings are stored per world in `<world>/cbots-settings.json` and created with defaults on the
first start of that world:

- `locator-bar` (default `false`) — bots appear on the locator bar of real players. Bots only
  transmit waypoints and never receive them (they have no client), so this stays cheap even with
  large groups; it no longer creates connections between every pair of bots.
- `load-skins` (default `true`) — look up the Mojang skin for every bot in the background. Bots
  spawn immediately with the default skin and are updated when their skin arrives. Turning it off
  skips the HTTP requests entirely.
- `bot-collision` (default `true`) — whether bots collide with and push each other. Set it to
  `false` to let bots pass through each other without mutual pushing; collisions with blocks,
  mobs and real players are unchanged.
- `spawns-per-tick` (default `10`) — how many queued bots are placed per server tick. Lower
  values are gentler on the server, higher values make large groups appear faster.
- `mass-spawn-offset` (default `0.1`, max `10`) — maximum random horizontal offset in blocks for
  each bot spawned with `/cbot mass-spawn`. Set it to `0` to spawn the whole group on one spot.
- `use-release-ticks` (default `60`, `0` disables auto-release) — how many ticks the bot holds a
  right-click item before releasing it (for example to fire a bow or lower a shield). Items that
  finish using earlier, such as food, stop on their own.

### Attack / use

```text
/cbot attack <bot> once|interval [seconds]|constantly|smash|stop
/cbot use <bot> once|interval [seconds]|constantly|stop
```

`attack` is a real left click from the bot's current look direction — no auto-aim and no movement.
`smash` performs a mace smash. `use` is a right click and works with food, potions, bows, shields,
blocks and other usable items. Hold items are released automatically after `use-release-ticks`
ticks, so bows fire and shields lower unless the setting is `0`.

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

### Debug autotest

Start the server with `-Dcbot-debug-autotest=true` (or the `cbot-debug-autotest=true` environment
variable) to run a built-in smoke test of all bot mechanics: spawning, commands/settings,
movement, inventory, attacks, mace smash, food, bow release, player data persistence, series
spawning and death disconnect. The test builds a temporary platform at Y=100, logs `PASS`/`FAIL`
lines to the server console and writes the full report to `cbot-autotest.log` in the server
directory, then stops the server automatically.

### Skins

A bot automatically uses the skin of the Minecraft account with the same name:

```text
/cbot spawn Dream
```

The skin is looked up in the background, so bots spawn immediately and never block the server on
Mojang. When a skin arrives it is applied to the already spawned bot and clients receive the
updated player profile. The result is cached, and names that are not real Minecraft accounts keep
the default skin. When spawning a series, every lookup starts at once and each bot is updated as
soon as its own skin is ready. The actual spawns are spread over server ticks (at most
`spawns-per-tick` bots per tick, default `10`), so spawning hundreds of bots does not stall the
server. Set `/cbot settings load-skins false` to skip skin requests completely. By default bots do
not participate in the locator bar, which keeps the waypoint manager cheap for large groups.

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

The mod sends a small anonymous heartbeat to `https://stats.stepan1411.site` every 10 seconds (live statistics: <https://stepan1411.site/statistics#cbots>):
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

- Minecraft 1.21.11, 26.1–26.1.2, 26.2, 26.3 or 26.4–26.4.1
- Fabric Loader
- Fabric API
- Java 21 for 1.21.11, Java 25 for 26.x (Gradle selects the toolchain per version)

## Building

The project uses [Stonecutter](https://stonecutter.kikugie.dev/) and keeps one source tree for every
supported Minecraft version. Build one version with its project path:

```text
gradlew :1.21.11:build
gradlew :26.4:build
```

Build every supported version at once:

```text
gradlew chiseledBuild
```

Or use the Windows helper, which does the same:

```text
build-all.bat
```

Bare `gradlew runClient` and `gradlew runServer` launch the active 26.3 version. Run a specific
version's client or server with `:1.21.11:runClient`, `:26.4:runServer`, etc.
The active version for IDE work and a bare `gradlew build` is set on the
`stonecutter active "26.3"` line in `stonecutter.gradle.kts`.

Bots are saved like normal players to the world's `playerdata` when they disconnect. Spawning a
bot with an existing name loads that saved data first (inventory, health, food, effects, and other
player data), then places the bot at the requested spawn position and rotation. Without saved data
a fresh survival bot is created. Bots disconnect one second after death. Kinetic spear damage needs
speed above the spear's threshold — sprint toward the target and keep it in range.
