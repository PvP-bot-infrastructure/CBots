# Immediate actions

[Back to API overview](README.md)

```java
public static void attack(CbotPlayer bot)
public static boolean smash(CbotPlayer bot)
public static void use(CbotPlayer bot)
public static void drop(CbotPlayer bot, boolean wholeStack)
```

| Method | Description |
| --- | --- |
| `attack(bot)` | One left click: raycast from the bot's current look direction, same checks as the client attack packet, then a swing. |
| `smash(bot)` | One mace smash. Returns `false` if the bot is not holding a mace, has no target in range, etc. |
| `use(bot)` | One right click: block / entity / item-in-air flow, same as the client. Ignored while the bot is already using an item. |
| `drop(bot, wholeStack)` | Drops one item, or the whole selected stack when `wholeStack` is `true`. |

These methods execute immediately in the calling thread. They never aim or move the bot — set the
look direction with `rotate` first. For repeated clicks, see [Repeating modes](modes.md).

---

Next: [Movement and rotation](movement.md)
