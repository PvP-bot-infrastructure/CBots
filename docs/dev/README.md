# CBots API

Public API for controlling CBots fake players from other Fabric mods.

- Minecraft **26.3**, Fabric Loader + Fabric API
- Entry point: `ru.stepan1411.cbots.api.CbotApi` (static methods)
- Server side only — the API manipulates `ServerPlayer` entities, so it must run on the server

## Contents

1. [Overview and threading](README.md) — this page
2. [Lookup and lifecycle](lookup-and-lifecycle.md)
3. [Immediate actions](actions.md)
4. [Movement and rotation](movement.md)
5. [Repeating modes](modes.md)
6. [Inventory and attributes](inventory-and-attributes.md)
7. [Examples](examples.md)
8. [Notes and limitations](notes.md)

---

## Threading and ticks

Entity state in Minecraft belongs to the server thread. Call API methods from code that already
runs there: command handlers, server tick events, packet handlers, or your own code dispatched
back to the server thread.

The API **never schedules work for a later tick**. Every action method does its work immediately
in the calling thread:

- `attack`, `use`, `smash`, `rotate`, `drop`, `swapHands`, `selectSlot`, `applyEquipmentChanges`
  and the `...WithSlot` helpers execute right away.
- `jump` and `walk` only record input; the actual movement is applied by the bot's next movement
  tick, exactly like a held key on a real client.

If you are on another thread, dispatch to the server yourself, for example with
`server.execute(() -> CbotApi.attack(bot))`, and remember that the queued task then runs during
server task processing.

---

## Quick start

```java
import ru.stepan1411.cbots.api.CbotApi;
import ru.stepan1411.cbots.bot.CbotPlayer;

CbotPlayer bot = CbotApi.spawn(level, x, y, z, 0.0F, 0.0F, "TestBot");
CbotApi.rotate(bot, 90.0F, 0.0F);
CbotApi.attack(bot);          // one left click, immediately
CbotApi.remove(bot);          // disconnect and forget the bot
```

---

Next: [Lookup and lifecycle](lookup-and-lifecycle.md)
