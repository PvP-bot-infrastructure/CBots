# 库存和属性

[返回API概览](README.md)

```java
public static void selectSlot(CbotPlayer bot, int slot)
public static void swapHands(CbotPlayer bot)
public static void applyEquipmentChanges(CbotPlayer bot)
public static void attackWithSlot(CbotPlayer bot, int slot)
public static void useWithSlot(CbotPlayer bot, int slot)
```

|方法|描述 |
| --- | --- |
| `selectSlot(bot, slot)` |选择快捷栏插槽 `0-8`。仅更改选择；项目属性修饰符会在下一个刻度时更新，就像真正的热键一样。 |
| `swapHands(bot)` |交换主手和副手，就像普通的 `SWAP_ITEM_WITH_OFFHAND` 动作一样，然后立即刷新属性。 |
| `applyEquipmentChanges(bot)` |现在强制进行普通装备检测：物品属性修改器、结界位置效果和装备包。 |
| `attackWithSlot(bot, slot)` | `selectSlot` + `applyEquipmentChanges` + `attack`，一通即可完成。 |
| `useWithSlot(bot, slot)` | `selectSlot` + `applyEquipmentChanges` + `use`，一通即可完成。 |

---

## 属性交换

原版应用一次物品属性修正值（攻击力、攻击速度、移动速度……）
每刻。这意味着热栏交换后在同一时间点进行攻击仍将使用旧的
武器的统计数据。

`applyEquipmentChanges` 立即调用相同的普通设备检测，因此新的
修饰符在下一个操作之前就位：

```java
CbotPlayer bot = CbotApi.getBot("TestBot");

// Slot 0: stick, slot 1: diamond sword
CbotApi.attackWithSlot(bot, 1);   // switches to the sword, applies its modifiers, then attacks
```

当您需要更多控制时单独使用这些部分：

```java
CbotApi.selectSlot(bot, 1);
CbotApi.applyEquipmentChanges(bot);
// attributes are up to date here
CbotApi.attack(bot);
```

`swapHands` 已经包含属性刷新，因为普通的换手操作是
通常后跟一个勾号。

---

下一篇：[示例](examples.md)
