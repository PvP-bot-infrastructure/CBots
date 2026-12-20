# FAQ

## Do players need to install a mod?

No. CBots is server-side only. Vanilla clients can join and see the bots.

## Do bots appear in the tab list?

Yes. Bots are real `ServerPlayer` entities, so they appear in the tab list and in `/list`.

## Do bots count toward the player limit?

Yes. Bots occupy player slots, just like real players.

## Are bots saved?

Yes. Bots are saved to the world's `playerdata` when they disconnect, like normal players. When a
bot with the same name is spawned again, its saved inventory, health, food, effects and other
player data are loaded first; the bot is still placed at the requested spawn position and
rotation. If there is no saved data, a fresh survival bot is created. A dead bot disconnects after
one second and does not respawn by itself.

## How do I make a bot look at something?

Use `/cbot rotate <bot> <yaw> [pitch]`. The bot never aims automatically.

## Why does `attack` do nothing?

Common reasons:

- No target in front of the bot or out of attack range.
- The bot is using an item (eating, drinking, blocking).
- The attack cooldown is not ready in `constantly` mode.
- The bot is not holding a weapon that can attack.

Rotate the bot first, then attack.

## Why does the mace smash fail?

The smash needs a mace in the main hand, a valid target in range and the crosshair on that target.
Select the mace slot and rotate the bot, then run `/cbot attack <bot> smash`.

## How do I remove all bots?

```text
/cbot remove @a
```

`@a` removes all bots in your current dimension. Use exact names for bots in other dimensions.

## Can I use `@a` in other commands?

The selectors in this documentation belong to `/cbot`. Vanilla commands have their own selectors
and can also target bots because bots are players.

## Do bots need to be OP?

No. You need OP (permission level 2) to run `/cbot`. Bots do not run commands.

## Why did the bot stop walking?

The `ticks` duration expired, or it was stopped with `/cbot walk <bot> stop`.

## Why does the bot not move when it attacks?

By design. Attacks only use the current look direction. Walking and attacking are independent, so
you can start walking with `/cbot walk` and attack at the same time.

## What Minecraft version is required?

Minecraft **1.21.11 – 26.4.1** with Fabric Loader and Fabric API on the server.

## Where is the API documentation?

Developers can find it in [docs/dev](../dev/README.md).
