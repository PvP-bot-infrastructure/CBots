# Bewegung und Rotation

[Zurück zur API-Übersicht](README.md)

```java
public static void rotate(CbotPlayer bot, float yaw, float pitch)
public static void jump(CbotPlayer bot)
public static void walk(CbotPlayer bot, WalkDirection direction, int ticks)
public static void stopWalking(CbotPlayer bot)
public static void setSprint(CbotPlayer bot, boolean sprint)
```

| Methode | Beschreibung |
| --- | --- |
| `rotate(bot, yaw, pitch)` | Stellt Gier-, Nick-, Kopf- und Körpergieren sofort ein. |
| `jump(bot)` | Hält die Sprungeingabe für ein paar Ticks (z. B. Tippen auf „Sprung“). |
| `walk(bot, direction, ticks)` | Beginnt zu laufen. `ticks <= 0` geht bis zum Stillstand. |
| `stopWalking(bot)` | Löscht Bewegungseingaben sofort. |
| `setSprint(bot, sprint)` | Aktiviert oder deaktiviert das Sprinten beim Gehen. |

`WalkDirection`-Werte: `FORWARD`, `BACKWARD`, `LEFT`, `RIGHT`.

`rotate` und `stopWalking` sind unmittelbar. `jump` und `walk` zeichnen nur Eingaben auf – der Bot gilt
es tickt bei seiner nächsten Bewegung, wie ein echter Kunde mit festgehaltenen Schlüsseln.

Sprinten ist beim Laden einer kinetischen Waffe (Speer) erlaubt, die für den kinetischen Speer erforderlich ist
Schaden.

---

Weiter: [Wiederholungsmodi](modes.md)
