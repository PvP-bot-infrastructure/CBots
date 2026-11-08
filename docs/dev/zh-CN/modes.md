# 重复模式

[返回API概览](README.md)

对于连续行为，设置一个模式；机器人从自己的滴答声中重复它。

```java
public static void setAttackMode(CbotPlayer bot, ActionMode mode, float intervalSeconds)
public static void setUseMode(CbotPlayer bot, ActionMode mode, float intervalSeconds)
```

`ActionMode` 值：

|模式|行为 |
| --- | --- |
| `ONCE` |在下一个刻度执行操作，然后恢复到 `STOP`。 |
| `INTERVAL` |每 `intervalSeconds` 秒重复一次（四舍五入到至少 1 个刻度）。 |
| `CONSTANTLY` |以原版允许的最快速度重复（攻击冷却时间/右键单击延迟 4 次）。 |
| `STOP` |停止模式。对于`use`，也会停止当前项目的使用。 |

除非模式为 `INTERVAL`，否则 `intervalSeconds` 参数将被忽略。这些模式是唯一的
由蜱虫有意驱动的 API 操作；当您需要单个时，请使用 `attack` / `use`
立即点击。

---

下一篇：[库存和属性](inventory-and-attributes.md)
