# 运动

```text
/cbot walk <bot> forward|backward|left|right [ticks]
/cbot walk <bot> stop
/cbot walk <bot> sprint true|false
/cbot jump <bot>
/cbot rotate <bot> <yaw> [pitch]
```

## 步行

`walk` 开始沿相对于其外观的四个方向之一移动机器人。

- `ticks` 是游戏周期的持续时间。 20 个刻度 = 1 秒。
- 如果没有 `ticks`，机器人会一直走到 `/cbot walk <bot> stop`。
- 开始一个新的方向取代当前的方向。
- 行走不会改变视线方向。

## 冲刺

```text
/cbot walk <bot> sprint true
/cbot walk <bot> sprint false
```

冲刺会影响后续的行走。 `true`/`on` 启用它，`false`/`off` 禁用它。短跑是
矛动能伤害所需。

## 跳跃

```text
/cbot jump <bot>
```

使机器人跳跃。跳跃不会停止行走，因此可以在移动时用来爬台阶。

## 旋转

```text
/cbot rotate <bot> <yaw> [pitch]
```

- `yaw` — 从 `-180` 到 `180` 的水平方向：`0` = 南，`90` = 西，`180` = 北，
  `-90` = 东。
- `pitch` — 从 `-90`（上）到 `90`（下）的垂直方向。如果没有它，当前的音调将被保留。

旋转会立即应用，并用于攻击和物品使用。该机器人从不瞄准它的目标
拥有。

## 示例

冲刺时向前走两秒，然后跳跃：

```text
/cbot walk Explorer sprint true
/cbot walk Explorer forward 40
/cbot jump Explorer
```

停止维度中的所有机器人：

```text
/cbot walk @a stop
```
