# Kampf

## Angriff

`/cbot attack` ist ein echter Linksklick. Der Bot führt den gleichen Raycast aus wie ein Client von ihm aus
In der aktuellen Blickrichtung werden die gleichen Angriffswürfe und Schwünge angewendet.

Es zielt **nicht** auf den nächsten Feind, dreht sich nicht und bewegt sich auch nicht. Zielen Sie zuerst mit `/cbot rotate`.

Angriffsmodi respektieren die Abklingzeit des Vanilla-Angriffs: `constantly` wartet auf die Angriffsstärkeleiste
vor dem Klicken, damit der Schaden durch Spam-Klicken nicht verringert wird. `once` und `interval` klicken auf
gewünschte Zeit.

## Streitkolben zerschmettern

1. Gib dem Bot einen Streitkolben: `/give <bot> minecraft:mace`
2. Wählen Sie den Steckplatz aus: `/cbot slot <bot> 0`
3. Zielen Sie auf das Ziel: `/cbot rotate <bot> <yaw> 90`
4. Stellen Sie sicher, dass sich das Ziel vor dem Bot in Angriffsreichweite befindet.
5. Führen Sie `/cbot attack <bot> smash` aus.

Der Bot erhält den gleichen Fallbonus wie ein echter Smash aus fünf Blöcken. Ohne Streitkolben oder ohne
Wenn sich ein Ziel in Reichweite befindet, meldet der Befehl, dass der Schlag fehlgeschlagen ist.

## Speer

Speere verwenden den durchdringenden Waffenfluss anstelle eines normalen Angriffs.

- `/cbot attack <bot> once` führt einen Stich aus.
- Kinetischer Schaden wird verursacht, solange sich der Bot mit einem Speer schnell genug bewegt.
- Aktivieren Sie den Sprint mit `/cbot walk <bot> sprint true` und laufen Sie dann mit
  `/cbot walk <bot> forward [ticks]`.
- Halten Sie den Rechtsklick mit `/cbot use <bot> constantly` gedrückt, um den Speer während der Bewegung aktiv zu halten.
- Das Ziel muss innerhalb der Blockreichweite des Speers von 2,0–4,5 bleiben.

Kinetischer Schaden erfordert Geschwindigkeit oberhalb der Speerschwelle, daher muss der Bot sprinten.

## Gegenstände verwenden

`/cbot use` verwaltet Lebensmittel, Tränke, Bögen, Schilde, Blöcke und andere Rechtsklick-Gegenstände.

- Der Bot kann beim Essen oder Trinken nicht angreifen.
- `/cbot use <bot> stop` bricht die aktuelle Verwendung ab.
- `constantly` wiederholt die Verwendung alle 4 Ticks, als würde man im Client mit der rechten Maustaste klicken.

## Rüstung und gehaltene Gegenstände

Geben Sie Ausrüstung mit Vanilla-Befehlen:

```text
/item replace entity <bot> armor.head with minecraft:diamond_helmet
/item replace entity <bot> armor.chest with minecraft:diamond_chestplate
/item replace entity <bot> armor.legs with minecraft:diamond_leggings
/item replace entity <bot> armor.feet with minecraft:diamond_boots
/item replace entity <bot> weapon.mainhand with minecraft:diamond_sword
/item replace entity <bot> weapon.offhand with minecraft:shield
```

Gegenstände behalten ihre normalen Eigenschaften, Haltbarkeit und Verzauberungen.

## Schaden

Bots sind normale Überlebensspieler. Sie erleiden Nahkampf-, Projektil-, Explosions-, Feuer- und Fallschaden.
und sie können von Mobs oder anderen Spielern getötet werden. Ein Bot trennt die Verbindung immer eine Sekunde nach dem Tod.
