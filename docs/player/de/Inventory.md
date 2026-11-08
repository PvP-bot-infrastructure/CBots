# Inventar

## Hotbar

```text
/cbot slot <bot> <0-8>
```

Wählt einen Hotbar-Slot aus. `0` ist der Steckplatz ganz links, `8` der Steckplatz ganz rechts, genau wie die Zifferntasten
im Client.

Die Gegenstandsattributmodifikatoren des Bots (Angriffsschaden, Angriffsgeschwindigkeit, Bewegungsgeschwindigkeit usw.) werden aktualisiert
der nächste Tick. Wenn Sie sie sofort benötigen, verwenden Sie die `applyEquipmentChanges` der API – siehe
[docs/dev](../../dev/de/README.md).

## Gegenstände fallen lassen

```text
/cbot drop <bot>
/cbot drop <bot> all
```

Löscht ein Element vom ausgewählten Stapel oder den gesamten Stapel mit `all`. Abgelegte Gegenstände verhalten sich wie
Normaler Spieler lässt fallen und kann abgeholt werden.

## Gegenstände verschenken

Verwenden Sie normale Vanilla-Befehle. `/give` platziert Gegenstände im ersten freien Inventarplatz:

```text
/give <bot> minecraft:diamond_sword
/give <bot> minecraft:bread 16
```

Um einen Gegenstand in einen bestimmten Slot zu legen, verwenden Sie `/item replace`:

```text
/item replace entity <bot> hotbar.0 with minecraft:diamond_sword
/item replace entity <bot> hotbar.1 with minecraft:golden_apple 16
```

Ausrüstungsplätze:

```text
/item replace entity <bot> weapon.mainhand with minecraft:mace
/item replace entity <bot> weapon.offhand with minecraft:shield
/item replace entity <bot> armor.head with minecraft:diamond_helmet
/item replace entity <bot> armor.chest with minecraft:diamond_chestplate
/item replace entity <bot> armor.legs with minecraft:diamond_leggings
/item replace entity <bot> armor.feet with minecraft:diamond_boots
```

## Inventarverhalten

- Bots spawnen mit leerem Inventar.
- Sie verfügen über ein normales Inventar mit 36 ​​Plätzen und können Gegenstände abholen.
- Gegenstände behalten ihre Attribute, Haltbarkeit und Verzauberungen.
- Inventare werden gespeichert, wenn der Bot die Verbindung trennt, wie bei einem normalen Spieler.
- Bots haben Hunger und können mit [`/cbot use`](Combat.md#use-items) essen.
