# 库存

## 热键栏

```text
/cbot slot <bot> <0-8>
```

选择一个快捷栏插槽。 `0` 是最左边的槽位，`8` 是最右边的槽位，与数字键完全相同
在客户端中。

机器人的物品属性修改器（攻击力、攻击速度、移动速度……）更新
下一个刻度。如果您立即需要它们，请使用 API 的 `applyEquipmentChanges` — 请参阅
[文档/开发](../../dev/zh-CN/README.md)。

## 掉落物品

```text
/cbot drop <bot>
/cbot drop <bot> all
```

从所选堆栈中删除一项，或使用 `all` 删除整个堆栈。掉落物品的行为类似于
普通玩家掉落并可以捡起。

## 给予物品

使用普通的命令。 `/give` 将物品放入第一个空闲库存槽中：

```text
/give <bot> minecraft:diamond_sword
/give <bot> minecraft:bread 16
```

要将项目放入特定槽位，请使用 `/item replace`：

```text
/item replace entity <bot> hotbar.0 with minecraft:diamond_sword
/item replace entity <bot> hotbar.1 with minecraft:golden_apple 16
```

装备槽位：

```text
/item replace entity <bot> weapon.mainhand with minecraft:mace
/item replace entity <bot> weapon.offhand with minecraft:shield
/item replace entity <bot> armor.head with minecraft:diamond_helmet
/item replace entity <bot> armor.chest with minecraft:diamond_chestplate
/item replace entity <bot> armor.legs with minecraft:diamond_leggings
/item replace entity <bot> armor.feet with minecraft:diamond_boots
```

## 库存行为

- 机器人生成时库存为空。
- 他们有一个普通的 36 个槽位的库存并且可以拾取物品。
- 物品保留属性、耐用性和魔力。
- 当机器人断开连接时，库存会被保存，就像普通玩家一样。
- 机器人有饥饿感，可以用 [`/cbot use`](Combat.md#use-items) 进食。
