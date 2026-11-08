# 查找和生命周期

[返回API概览](README.md)

## 查找

```java
public static Collection<CbotPlayer> getBots()
public static CbotPlayer getBot(String name)
public static List<CbotPlayer> resolve(String selector, ServerLevel level, Vec3 sourcePosition)
```

|方法|描述 |
| --- | --- |
| `getBots()` |所有实时机器人的不可变快照。 |
| `getBot(name)` |机器人名称（不区分大小写），如果不存在则为 `null`。 |
| `resolve(...)` |解析机器人名称或以下选择器之一。当没有匹配项时返回一个空列表。 |

选择器：

|选择器|意义|
| --- | --- |
| `@a` |给定级别的所有机器人。 |
| `@p` |给定级别中距离 `sourcePosition` 最近的机器人。 |
| `@r` |给定级别的随机机器人。 |
| `<name>` |准确的机器人名称；跨维度运作。 |

当没有匹配项时，查找不会抛出异常 — `getBot` 返回 `null`，而 `resolve` 返回
空列表。

---

## 产卵

```java
public static CbotPlayer spawn(ServerLevel level, Vec3 position,
                               float yaw, float pitch, String name)
public static CbotPlayer spawn(ServerLevel level, double x, double y, double z,
                               float yaw, float pitch, String name)
```

- 名称必须与 `[A-Za-z0-9_]{1,16}` 匹配，并且在玩家和机器人中是唯一的。
- `spawn` 对于无效名称抛出 `IllegalArgumentException`，当名称无效时抛出 `IllegalStateException`
  该名称已被占用。
- 生成的机器人是生存玩家，拥有完整的生命值、食物和空的库存。

---

## 删除

```java
public static void remove(CbotPlayer bot)
public static boolean remove(String name)
```

- `remove(bot)` 断开机器人连接并将其从机器人列表中删除。
- 如果不存在具有该名称的机器人，则 `remove(name)` 返回 `false`。

机器人也会在死亡后一秒自行断开连接，就像客户端关闭游戏一样。

---

下一页：[立即采取行动](actions.md)
