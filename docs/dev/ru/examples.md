# Примеры

[Вернуться к обзору API](README.md)

## Создать, прицелиться, атаковать

```java
CbotPlayer bot = CbotApi.getBot("TestBot");
if (bot == null) {
    bot = CbotApi.spawn(level, x, y, z, 0.0F, 0.0F, "TestBot");
}

CbotApi.rotate(bot, 0.0F, 0.0F);
CbotApi.attack(bot);
```

## Удар булавой

Требуется булава в основной руке и цель под перекрестием в пределах дальности атаки.

```java
CbotApi.selectSlot(bot, 0);
CbotApi.applyEquipmentChanges(bot);   // mace modifiers in place
CbotApi.rotate(bot, 0.0F, 90.0F);
boolean smashed = CbotApi.smash(bot);
```

## Кинетический урон копья

Бегите к цели, удерживая правую кнопку мыши с кинетическим оружием.

```java
CbotApi.selectSlot(bot, 0);
CbotApi.applyEquipmentChanges(bot);
CbotApi.rotate(bot, 0.0F, 0.0F);
CbotApi.setSprint(bot, true);
CbotApi.setUseMode(bot, ActionMode.CONSTANTLY, 0.0F);
CbotApi.walk(bot, WalkDirection.FORWARD, 100);   // ticks; <= 0 = until stopped
```

## Непрерывная атака с очисткой

```java
CbotApi.rotate(bot, 0.0F, 0.0F);
CbotApi.setAttackMode(bot, ActionMode.CONSTANTLY, 0.0F);

// later
CbotApi.setAttackMode(bot, ActionMode.STOP, 0.0F);
CbotApi.remove(bot);
```

## Нацеливайтесь на всех ботов на уровне

```java
import net.minecraft.world.phys.Vec3;

for (CbotPlayer bot : CbotApi.resolve("@a", level, Vec3.ZERO)) {
    CbotApi.stopWalking(bot);
    CbotApi.setAttackMode(bot, ActionMode.STOP, 0.0F);
}
```

---

Далее: [Примечания и ограничения](notes.md)
