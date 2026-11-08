# Repeating modes

[Back to API overview](README.md)

For continuous behaviour, set a mode; the bot repeats it from its own tick.

```java
public static void setAttackMode(CbotPlayer bot, ActionMode mode, float intervalSeconds)
public static void setUseMode(CbotPlayer bot, ActionMode mode, float intervalSeconds)
```

`ActionMode` values:

| Mode | Behaviour |
| --- | --- |
| `ONCE` | Performs the action on the next tick, then reverts to `STOP`. |
| `INTERVAL` | Repeats every `intervalSeconds` seconds (rounded to at least 1 tick). |
| `CONSTANTLY` | Repeats as fast as vanilla allows (attack cooldown / 4-tick right-click delay). |
| `STOP` | Stops the mode. For `use`, also stops the current item use. |

The `intervalSeconds` argument is ignored unless the mode is `INTERVAL`. These modes are the only
API operations intentionally driven by ticks; use `attack` / `use` when you need a single
immediate click.

---

Next: [Inventory and attributes](inventory-and-attributes.md)
