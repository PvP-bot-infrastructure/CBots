# 战斗

## 攻击

`/cbot attack` 是真正的左键单击。机器人执行与客户端相同的光线投射
当前的视线方向，应用相同的攻击检查和摆动。

它**不**瞄准最近的敌人、旋转或移动。首先使用 `/cbot rotate` 瞄准。

攻击模式遵循原版攻击冷却时间：`constantly` 等待攻击强度栏
在点击之前，因此垃圾点击不会减少损害。 `once` 和 `interval` 单击
要求的时间。

## 狼牙棒粉碎

1. 给机器人一个狼牙棒：`/give <bot> minecraft:mace`
2. 选择其插槽：`/cbot slot <bot> 0`
3. 瞄准目标：`/cbot rotate <bot> <yaw> 90`
4. 确保目标位于机器人前方的攻击范围内。
5. 运行`/cbot attack <bot> smash`。

机器人获得与真正从五个街区击球相同的坠落奖励。没有狼牙棒，或者没有
范围内的目标，命令报告粉碎失败。

## 矛

长矛使用穿刺武器流而不是普通攻击。

- `/cbot attack <bot> once` 执行刺击。
- 当机器人用长矛移动得足够快时会造成动能伤害。
- 使用 `/cbot walk <bot> sprint true` 启用冲刺，然后使用
  `/cbot walk <bot> forward [ticks]`。
- 按住`/cbot use <bot> constantly`右键单击以在移动时保持矛的使用处于活动状态。
- 目标必须保持在矛的 2.0–4.5 格范围内。

动能伤害需要速度高于长矛阈值，因此机器人必须冲刺。

## 使用物品

`/cbot use` 处理食物、药水、弓、盾牌、物块和其他右键单击物品。

- 机器人在进食或喝水时无法攻击。
- `/cbot use <bot> stop` 取消当前使用。
- `constantly` 每 4 个刻度重复使用一次，就像在客户端中按住右键一样。

## 盔甲和持有物品

为装备提供普通命令：

```text
/item replace entity <bot> armor.head with minecraft:diamond_helmet
/item replace entity <bot> armor.chest with minecraft:diamond_chestplate
/item replace entity <bot> armor.legs with minecraft:diamond_leggings
/item replace entity <bot> armor.feet with minecraft:diamond_boots
/item replace entity <bot> weapon.mainhand with minecraft:diamond_sword
/item replace entity <bot> weapon.offhand with minecraft:shield
```

物品保持其正常属性、耐用性和魔力。

## 伤害

机器人是正常的生存玩家。他们承受近战、射弹、爆炸、火灾和坠落伤害，
他们可能会被小怪或其他玩家杀死。机器人总是在死亡后一秒断开连接。
