# CBots API

用于控制来自其他 Fabric mod 的 CBot 假玩家的公共 API。

- Minecraft **26.3**，Fabric 加载器 + Fabric API
- 入口点：`ru.stepan1411.cbots.api.CbotApi`（静态方法）
- 仅服务器端 - API 操作 `ServerPlayer` 实体，因此它必须在服务器上运行

## 内容

1. [概述和线索](README.md) — 此页面
2. [查找和生命周期](lookup-and-lifecycle.md)
3. [立即行动](actions.md)
4. [移动与旋转](movement.md)
5. [重复模式](modes.md)
6. [库存及属性](inventory-and-attributes.md)
7. [示例](examples.md)
8. [注意事项和限制](notes.md)

---

## 线程和刻度

Minecraft 中的实体状态属于服务器线程。从已经存在的代码中调用 API 方法
在那里运行：命令处理程序、服务器滴答事件、数据包处理程序或您自己的调度代码
返回到服务器线程。

API **从不安排稍后的工作**。每个操作方法都会立即发挥作用
在调用线程中：

- `attack`、`use`、`smash`、`rotate`、`drop`、`swapHands`、`selectSlot`、`applyEquipmentChanges`
  并且 `...WithSlot` 助手会立即执行。
- `jump`和`walk`仅记录输入；实际运动由机器人的下一个运动应用
  勾选，就像真实客户端上的按键一样。

如果您在另一个线程上，请自己分派到服务器，例如使用
`server.execute(() -> CbotApi.attack(bot))`，并记住排队任务然后在
服务器任务处理。

---

## 快速开始

```java
import ru.stepan1411.cbots.api.CbotApi;
import ru.stepan1411.cbots.bot.CbotPlayer;

CbotPlayer bot = CbotApi.spawn(level, x, y, z, 0.0F, 0.0F, "TestBot");
CbotApi.rotate(bot, 90.0F, 0.0F);
CbotApi.attack(bot);          // one left click, immediately
CbotApi.remove(bot);          // disconnect and forget the bot
```

---

下一篇：[查找和生命周期](lookup-and-lifecycle.md)
