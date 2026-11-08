# 立即行动

[返回API概述](README.md)

```java
public static void attack(CbotPlayer bot)
public static boolean smash(CbotPlayer bot)
public static void use(CbotPlayer bot)
public static void drop(CbotPlayer bot, boolean wholeStack)
```

|方法|描述 |
| --- | --- |
| `attack(bot)` |单击左键：从机器人当前的视线方向进行光线投射，与客户端攻击数据包进行相同的检查，然后进行挥杆。 |
| `smash(bot)` |一锤子粉碎。如果机器人没有持有狼牙棒、范围内没有目标等，则返回 `false`。
| `use(bot)` |右键单击：阻止/实体/空气中的物品流，与客户端相同。当机器人已经使用某个项目时被忽略。 |
| `drop(bot, wholeStack)` |当 `wholeStack` 为 `true` 时，删除一项或整个选定的堆栈。 |

这些方法立即在调用线程中执行。他们从不瞄准或移动机器人——设置
首先用 `rotate` 看方向。对于重复点击，请参阅[重复模式](modes.md)。

---

下一篇：[移动与旋转](movement.md)
