# Lookup and lifecycle

[Back to API overview](README.md)

## Lookup

```java
public static Collection<CbotPlayer> getBots()
public static CbotPlayer getBot(String name)
public static List<CbotPlayer> resolve(String selector, ServerLevel level, Vec3 sourcePosition)
```

| Method | Description |
| --- | --- |
| `getBots()` | Immutable snapshot of all live bots. |
| `getBot(name)` | Bot by name (case-insensitive), or `null` if it does not exist. |
| `resolve(...)` | Resolves a bot name or one of the selectors below. Returns an empty list when nothing matches. |

Selectors:

| Selector | Meaning |
| --- | --- |
| `@a` | All bots in the given level. |
| `@p` | Nearest bot to `sourcePosition` in the given level. |
| `@r` | Random bot in the given level. |
| `<name>` | Exact bot name; works across dimensions. |

Lookup does not throw when nothing matches — `getBot` returns `null` and `resolve` returns an
empty list.

---

## Spawning

```java
public static CbotPlayer spawn(ServerLevel level, Vec3 position,
                               float yaw, float pitch, String name)
public static CbotPlayer spawn(ServerLevel level, double x, double y, double z,
                               float yaw, float pitch, String name)
```

- Names must match `[A-Za-z0-9_]{1,16}` and be unique across players and bots.
- `spawn` throws `IllegalArgumentException` for an invalid name and `IllegalStateException` when
  the name is already taken.
- Spawned bots are survival players with full health, food and an empty inventory when no saved
  playerdata exists; existing playerdata (inventory, health, food, effects, ...) is loaded first.
  The bot is still placed at the requested spawn position and rotation.

---

## Removing

```java
public static void remove(CbotPlayer bot)
public static boolean remove(String name)
```

- `remove(bot)` disconnects the bot and drops it from the bot list.
- `remove(name)` returns `false` if no bot with that name exists.

Bots also disconnect on their own one second after death, like a client closing the game.

---

Next: [Immediate actions](actions.md)
