# Beispiele

[Zurück zur API-Übersicht](README.md)

## Spawnen, zielen, angreifen

```java
CbotPlayer bot = CbotApi.getBot("TestBot");
if (bot == null) {
    bot = CbotApi.spawn(level, x, y, z, 0.0F, 0.0F, "TestBot");
}

CbotApi.rotate(bot, 0.0F, 0.0F);
CbotApi.attack(bot);
```

## Streitkolben zerschmettern

Erfordert einen Streitkolben in der Haupthand und ein Ziel unter dem Fadenkreuz in Angriffsreichweite.

```java
CbotApi.selectSlot(bot, 0);
CbotApi.applyEquipmentChanges(bot);   // mace modifiers in place
CbotApi.rotate(bot, 0.0F, 90.0F);
boolean smashed = CbotApi.smash(bot);
```

## Kinetischer Speerschaden

Sprinten Sie auf das Ziel zu, während Sie mit einer kinetischen Waffe die rechte Maustaste gedrückt halten.

```java
CbotApi.selectSlot(bot, 0);
CbotApi.applyEquipmentChanges(bot);
CbotApi.rotate(bot, 0.0F, 0.0F);
CbotApi.setSprint(bot, true);
CbotApi.setUseMode(bot, ActionMode.CONSTANTLY, 0.0F);
CbotApi.walk(bot, WalkDirection.FORWARD, 100);   // ticks; <= 0 = until stopped
```

## Kontinuierlicher Angriff mit Aufräumarbeiten

```java
CbotApi.rotate(bot, 0.0F, 0.0F);
CbotApi.setAttackMode(bot, ActionMode.CONSTANTLY, 0.0F);

// later
CbotApi.setAttackMode(bot, ActionMode.STOP, 0.0F);
CbotApi.remove(bot);
```

## Zielt auf alle Bots in einem Level

```java
import net.minecraft.world.phys.Vec3;

for (CbotPlayer bot : CbotApi.resolve("@a", level, Vec3.ZERO)) {
    CbotApi.stopWalking(bot);
    CbotApi.setAttackMode(bot, ActionMode.STOP, 0.0F);
}
```

---

Weiter: [Hinweise und Einschränkungen](notes.md)
