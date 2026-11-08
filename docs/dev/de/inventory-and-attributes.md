# Inventar und Attribute

[Zurück zur API-Übersicht](README.md)

```java
public static void selectSlot(CbotPlayer bot, int slot)
public static void swapHands(CbotPlayer bot)
public static void applyEquipmentChanges(CbotPlayer bot)
public static void attackWithSlot(CbotPlayer bot, int slot)
public static void useWithSlot(CbotPlayer bot, int slot)
```

| Methode | Beschreibung |
| --- | --- |
| `selectSlot(bot, slot)` | Wählt den Hotbar-Slot `0-8` aus. Ändert nur die Auswahl; Artikelattributmodifikatoren werden beim nächsten Tick aktualisiert, wie bei einer echten Hotbar-Taste. |
| `swapHands(bot)` | Vertauscht Haupt- und Nebenhand genau wie die Vanilla-Aktion `SWAP_ITEM_WITH_OFFHAND` und aktualisiert dann die Attribute sofort. |
| `applyEquipmentChanges(bot)` | Erzwingt jetzt die Erkennung von Vanilla-Ausrüstung: Gegenstandsattributmodifikatoren, Verzauberungsstandorteffekte und das Ausrüstungspaket. |
| `attackWithSlot(bot, slot)` | `selectSlot` + `applyEquipmentChanges` + `attack`, alles in einem Anruf. |
| `useWithSlot(bot, slot)` | `selectSlot` + `applyEquipmentChanges` + `use`, alles in einem Anruf. |

---

## Attributaustausch

Vanilla wendet Gegenstandsattributmodifikatoren (Angriffsschaden, Angriffsgeschwindigkeit, Bewegungsgeschwindigkeit, ...) einmal an
pro Tick. Das bedeutet, dass ein Hotbar-Tausch, gefolgt von einem Angriff im selben Tick, immer noch die alte verwenden würde
Waffenstatistiken.

`applyEquipmentChanges` ruft sofort die gleiche Vanilla-Geräteerkennung auf, also die neue
Modifikatoren sind vor der nächsten Aktion vorhanden:

```java
CbotPlayer bot = CbotApi.getBot("TestBot");

// Slot 0: stick, slot 1: diamond sword
CbotApi.attackWithSlot(bot, 1);   // switches to the sword, applies its modifiers, then attacks
```

Verwenden Sie die Teile separat, wenn Sie mehr Kontrolle benötigen:

```java
CbotApi.selectSlot(bot, 1);
CbotApi.applyEquipmentChanges(bot);
// attributes are up to date here
CbotApi.attack(bot);
```

`swapHands` enthält bereits die Attributaktualisierung, da die Vanilla-Hand-Swap-Aktion dies ist
Normalerweise folgt darauf ein Häkchen.

---

Weiter: [Beispiele](examples.md)
