# 移动和旋转

[返回API概述](README.md)

```java
public static void rotate(CbotPlayer bot, float yaw, float pitch)
public static void jump(CbotPlayer bot)
public static void walk(CbotPlayer bot, WalkDirection direction, int ticks)
public static void stopWalking(CbotPlayer bot)
public static void setSprint(CbotPlayer bot, boolean sprint)
```

|方法|描述 |
| --- | --- |
| `rotate(bot, yaw, pitch)` |立即设置偏航、俯仰、头部偏航和身体偏航。 |
| `jump(bot)` |将跳跃输入保持几个刻度（如点击跳跃）。 |
| `walk(bot, direction, ticks)` |开始行走。 `ticks <= 0` 一直走直到停了下来。 |
| `stopWalking(bot)` |立即清除运动输入。 |
| `setSprint(bot, sprint)` |启用或禁用步行时冲刺。 |

`WalkDirection` 值：`FORWARD`、`BACKWARD`、`LEFT`、`RIGHT`。

`rotate` 和 `stopWalking` 是直接的。 `jump` 和 `walk` 仅记录输入 - 机器人应用
它在下一个动作滴答作响时，就像一个持有钥匙的真实客户一样。

为动能武器（矛）充电时允许冲刺，这是动能矛所必需的
损坏。

---

下一页：[重复模式](modes.md)
