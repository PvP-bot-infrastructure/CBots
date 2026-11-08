# 注意事项和限制

[返回API概述](README.md)

- 机器人是真实的 `ServerPlayer` 实例。普通选择器（其他命令中的 `@a`、`@p`、`@r`）
  将他们视为玩家并可以针对他们。
- `CbotApi` 返回实际的 `CbotPlayer`，它扩展了 `ServerPlayer`。你可以使用香草
  直接 API：`getInventory()`、`getFoodData()`、`getAttributeValue(...)`、`getUUID()`、
  `getBotName()`，等等。
- API 忽略命令权限。您的管理员负责决定谁可以调用它。
- 机器人像普通玩家一样持续存在，并在断开连接时保存。
- 机器人在死亡后一秒就会断开连接，因此死亡的机器人可能会在通话之间消失；检查
  `bot.isRemoved()` 或 `bot.isBotDead()`（如果您保留引用）。
- `attack` 和 `use` 使用机器人当前的旋转和位置。 API没有添加任何
  自动瞄准、寻路或目标选择。
- 重复模式将继续，直到更改或机器人断开连接。

---

[返回API概述](README.md) · [返回文档索引](../../README.md)
