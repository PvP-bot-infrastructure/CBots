# 选择器

无论何时接受 `<bot>`，您都可以使用机器人名称或选择器。

|选择器|意义|
| --- | --- |
| `@a` |当前维度中的所有机器人|
| `@p` |距命令源最近的机器人 |
| `@r` |当前维度中的随机机器人 |
| `<name>` |准确的机器人名称，任何维度 |

`@p` 是从命令源测量的：玩家、命令块或控制台位置。
确切的名称适用于跨维度，因此您可以从主世界控制下界的机器人。

## 示例

```text
/cbot attack @a constantly      # every bot in this dimension attacks
/cbot walk @a forward 40        # all bots walk forward for 2 seconds
/cbot info @p                   # state of the nearest bot
/cbot use @a stop               # stop using items on all bots
/cbot remove @r                 # remove one random bot
/cbot remove @a                 # remove all bots in this dimension
```

如果没有匹配的内容，该命令将报告 `No bots matched ...`。

## 很高兴知道

- 选择者只能看到机器人，而不是真正的玩家。
- `@a` 和 `@r` 仅限于命令源的维度。
- 来自其他维度的机器人可以通过其确切名称进行联系。
- 选择器匹配不区分大小写。
