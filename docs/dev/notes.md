# Notes and limitations

[Back to API overview](README.md)

- Bots are real `ServerPlayer` instances. Vanilla selectors (`@a`, `@p`, `@r` in other commands)
  see them as players and can target them.
- `CbotApi` returns the actual `CbotPlayer`, which extends `ServerPlayer`. You can use vanilla
  APIs directly: `getInventory()`, `getFoodData()`, `getAttributeValue(...)`, `getUUID()`,
  `getBotName()`, and so on.
- The API ignores command permissions. Your mod is responsible for deciding who may call it.
- Bots persist like normal players and are saved to `playerdata` when they disconnect. Spawning a
  bot with an existing name loads that saved player data first (inventory, health, food, effects,
  ...), then places it at the requested spawn position and rotation.
- A bot disconnects one second after death, so a dead bot may disappear between calls; check
  `bot.isRemoved()` or `bot.isBotDead()` if you keep references around.
- `attack` and `use` use the bot's current rotation and position. The API does not add any
  auto-aim, pathfinding or target selection.
- Repeating modes continue until changed or until the bot disconnects.
- Immediate actions (`attack`, `use`, `smash`, `drop`) are ignored while the bot is removed, dead
  or in spectator mode.

---

[Back to API overview](README.md) · [Back to documentation index](../README.md)
