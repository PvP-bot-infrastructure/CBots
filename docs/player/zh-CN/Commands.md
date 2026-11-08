# 命令

所有命令均以 `/cbot` 开头，并且需要 2 级权限（游戏管理员/OP）。

无论何时接受 `<bot>`，您都可以使用机器人名称或选择器 - 请参阅[选择器](Selectors.md)。

|命令 |它有什么作用 |
| --- | --- |
| `/cbot spawn <name>` |生成一个机器人 |
| `/cbot remove <bot>` |删除一个或多个机器人 |
| `/cbot attack <bot> ...` |左键单击 |
| `/cbot use <bot> ...` |右键|
| `/cbot walk <bot> ...` |步行、停止或切换冲刺 |
| `/cbot jump <bot>` |跳转|
| `/cbot rotate <bot> <yaw> [pitch]` |设置视线方向 |
| `/cbot slot <bot> <0-8>` |选择一个快捷栏插槽 |
| `/cbot drop <bot> [all]` |删除一个项目 |
| `/cbot info <bot>` |打印机器人的状态 |

## 生成

```text
/cbot spawn <name>
```

在您的位置和轮换位置创建一个机器人。名称必须为 1-16 个字符：字母、数字或
下划线，并且不得被其他玩家或机器人使用。

机器人作为生存玩家生成，具有完整的生命值、完整的饥饿感和空的库存。

## 删除

```text
/cbot remove <bot>
```

断开机器人的连接，广播“离开游戏”并将其从机器人列表和选项卡列表中删除。
机器人也会在死亡后一秒自行断开连接。

## 攻击

```text
/cbot attack <bot> once
/cbot attack <bot> interval [seconds]
/cbot attack <bot> constantly
/cbot attack <bot> smash
/cbot attack <bot> stop
```

- `once` — 在下一个刻度上单击左键。
- `interval [seconds]` — 每点击一次 `seconds`（默认为 `1`）。
- `constantly` — 当目标在前面时点击普通攻击冷却时间。
- `smash` — 立即进行狼牙棒粉碎。
- `stop` — 停止攻击。

机器人永远不会自行转动或行走。首先使用 `/cbot rotate` 瞄准。

## 使用

```text
/cbot use <bot> once
/cbot use <bot> interval [seconds]
/cbot use <bot> constantly
/cbot use <bot> stop
```

右键：吃、喝、射击、用盾牌格挡、放置格挡等等。虽然机器人是
使用它不会攻击的物品。 `stop` 也会取消当前的使用。

## 步行

```text
/cbot walk <bot> forward|backward|left|right [ticks]
/cbot walk <bot> stop
/cbot walk <bot> sprint true|false
```

开始或停止行走。 `ticks` 是游戏滴答声的持续时间（20 滴答声 = 1 秒）；没有它
机器人会一直走到 `stop`。 `sprint` 切换冲刺以供稍后行走。

方向与机器人的视线方向相关。

## 跳跃

```text
/cbot jump <bot>
```

使机器人跳跃。对于攀登一格台阶或躲避非常有用。

## 旋转

```text
/cbot rotate <bot> <yaw> [pitch]
```

设置机器人的观察方向。

- `yaw` 是水平的，从 `-180` 到 `180`。 `0` = 南，`90` = 西，`180` = 北，
  `-90` = 东。
- `pitch` 是垂直的，从 `-90`（上）到 `90`（下）。如果没有它，当前的音调将被保留。

## 插槽

```text
/cbot slot <bot> <0-8>
```

选择一个快捷栏插槽。物品属性修正（攻击力、攻击速度……）更新
下一步，就像按客户端中的热键一样。

## 掉落

```text
/cbot drop <bot>
/cbot drop <bot> all
```

从所选堆栈中删除一项，或使用 `all` 删除整个堆栈。

## 信息

```text
/cbot info <bot>
```

打印机器人的状态：使用物品、冲刺、速度、运动、地面状态和坠落距离。
对于检查矛和狼牙棒的行为很有用。
