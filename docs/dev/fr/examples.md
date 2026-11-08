# Exemples

[Retour à la présentation de l'API](README.md)

## Apparaître, viser, attaquer

```java
CbotPlayer bot = CbotApi.getBot("TestBot");
if (bot == null) {
    bot = CbotApi.spawn(level, x, y, z, 0.0F, 0.0F, "TestBot");
}

CbotApi.rotate(bot, 0.0F, 0.0F);
CbotApi.attack(bot);
```

## Fracas de masse

Nécessite une masse dans la main principale et une cible sous le réticule à portée d'attaque.

```java
CbotApi.selectSlot(bot, 0);
CbotApi.applyEquipmentChanges(bot);   // mace modifiers in place
CbotApi.rotate(bot, 0.0F, 90.0F);
boolean smashed = CbotApi.smash(bot);
```

## Dégâts cinétiques de la lance

Sprintez vers la cible tout en maintenant le clic droit avec une arme cinétique.

```java
CbotApi.selectSlot(bot, 0);
CbotApi.applyEquipmentChanges(bot);
CbotApi.rotate(bot, 0.0F, 0.0F);
CbotApi.setSprint(bot, true);
CbotApi.setUseMode(bot, ActionMode.CONSTANTLY, 0.0F);
CbotApi.walk(bot, WalkDirection.FORWARD, 100);   // ticks; <= 0 = until stopped
```

## Attaque continue avec nettoyage

```java
CbotApi.rotate(bot, 0.0F, 0.0F);
CbotApi.setAttackMode(bot, ActionMode.CONSTANTLY, 0.0F);

// later
CbotApi.setAttackMode(bot, ActionMode.STOP, 0.0F);
CbotApi.remove(bot);
```

## Ciblez tous les robots d'un niveau

```java
import net.minecraft.world.phys.Vec3;

for (CbotPlayer bot : CbotApi.resolve("@a", level, Vec3.ZERO)) {
    CbotApi.stopWalking(bot);
    CbotApi.setAttackMode(bot, ActionMode.STOP, 0.0F);
}
```

---

Suivant : [Remarques et limitations](notes.md)
