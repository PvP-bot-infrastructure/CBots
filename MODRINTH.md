# CBots — Fake Players for Your Server

<p align="center">
  <a href="https://stepan1411.site/cbots-docs"><img height="56" src="https://wsrv.nl/?url=https%3A%2F%2Fcdn.jsdelivr.net%2Fnpm%2F%40intergrav%2Fdevins-badges%403%2Fassets%2Fcozy%2Fdocumentation%2Freadthedocs_vector.svg&h=56" alt="Read the Documentation"></a>
  <a href="https://github.com/PvP-bot-infrastructure/CBots"><img height="56" src="https://wsrv.nl/?url=https%3A%2F%2Fcdn.jsdelivr.net%2Fnpm%2F%40intergrav%2Fdevins-badges%403%2Fassets%2Fcozy%2Favailable%2Fgithub_vector.svg&h=56" alt="GitHub"></a>
  <a href="https://modrinth.com/project/cbots"><img height="56" src="https://wsrv.nl/?url=https%3A%2F%2Fcdn.jsdelivr.net%2Fnpm%2F%40intergrav%2Fdevins-badges%403%2Fassets%2Fcozy%2Favailable%2Fmodrinth_vector.svg&h=56" alt="Modrinth"></a>
  <a href="https://stepan1411.site/statistics#cbots"><img height="56" src="https://wsrv.nl/?url=https%3A%2F%2Fcdn.jsdelivr.net%2Fnpm%2F%40intergrav%2Fdevins-badges%403%2Fassets%2Fcozy%2Fdocumentation%2Fwebsite_vector.svg&h=56" alt="Website"></a>
  <a href="https://discord.com/invite/89dgfsCby3"><img height="56" src="https://wsrv.nl/?url=https%3A%2F%2Fcdn.jsdelivr.net%2Fnpm%2F%40intergrav%2Fdevins-badges%403%2Fassets%2Fcozy%2Fsocial%2Fdiscord-plural_vector.svg&h=56" alt="Discord"></a>
</p>

CBots adds **fake players** to your Minecraft server.

They are real player entities as far as the server and other mods are concerned, but they have no game client and **no AI**. They do not think, walk around, aim, attack, or fight on their own. They are an empty shell that waits for you — or another mod — to tell them what to do.

Think of them as mannequins that the rest of the game treats as normal players.

## What are they for?

CBots is meant for testing and building, not for gameplay automation:

- **Test mods that expect players.** Trigger player join/leave events, inventory handling, permissions, stats, commands, interactions, or anything that needs a real player entity.
- **Test maps and datapacks.** Spawn bots to stand on pressure plates, trigger player detectors, fill teams, or act as targets.
- **Test server commands and command blocks.** Use bots as `@a`/`@p` targets or as dummy players for command logic.
- **Make a server feel populated.** Place a few bots around a lobby or a map as decoration.
- **Use them as damage targets or training dummies.** They have normal health, hunger, armor slots, and can take damage and die.

They are **not** AI players, quest bots, pathfinding mobs, or PvP opponents that play by themselves.

## Server-side only

- **No client mod required.** Vanilla players can join the server and see the bots normally.
- Works on dedicated servers and in singleplayer worlds.
- Made for **Fabric**.
- Requires **Fabric API**.
- Supports Minecraft **1.21.11 through 26.4.1**.

## How bots behave

By default a bot:

- looks like a normal player in the tab list and in the world;
- has normal health, hunger, inventory, armor slots, and player data;
- can be damaged, killed, and drops items like a player;
- can use the skin of the Minecraft account with the same name;
- is saved to the world's `playerdata` when it disconnects, and its saved data is loaded when you spawn it again;
- disconnects one second after death.

What it **never** does by itself:

- does not walk, run, jump, or look around;
- does not attack, aim, or click;
- does not use items or eat;
- does not follow players, pathfind, or make decisions;
- does not run commands.

Everything happens only when you command it, either with CBots commands or from another mod.

## Simple commands

Commands require operator permission level 2.

```text
/cbot spawn BotName
/cbot remove BotName
/cbot remove @a
/cbot info BotName
```

Once spawned, you can tell a bot to move, look, attack, use an item, or manage its inventory:

```text
/cbot rotate BotName 90 0
/cbot walk BotName forward 40
/cbot jump BotName

/cbot slot BotName 0
/cbot attack BotName once
/cbot use BotName once
/cbot drop BotName
```

Bots also accept simple selectors:

- `@a` — all bots in the current dimension
- `@p` — nearest bot
- `@r` — random bot

Actions are deliberately simple: the bot does not aim or think for you. If it should look at a block or a player, rotate it first with `/cbot rotate`. If it should attack, give it a weapon, aim it, and tell it to attack.

## Handy settings

```text
/cbot settings locator-bar <true|false>
/cbot settings load-skins <true|false>
/cbot settings bot-collision <true|false>
/cbot settings spawns-per-tick <count>
/cbot settings mass-spawn-offset <blocks>
/cbot settings use-release-ticks <ticks>
```

A few useful ones:

- **`bot-collision`** — whether bots push each other. Turn it off if you want bots to stand together without moving apart.
- **`load-skins`** — look up Mojang skins for bot names in the background.
- **`locator-bar`** — show bots on the locator bar for real players.
- **`spawns-per-tick`** — spread large bot spawns over several ticks to avoid lag spikes.

Settings are saved per world.

## Anonymous stats

By default the mod sends a small anonymous heartbeat with server type, online player count, bot count, and max players. No server name, address, or player names are sent. You can see live statistics at [stepan1411.site](https://stepan1411.site/statistics#cbots).

You can disable the heartbeat with:

```text
-Dcbots.stats.disabled=true
```

## Good to know

- Bots are **fake players, not AI**. If a bot is standing still doing nothing, that is expected.
- Bots are lightweight, but they are still real player entities. Spawning hundreds of them will use server resources like hundreds of players would.
- CBots is a tool for modders, map makers, and server admins. It is not a PvP bot mod and does not play the game for you.
