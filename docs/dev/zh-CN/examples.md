# 例子

[返回API概述](README.md)

## 生成、瞄准、攻击

```java
CbotPlayer bot = CbotApi.getBot("TestBot");
if (bot == null) {
    bot = CbotApi.spawn(level, x, y, z, 0.0F, 0.0F, "TestBot");
}

CbotApi.rotate(bot, 0.0F, 0.0F);
CbotApi.attack(bot);
```

## 狼牙棒粉碎

需要主手握有狼牙棒，且十字准线下有一个目标位于攻击范围内。

```java
CbotApi.selectSlot(bot, 0);
CbotApi.applyEquipmentChanges(bot);   // mace modifiers in place
CbotApi.rotate(bot, 0.0F, 90.0F);
boolean smashed = CbotApi.smash(bot);
```

## 矛动能伤害

使用动能武器按住右键，冲向目标。

```java
CbotApi.selectSlot(bot, 0);
CbotApi.applyEquipmentChanges(bot);
CbotApi.rotate(bot, 0.0F, 0.0F);
CbotApi.setSprint(bot, true);
CbotApi.setUseMode(bot, ActionMode.CONSTANTLY, 0.0F);
CbotApi.walk(bot, WalkDirection.FORWARD, 100);   // ticks; <= 0 = until stopped
```

## 持续攻击并进行清理

```java
CbotApi.rotate(bot, 0.0F, 0.0F);
CbotApi.setAttackMode(bot, ActionMode.CONSTANTLY, 0.0F);

// later
CbotApi.setAttackMode(bot, ActionMode.STOP, 0.0F);
CbotApi.remove(bot);
```

## 针对关卡中的所有机器人

```java
import net.minecraft.world.phys.Vec3;

for (CbotPlayer bot : CbotApi.resolve("@a", level, Vec3.ZERO)) {
    CbotApi.stopWalking(bot);
    CbotApi.setAttackMode(bot, ActionMode.STOP, 0.0F);
}
```

---

下一篇：[注意事项和限制](notes.md)
