# Movement and rotation

[Back to API overview](README.md)

```java
public static void rotate(CbotPlayer bot, float yaw, float pitch)
public static void jump(CbotPlayer bot)
public static void walk(CbotPlayer bot, WalkDirection direction, int ticks)
public static void stopWalking(CbotPlayer bot)
public static void setSprint(CbotPlayer bot, boolean sprint)
```

| Method | Description |
| --- | --- |
| `rotate(bot, yaw, pitch)` | Sets yaw, pitch, head yaw and body yaw immediately. Yaw is wrapped to `-180..180`, pitch is clamped to `-90..90`; non-finite values throw `IllegalArgumentException`. |
| `jump(bot)` | Holds the jump input for a few ticks (like tapping jump). |
| `walk(bot, direction, ticks)` | Starts walking. `ticks <= 0` walks until stopped. |
| `stopWalking(bot)` | Clears movement input immediately. |
| `setSprint(bot, sprint)` | Enables or disables sprinting while walking. |

`WalkDirection` values: `FORWARD`, `BACKWARD`, `LEFT`, `RIGHT`.

`rotate` and `stopWalking` are immediate. `jump` and `walk` only record input — the bot applies
it on its next movement tick, like a real client with held keys.

Sprinting is allowed while charging a kinetic weapon (spear), which is required for kinetic spear
damage.

---

Next: [Repeating modes](modes.md)
