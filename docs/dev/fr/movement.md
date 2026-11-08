# Mouvement et rotation

[Retour à la présentation de l'API](README.md)

```java
public static void rotate(CbotPlayer bot, float yaw, float pitch)
public static void jump(CbotPlayer bot)
public static void walk(CbotPlayer bot, WalkDirection direction, int ticks)
public static void stopWalking(CbotPlayer bot)
public static void setSprint(CbotPlayer bot, boolean sprint)
```

| Méthode | Descriptif |
| --- | --- |
| `rotate(bot, yaw, pitch)` | Règle immédiatement le lacet, le tangage, le lacet de la tête et le lacet du corps. |
| `jump(bot)` | Maintient l'entrée de saut pendant quelques ticks (comme en appuyant sur un saut). |
| `walk(bot, direction, ticks)` | Commence à marcher. `ticks <= 0` marche jusqu'à s'arrêter. |
| `stopWalking(bot)` | Efface immédiatement l’entrée de mouvement. |
| `setSprint(bot, sprint)` | Active ou désactive le sprint en marchant. |

Valeurs `WalkDirection` : `FORWARD`, `BACKWARD`, `LEFT`, `RIGHT`.

`rotate` et `stopWalking` sont immédiats. `jump` et `walk` enregistrent uniquement les entrées — le bot s'applique
lors de son prochain mouvement, comme un vrai client avec des clés détenues.

Le sprint est autorisé lors du chargement d'une arme cinétique (lance), qui est requise pour la lance cinétique.
dégâts.

---

Suivant : [Modes de répétition](modes.md)
