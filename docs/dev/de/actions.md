# Sofortmaßnahmen

[Zurück zur API-Übersicht](README.md)

```java
public static void attack(CbotPlayer bot)
public static boolean smash(CbotPlayer bot)
public static void use(CbotPlayer bot)
public static void drop(CbotPlayer bot, boolean wholeStack)
```

| Methode | Beschreibung |
| --- | --- |
| `attack(bot)` | Ein Linksklick: Raycast aus der aktuellen Blickrichtung des Bots, dieselben Prüfungen wie beim Client-Angriffspaket, dann ein Schwenk. |
| `smash(bot)` | Ein Streitkolbenschlag. Gibt `false` zurück, wenn der Bot keinen Streitkolben hält, kein Ziel in Reichweite hat usw. |
| `use(bot)` | Ein Rechtsklick: Blockieren/Entität/Artikel-in-Luft-Fluss, genau wie beim Client. Wird ignoriert, solange der Bot bereits einen Artikel verwendet. |
| `drop(bot, wholeStack)` | Lässt ein Element oder den gesamten ausgewählten Stapel fallen, wenn `wholeStack` den Wert `true` hat. |

Diese Methoden werden sofort im aufrufenden Thread ausgeführt. Sie zielen oder bewegen den Bot nie – stellen Sie ihn ein
Schauen Sie zuerst mit `rotate` in die Richtung. Informationen zu wiederholten Klicks finden Sie unter [Wiederholungsmodi](modes.md).

---

Weiter: [Bewegung und Rotation](movement.md)
