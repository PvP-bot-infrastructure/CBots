# Ejemplos

[Volver a la descripción general de API](README.md)

## Generar, apuntar, atacar

```java
CbotPlayer bot = CbotApi.getBot("TestBot");
if (bot == null) {
    bot = CbotApi.spawn(level, x, y, z, 0.0F, 0.0F, "TestBot");
}

CbotApi.rotate(bot, 0.0F, 0.0F);
CbotApi.attack(bot);
```

## Maza aplastante

Requiere una maza en la mano principal y un objetivo debajo de la mira dentro del alcance de ataque.

```java
CbotApi.selectSlot(bot, 0);
CbotApi.applyEquipmentChanges(bot);   // mace modifiers in place
CbotApi.rotate(bot, 0.0F, 90.0F);
boolean smashed = CbotApi.smash(bot);
```

## Daño cinético de lanza

Corre hacia el objetivo mientras mantienes presionado el botón derecho con un arma cinética.

```java
CbotApi.selectSlot(bot, 0);
CbotApi.applyEquipmentChanges(bot);
CbotApi.rotate(bot, 0.0F, 0.0F);
CbotApi.setSprint(bot, true);
CbotApi.setUseMode(bot, ActionMode.CONSTANTLY, 0.0F);
CbotApi.walk(bot, WalkDirection.FORWARD, 100);   // ticks; <= 0 = until stopped
```

## Ataque continuo con limpieza.

```java
CbotApi.rotate(bot, 0.0F, 0.0F);
CbotApi.setAttackMode(bot, ActionMode.CONSTANTLY, 0.0F);

// later
CbotApi.setAttackMode(bot, ActionMode.STOP, 0.0F);
CbotApi.remove(bot);
```

## Apunta a todos los bots en un nivel

```java
import net.minecraft.world.phys.Vec3;

for (CbotPlayer bot : CbotApi.resolve("@a", level, Vec3.ZERO)) {
    CbotApi.stopWalking(bot);
    CbotApi.setAttackMode(bot, ActionMode.STOP, 0.0F);
}
```

---

Siguiente: [Notas y limitaciones](notes.md)
