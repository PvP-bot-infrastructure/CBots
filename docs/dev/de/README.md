# CBots-API

Öffentliche API zur Steuerung gefälschter CBots-Spieler aus anderen Fabric-Mods.

- Minecraft **26.3**, Fabric Loader + Fabric API
- Einstiegspunkt: `ru.stepan1411.cbots.api.CbotApi` (statische Methoden)
– Nur serverseitig – die API manipuliert `ServerPlayer`-Entitäten und muss daher auf dem Server ausgeführt werden

## Inhalt

1. [Überblick und Threading](README.md) – diese Seite
2. [Suche und Lebenszyklus](lookup-and-lifecycle.md)
3. [Sofortmaßnahmen](actions.md)
4. [Bewegung und Rotation](movement.md)
5. [Wiederholungsmodi](modes.md)
6. [Inventar und Attribute](inventory-and-attributes.md)
7. [Beispiele](examples.md)
8. [Hinweise und Einschränkungen](notes.md)

---

## Einfädeln und Häkchen

Der Entitätsstatus in Minecraft gehört zum Server-Thread. Rufen Sie bereits API-Methoden aus Code auf
Läuft dort: Befehlshandler, Server-Tick-Ereignisse, Pakethandler oder Ihr eigener Code wird versendet
zurück zum Server-Thread.

Die API plant **niemals Arbeiten für einen späteren Tick**. Jede Aktionsmethode verrichtet ihre Arbeit sofort
im aufrufenden Thread:

- `attack`, `use`, `smash`, `rotate`, `drop`, `swapHands`, `selectSlot`, `applyEquipmentChanges`
  und die `...WithSlot`-Helfer werden sofort ausgeführt.
- `jump` und `walk` zeichnen nur Eingaben auf; Die tatsächliche Bewegung wird durch die nächste Bewegung des Bots übernommen
  ticken, genau wie ein gehaltener Schlüssel bei einem echten Kunden.

Wenn Sie sich in einem anderen Thread befinden, senden Sie selbst an den Server, beispielsweise mit
`server.execute(() -> CbotApi.attack(bot))`, und denken Sie daran, dass die Aufgabe in der Warteschlange dann ausgeführt wird
Verarbeitung von Serveraufgaben.

---

## Schnellstart

```java
import ru.stepan1411.cbots.api.CbotApi;
import ru.stepan1411.cbots.bot.CbotPlayer;

CbotPlayer bot = CbotApi.spawn(level, x, y, z, 0.0F, 0.0F, "TestBot");
CbotApi.rotate(bot, 90.0F, 0.0F);
CbotApi.attack(bot);          // one left click, immediately
CbotApi.remove(bot);          // disconnect and forget the bot
```

---

Weiter: [Suche und Lebenszyklus](lookup-and-lifecycle.md)
