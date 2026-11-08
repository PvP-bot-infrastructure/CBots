# Hinweise und Einschränkungen

[Zurück zur API-Übersicht](README.md)

- Bots sind echte `ServerPlayer`-Instanzen. Vanilla-Selektoren (`@a`, `@p`, `@r` in anderen Befehlen)
  Sehen Sie sie als Spieler und können Sie sie gezielt ansprechen.
- `CbotApi` gibt den tatsächlichen `CbotPlayer` zurück, der `ServerPlayer` erweitert. Sie können Vanille verwenden
  APIs direkt: `getInventory()`, `getFoodData()`, `getAttributeValue(...)`, `getUUID()`,
  `getBotName()` und so weiter.
– Die API ignoriert Befehlsberechtigungen. Ihr Mod ist dafür verantwortlich, zu entscheiden, wer es aufrufen darf.
- Bots bleiben wie normale Spieler bestehen und werden gespeichert, wenn die Verbindung getrennt wird.
- Ein Bot trennt eine Sekunde nach dem Tod die Verbindung, sodass ein toter Bot zwischen Anrufen verschwinden kann. überprüfen
  `bot.isRemoved()` oder `bot.isBotDead()`, wenn Sie Referenzen aufbewahren.
- `attack` und `use` verwenden die aktuelle Rotation und Position des Bots. Die API fügt keine hinzu
  Automatisches Zielen, Wegfindung oder Zielauswahl.
- Wiederholte Modi bleiben bestehen, bis sie geändert werden oder bis der Bot die Verbindung trennt.

---

[Zurück zur API-Übersicht](README.md) · [Zurück zum Dokumentationsindex](../../README.md)
